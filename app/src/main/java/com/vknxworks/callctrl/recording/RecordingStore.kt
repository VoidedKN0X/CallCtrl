package com.vknxworks.callctrl.recording

import kotlinx.coroutines.delay
import com.vknxworks.callctrl.data.crypto.keyForNew
import com.vknxworks.callctrl.data.crypto.sealNew
import com.vknxworks.callctrl.data.crypto.openSealed
import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import android.util.AtomicFile
import com.vknxworks.callctrl.calls.CallManager
import com.vknxworks.callctrl.data.crypto.ChunkedSealedFile
import com.vknxworks.callctrl.data.crypto.DataKeyStore
import com.vknxworks.callctrl.data.crypto.SealedFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.concurrent.atomic.AtomicBoolean

/**
 * What CallCtrl knows about a recording, kept next to it as `<file>.json`. Who called and when is personal:
 * once the recording is finished the notes file is encrypted like the recording itself (see [RecordingStore]).
 */
@Serializable
data class RecordingMeta(
    val file: String,
    /** When this file started (the call was active). */
    val startedAt: Long,
    val durationMs: Long = 0,
    val number: String? = null,
    val name: String? = null,
    /** "in", "out" or "conf". */
    val direction: String = "in",
    /** When the call itself started (for Recents). */
    val callStartedAt: Long = 0,
    /** The file type (FLAC, WAV, OPUS, AAC). */
    val format: String = "FLAC",
    /** What's in the file. */
    val sampleRate: Int = 0,
    val channels: Int = 0,
    val bits: Int = 16,
    /** What the phone captured: its rate, channels, float or 16-bit, and the source (see [CaptureMode]). */
    val captureRate: Int = 0,
    val captureChannels: Int = 0,
    val captureFloat: Boolean = false,
    val capture: Int = CaptureMode.VOICE_CALL.code,
    /** Why it ended early: "shizuku", "storage", "error"; null for a normal end. */
    val endReason: String? = null,
    /** False while recording (or when CallCtrl stopped in the middle). */
    val complete: Boolean = false,
    /** A copy was saved to Music/CallCtrl. */
    val copied: Boolean = false,
    /** Part number when the call was split into several files (hold, swap, conference). */
    val part: Int = 1,
)

data class Recording(val file: File, val meta: RecordingMeta) {
    val key: String get() = file.name
}

/**
 * The recordings, in CallCtrl's private files (`files/recordings`, left out of every backup). Nothing leaves the
 * phone unless you share a recording or turn on "Save copies to Music".
 *
 * Encryption at rest: a recording is written as an ordinary audio file while the call lasts (the recorder is not
 * involved in any of this). Once it's finished and no call is going on, [sealPass] replaces it, in the background,
 * with a copy encrypted under the app's data key: in one piece up to [MAX_SEAL_BYTES] ([SealedFile]), and in
 * chunks above that ([ChunkedSealedFile]), so a long recording is sealed and opened without ever being held in
 * memory whole. Playing, sharing and "Save a copy" decrypt it again, so what leaves CallCtrl is always a normal
 * audio file.
 *
 * The `<file>.json` notes next to a recording (number, name, times) are an ordinary file only while the call is
 * being recorded: the recorder writes them during the call and must never wait for the key. Once the recording is
 * finished, [sealPass] encrypts the notes the same way, in place ([SealedFile.sealInPlace]: the sealed copy is
 * written, read back and compared before it takes the file's place), and every later change is written
 * encrypted. Notes written by an older version are picked up by the same pass. Notes that are encrypted and
 * can't be opened (the key is missing) are never written over; the recording then shows without a name.
 */
class RecordingStore(private val context: Context, private val scope: CoroutineScope, private val keys: DataKeyStore) {
    val dir: File get() = File(context.filesDir, DIR).apply { mkdirs() }

    private val _list = MutableStateFlow<List<Recording>>(emptyList())
    val list: StateFlow<List<Recording>> = _list

    /** Files being written right now (never deleted by auto-delete, never sealed). */
    @Volatile var inProgress: Set<String> = emptySet()

    /** How many encrypted recordings can't be opened now: the key is missing, or it isn't the one they were sealed with. */
    private val _unreadable = MutableStateFlow(0)
    val unreadable: StateFlow<Int> = _unreadable

    /** Held while a recording file is sealed or deleted, so sealing never brings back a deleted recording. */
    private val fileLock = Any()

    /** Held while a notes file is written or sealed, so the two never cross. */
    private val metaLock = Any()

    /** Ordinary files handed to another app (Share) in this run: left as they are while that app may still read them. */
    @Volatile private var pinned: Set<String> = emptySet()

    private val sealing = AtomicBoolean(false)

    /**
     * Long recordings whose chunked sealing failed in this run (not: was stopped for a call, or had no room).
     * They stay ordinary files and are tried again after the next start, not on every reload: each try reads
     * and writes the whole file.
     */
    @Volatile private var bigSealFailed: Set<String> = emptySet()

    /** Reads the list again, then (in the background) seals finished recordings and checks the key. */
    fun reload() {
        scope.launch(Dispatchers.IO) {
            val all = load()
            _list.value = all
            runCatching { sealPass(all) }
            runCatching { checkKey(all) }
        }
    }

    private fun load(): List<Recording> {
        val files = dir.listFiles().orEmpty()
        val audio = files.filter { f -> f.isFile && RecordFormat.entries.any { f.name.endsWith("." + it.extension) } }
        return audio.map { f ->
            val meta = readMeta(f) ?: RecordingMeta(file = f.name, startedAt = f.lastModified(), complete = true)
            Recording(f, meta)
        }.sortedByDescending { it.meta.startedAt }
    }

    private fun metaFile(audio: File) = AtomicFile(File(audio.parentFile, audio.name + ".json"))

    /** The notes of [audio]; null when there are none, or they are encrypted and can't be opened right now. */
    fun readMeta(audio: File): RecordingMeta? = runCatching {
        val f = metaFile(audio)
        if (!f.baseFile.exists()) return@runCatching null
        val bytes = f.readFully()
        val plain = if (!SealedFile.isSealed(bytes)) bytes else keys.openSealed(bytes) ?: return@runCatching null
        json.decodeFromString(RecordingMeta.serializer(), plain.decodeToString())
    }.getOrNull()

    /**
     * Saves the notes of [audio]. An ordinary file stays ordinary (the recorder's path during a call: no key is
     * asked for); notes that are already encrypted are written encrypted again, and left alone when they
     * can't be opened.
     */
    fun writeMeta(audio: File, meta: RecordingMeta) {
        runCatching {
            val f = metaFile(audio)
            var bytes = json.encodeToString(RecordingMeta.serializer(), meta).encodeToByteArray()
            synchronized(metaLock) {
                if (f.baseFile.exists() && SealedFile.isSealed(f.baseFile)) {
                    keys.openSealed(f.readFully()) ?: return@runCatching
                    bytes = keys.sealNew(bytes) ?: return@runCatching
                }
                val out = f.startWrite()
                try {
                    out.write(bytes)
                    f.finishWrite(out)
                } catch (e: Exception) {
                    f.failWrite(out)
                    throw e
                }
            }
        }
    }

    /**
     * Encrypts the notes of the finished recordings in [all] that are still ordinary files. One that can't be
     * sealed stays as it is and is still read.
     */
    private fun sealMetas(key: ByteArray, all: List<Recording>) {
        for (r in all) {
            if (busy()) return
            if (!r.meta.complete || r.file.name in inProgress) continue
            val f = metaFile(r.file).baseFile
            synchronized(fileLock) {
                synchronized(metaLock) {
                    if (r.file.isFile && f.isFile && f.length() > 0 && !SealedFile.isSealed(f)) {
                        SealedFile.sealInPlace(key, f, File(f.parentFile, f.name + SEAL_TMP))
                    }
                }
            }
        }
    }

    suspend fun delete(recordings: Collection<Recording>) = withContext(Dispatchers.IO) {
        for (r in recordings) {
            if (r.file.name in inProgress) continue
            synchronized(fileLock) {
                r.file.delete()
                metaFile(r.file).delete()
            }
        }
        _list.value = load()
    }

    /** "Forgot PIN?" with "delete recordings": everything in the folder. */
    suspend fun deleteAll(): Boolean = withContext(Dispatchers.IO) {
        fun left() = dir.listFiles().orEmpty().filter { it.name !in inProgress && it.name.removeSuffix(".json") !in inProgress }
        val gone = synchronized(fileLock) {
            left().forEach { it.delete() }
            left().isEmpty()
        }
        wipeTemp(playback = true, sharedOlderThanMs = 0)
        val all = load()
        _list.value = all
        runCatching { checkKey(all) }
        gone
    }

    /** Deletes recordings older than [policy]; returns how many. */
    suspend fun autoDelete(policy: AutoDelete): Int = withContext(Dispatchers.IO) {
        if (policy == AutoDelete.NEVER) return@withContext 0
        val all = load()
        val old = AutoDeletePolicy.expired(all, { it.meta.startedAt }, { it.file.name in inProgress }, System.currentTimeMillis(), policy.days)
        var deleted = 0
        for (r in old) {
            // An encrypted recording that can't be opened right now is never deleted on its own.
            if (SealedFile.isSealed(r.file) && !audioOpens(r.file)) continue
            synchronized(fileLock) {
                r.file.delete()
                metaFile(r.file).delete()
            }
            deleted++
        }
        _list.value = load()
        deleted
    }

    /** Copies a recording to Music/CallCtrl through MediaStore (no storage permission needed). */
    suspend fun copyToMusic(r: Recording): Boolean = withContext(Dispatchers.IO) {
        val format = RecordFormat.entries.firstOrNull { r.file.name.endsWith("." + it.extension) } ?: return@withContext false
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Audio.Media.DISPLAY_NAME, r.file.name)
            put(MediaStore.Audio.Media.MIME_TYPE, format.mime)
            put(MediaStore.Audio.Media.RELATIVE_PATH, Environment.DIRECTORY_MUSIC + "/CallCtrl")
            put(MediaStore.Audio.Media.IS_PENDING, 1)
        }
        val uri = runCatching { resolver.insert(MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), values) }.getOrNull()
            ?: return@withContext false
        val ok = runCatching {
            // The ordinary audio, decrypted when the recording is sealed: the copy in Music is a normal file.
            val input = plainStream(r.file)
            if (input == null) false
            else input.use { src -> resolver.openOutputStream(uri, "w")?.use { out -> src.copyTo(out) } != null }
        }.getOrDefault(false)
        // A copy that stays pending is hidden, and Android deletes it after a week: then there is no copy.
        val shown = ok && runCatching { resolver.update(uri, ContentValues().apply { put(MediaStore.Audio.Media.IS_PENDING, 0) }, null, null) }.getOrDefault(0) > 0
        if (!shown) {
            runCatching { resolver.delete(uri, null, null) }
            return@withContext false
        }
        readMeta(r.file)?.let { writeMeta(r.file, it.copy(copied = true)) }
        _list.value = load()
        true
    }

    /** Recordings that were cut off (CallCtrl stopped mid-call): WAV headers get their sizes, so they still play. */
    fun repairUnfinished() {
        scope.launch(Dispatchers.IO) {
            for (r in load()) {
                if (r.meta.complete || r.file.name in inProgress) continue
                if (r.file.name.endsWith(".wav") && !SealedFile.isSealed(r.file)) runCatching { repairWav(r) }
                writeMeta(r.file, r.meta.copy(complete = true, endReason = r.meta.endReason ?: "error"))
            }
            _list.value = load()
        }
    }

    private fun repairWav(r: Recording) {
        val float = r.meta.bits == 32
        val header = WavHeader.size(float)
        val data = (r.file.length() - header).coerceAtLeast(0)
        val ch = r.meta.channels.takeIf { it > 0 } ?: 1
        java.io.RandomAccessFile(r.file, "rw").use {
            it.seek(0)
            it.write(WavHeader.build(r.meta.sampleRate.takeIf { s -> s > 0 } ?: 48_000, ch, float, data))
        }
    }

    // ------------------------------------------------------------------ encryption at rest

    /** A call is on, or a file is being written: no sealing now. */
    private fun busy(): Boolean = inProgress.isNotEmpty() || CallManager.calls.value.isNotEmpty()

    /** A finished recording that is still an ordinary file. */
    private fun sealable(r: Recording): Boolean {
        val f = r.file
        if (!r.meta.complete || f.name in inProgress || f.name in pinned || f.name in bigSealFailed) return false
        // Without its notes file there's no telling whether it's finished: only when it's been left alone for an hour.
        if (!metaFile(f).baseFile.exists() && System.currentTimeMillis() - f.lastModified() < 3_600_000L) return false
        return f.length() >= 1 && !SealedFile.isSealed(f)
    }

    /**
     * Seals the ordinary file [file] (the caller holds [fileLock] and has checked [sealable]). Up to
     * [MAX_SEAL_BYTES] in one piece, as always. A longer recording in chunks, which takes a while: it is given
     * up the moment a call starts (the file stays ordinary and is tried again later), and not started without
     * room for the sealed copy next to the original.
     */
    private fun sealOne(key: ByteArray, file: File) {
        val tmp = File(file.parentFile, file.name + SEAL_TMP)
        val size = file.length()
        if (size <= MAX_SEAL_BYTES) {
            SealedFile.sealInPlace(key, file, tmp)
            return
        }
        val room = runCatching { file.parentFile?.usableSpace ?: 0L }.getOrDefault(0L)
        if (room < ChunkedSealedFile.sealedLength(size) + MIN_FREE_START) return
        var stopped = false
        val ok = ChunkedSealedFile.sealInPlace(key, file, tmp) {
            if (busy()) stopped = true
            stopped
        }
        if (!ok && !stopped) bigSealFailed = bigSealFailed + file.name
    }

    /**
     * Encrypts the finished recordings in [all] that are still ordinary files, one at a time, never while a call
     * is on. Each one is replaced in a single step by a sealed copy that was first written out, read back and
     * compared ([SealedFile.sealInPlace], or [ChunkedSealedFile.sealInPlace] for a long one); one that can't be
     * sealed stays as it is and still plays. Safe to stop
     * at any point: the next run carries on with what's left. Without a data key nothing changes.
     */
    private fun sealPass(all: List<Recording>) {
        if (!sealing.compareAndSet(false, true)) return
        try {
            wipeTemp(playback = false, sharedOlderThanMs = SHARED_KEEP_MS)
            if (busy()) return
            // Sealed copies a crash left half-made (nothing is being sealed right now).
            synchronized(fileLock) {
                dir.listFiles()?.forEach { if (it.name.endsWith(SEAL_TMP) && it.name.removeSuffix(SEAL_TMP) !in inProgress) it.delete() }
            }
            val pending = all.filter { sealable(it) }
            val plainNotes = all.any { r ->
                r.meta.complete && r.file.name !in inProgress && metaFile(r.file).baseFile.let { it.isFile && it.length() > 0 && !SealedFile.isSealed(it) }
            }
            if (pending.isEmpty() && !plainNotes) return
            // When the key is lost, new recordings get a new one; the lost one is kept for the earlier recordings.
            val key = keys.keyForNew() ?: return
            if (plainNotes) sealMetas(key, all)
            for (r in pending) {
                if (busy()) return
                synchronized(fileLock) {
                    if (r.file.isFile && sealable(r)) sealOne(key, r.file)
                }
            }
        } finally {
            sealing.set(false)
        }
    }

    /** Counts the encrypted recordings in [all] that can't be opened, and asks again by itself while the phone is busy. */
    private fun checkKey(all: List<Recording>) {
        val sealed = all.filter { SealedFile.isSealed(it.file) }
        if (sealed.isEmpty()) {
            _unreadable.value = 0
            return
        }
        val before = _unreadable.value
        _unreadable.value = sealed.count { !opens(it.file) }
        if (keys.state != DataKeyStore.State.BUSY) {
            asked = 0
            // They open again: the names come back too.
            if (_unreadable.value < before) _list.value = load()
        } else if (asked < ASK_AGAIN_MS.size) {
            val pause = ASK_AGAIN_MS[asked++]
            scope.launch(Dispatchers.IO) {
                delay(pause)
                keys.reset()
                runCatching { checkKey(load()) }
            }
        }
    }

    @Volatile private var asked = 0

    /** Whether [file] can be opened, by its notes when they are sealed: small, and sealed at the same time. */
    private fun opens(file: File): Boolean {
        val notes = metaFile(file).baseFile
        return if (notes.isFile && SealedFile.isSealed(notes)) keys.openSealed(notes.readBytes()) != null else audioOpens(file)
    }

    /** Whether the audio itself can be opened. Reads a recording that is sealed in one piece whole. */
    private fun audioOpens(file: File): Boolean = if (ChunkedSealedFile.isChunked(file)) chunkKey(file) != null else openSealed(file) != null

    /** The data key the chunked recording [file] was sealed with, or null when there is none that opens it. */
    private fun chunkKey(file: File): ByteArray? = (listOfNotNull(keys.get(create = false)) + keys.older())
        .firstOrNull { key -> runCatching { ChunkedSealedFile.inputStream(key, file).use { it.read() } }.isSuccess }

    /** "Try again" on the Recordings screen: asks the secure hardware for the key once more. */
    fun retryKey() {
        scope.launch(Dispatchers.IO) {
            keys.reset()
            runCatching { checkKey(load()) }
        }
    }

    /**
     * The decrypted audio of the recording [file] sealed in one piece, or null when it can't be opened. Never
     * for a chunked one ([ChunkedSealedFile.isChunked]): those are too big to hold in memory.
     */
    private fun openSealed(file: File): ByteArray? = try {
        keys.openSealed(file.readBytes())
    } catch (e: Throwable) {
        null
    }

    /**
     * Decrypts the chunked sealed recording [file] into [dir] under its own name, chunk by chunk, and returns
     * that copy; null when it can't be opened or written. The copy is first written under another name and only
     * gets the recording's name once every chunk checked out, so a copy with that name is always whole.
     * [beforeRename] runs in between (the caller clears older copies there).
     */
    private fun decryptChunkedInto(file: File, dir: File, beforeRename: (part: File) -> Unit = {}): File? {
        var part: File? = null
        return try {
            val key = chunkKey(file) ?: return null
            dir.mkdirs()
            val tmp = File(dir, file.name + "." + System.nanoTime() + PART)
            part = tmp
            ChunkedSealedFile.openTo(key, file, tmp)
            beforeRename(tmp)
            val out = File(dir, file.name)
            if (!tmp.renameTo(out)) throw IOException("can't put the copy in place")
            out
        } catch (e: Throwable) {
            try {
                part?.delete()
            } catch (ignored: Throwable) {
            }
            null
        }
    }

    /** The recording's ordinary audio as a stream, or null when it's sealed and can't be opened. */
    private fun plainStream(file: File): InputStream? {
        // Opened under the lock: a file sealed right after this is still read as the ordinary file it was.
        synchronized(fileLock) {
            if (!SealedFile.isSealed(file)) return file.inputStream()
        }
        if (ChunkedSealedFile.isChunked(file)) {
            // Decrypted chunk by chunk while it is read. A chunk that doesn't check out makes the read fail, so
            // the copy being made from it fails as a whole (and is thrown away by the caller).
            return try {
                chunkKey(file)?.let { ChunkedSealedFile.inputStream(it, file) }
            } catch (e: Throwable) {
                null
            }
        }
        return openSealed(file)?.let { ByteArrayInputStream(it) }
    }

    /**
     * A file Android's player can open: the recording itself when it's an ordinary file, else a decrypted copy
     * in `cache/playback` (removed by [clearPlayback] when the player closes, and by [clearTemp] when the app
     * locks and at the next start). Null when the recording is sealed and can't be opened.
     */
    suspend fun playable(r: Recording): File? = withContext(Dispatchers.IO) {
        if (!SealedFile.isSealed(r.file)) return@withContext r.file
        if (ChunkedSealedFile.isChunked(r.file)) {
            val dir = File(context.cacheDir, PLAY_DIR)
            val copy = decryptChunkedInto(r.file, dir) { part ->
                dir.listFiles()?.forEach { if (it != part) it.delete() }
            }
            // The player was closed while a long recording was still being decrypted: nobody removes this copy.
            if (copy != null && !isActive) {
                runCatching { copy.delete() }
                return@withContext null
            }
            return@withContext copy
        }
        val plain = openSealed(r.file) ?: return@withContext null
        runCatching {
            val out = File(context.cacheDir, PLAY_DIR).apply { mkdirs() }
            out.listFiles()?.forEach { it.delete() }
            File(out, r.file.name).also { it.writeBytes(plain) }
        }.getOrNull()
    }

    /** Removes the decrypted copy of [r] made for playing (nothing to do for an ordinary file). */
    fun clearPlayback(r: Recording) {
        scope.launch(Dispatchers.IO) { runCatching { File(File(context.cacheDir, PLAY_DIR), r.file.name).delete() } }
    }

    /**
     * A file to hand to another app (Share): the recording itself when it's an ordinary file (it then stays one
     * for the rest of this run), else a decrypted copy in `cache/shared` (removed after an hour, or at the next
     * start). Null when the recording is sealed and can't be opened.
     */
    suspend fun shareable(r: Recording): File? = withContext(Dispatchers.IO) {
        val ordinary = synchronized(fileLock) {
            if (SealedFile.isSealed(r.file)) false
            else {
                pinned = pinned + r.file.name
                true
            }
        }
        if (ordinary) return@withContext r.file
        if (ChunkedSealedFile.isChunked(r.file)) {
            return@withContext decryptChunkedInto(r.file, File(context.cacheDir, SHARE_DIR))
        }
        val plain = openSealed(r.file) ?: return@withContext null
        runCatching {
            val out = File(context.cacheDir, SHARE_DIR).apply { mkdirs() }
            File(out, r.file.name).also { it.writeBytes(plain) }
        }.getOrNull()
    }

    /** Decrypted copies in the cache: the one for playing, and shared ones older than [sharedOlderThanMs]. */
    private fun wipeTemp(playback: Boolean, sharedOlderThanMs: Long) {
        runCatching {
            if (playback) File(context.cacheDir, PLAY_DIR).listFiles()?.forEach { it.delete() }
            val now = System.currentTimeMillis()
            File(context.cacheDir, SHARE_DIR).listFiles()?.forEach { if (now - it.lastModified() >= sharedOlderThanMs) it.delete() }
        }
    }

    /** App start and app lock: decrypted copies left in the cache go (shared ones once they're an hour old). */
    fun clearTemp() {
        scope.launch(Dispatchers.IO) { wipeTemp(playback = true, sharedOlderThanMs = SHARED_KEEP_MS) }
    }

    companion object {
        const val DIR = "recordings"
        /**
         * Recordings up to this size are sealed in one piece (sealing and opening hold the whole file in
         * memory); longer ones are sealed in chunks ([ChunkedSealedFile]).
         */
        const val MAX_SEAL_BYTES = 32L * 1024 * 1024
        private const val SEAL_TMP = ".seal.tmp"
        private val ASK_AGAIN_MS = listOf(1_000L, 4_000L, 15_000L, 60_000L)
        /** A decrypted copy that is still being written. */
        private const val PART = ".part"
        private const val PLAY_DIR = "playback"
        private const val SHARE_DIR = "shared"
        private const val SHARED_KEEP_MS = 3_600_000L
        /** Below this much free space a recording doesn't start, or stops. */
        const val MIN_FREE_START = 50L * 1024 * 1024
        const val MIN_FREE_KEEP = 20L * 1024 * 1024
        private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    }
}
