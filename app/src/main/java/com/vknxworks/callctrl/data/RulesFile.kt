package com.vknxworks.callctrl.data

import com.vknxworks.callctrl.data.crypto.LastGood
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.io.File

/**
 * One file with choices the call screening service needs for every incoming call (`screening.json`, `quiet.json`), not
 * encrypted: it must never wait for a key. Kept twice ([LastGood]).
 *
 * When neither copy can be read that isn't "nothing chosen": [unreadable] is set, calls ring as if there were no rules,
 * nothing is written, and it is read again at the next call. Only [startNew], your own choice, begins with new ones; what
 * can't be read is kept aside then.
 */
class RulesFile<T : Any>(
    private val file: File,
    copy: File,
    private val serializer: KSerializer<T>,
    private val default: T,
    private val clean: (T) -> T = { it },
    /** Told once when it can't be read, and once when it can again. */
    private val onUnreadable: (Boolean) -> Unit = {},
) {
    private val kept = LastGood(file, copy) { parse(it) != null }
    private val lock = Mutex()
    private val _value = MutableStateFlow(default)
    val value: StateFlow<T> = _value

    private val _unreadable = MutableStateFlow(false)
    val unreadable: StateFlow<Boolean> = _unreadable

    @Volatile private var loaded = false

    private fun parse(bytes: ByteArray): T? = runCatching { clean(json.decodeFromString(serializer, bytes.decodeToString())) }.getOrNull()

    /** What was chosen, read from disk the first time (call off the main thread). */
    fun current(): T {
        ensureLoaded()
        return _value.value
    }

    @Synchronized
    fun ensureLoaded() {
        if (loaded) return
        // Android 10 and older kept the old file under this name while a new one was written.
        val before = File(file.path + ".bak")
        if (before.exists() && runCatching { parse(before.readBytes()) }.getOrNull() != null) before.renameTo(file)
        val found = kept.read()
        val read = found.bytes?.let(::parse)
        if (read != null) {
            _value.value = read
            // From the copy: written back, so it is there twice again.
            if (found.state == LastGood.State.RESCUED) kept.write(found.bytes)
        }
        loaded = found.state != LastGood.State.UNREADABLE
        tell(!loaded)
    }

    private fun tell(now: Boolean) {
        if (_unreadable.value == now) return
        _unreadable.value = now
        onUnreadable(now)
    }

    /**
     * Saves a change. False: it isn't on the phone's storage. When the storage fails the change is kept for this session;
     * while [unreadable] nothing changes at all.
     */
    suspend fun update(transform: (T) -> T): Boolean = withContext(Dispatchers.IO) {
        lock.withLock {
            ensureLoaded()
            if (_unreadable.value) return@withLock false
            write(clean(transform(_value.value)))
        }
    }

    private fun write(next: T): Boolean {
        _value.value = next
        return kept.write(json.encodeToString(serializer, next).encodeToByteArray())
    }

    /** "Try again". */
    suspend fun retry() = withContext(Dispatchers.IO) { ensureLoaded() }

    /** Your own choice after [unreadable]. False: nothing changed. */
    suspend fun startNew(): Boolean = withContext(Dispatchers.IO) {
        lock.withLock {
            if (!_unreadable.value) return@withLock true
            if (!write(default)) return@withLock false
            loaded = true
            tell(false)
            true
        }
    }

    /** "Forgot PIN?": back to the defaults, and nothing of before stays, also not what couldn't be read. */
    suspend fun reset(): Boolean = withContext(Dispatchers.IO) {
        lock.withLock {
            val gone = kept.wipe()
            _value.value = default
            loaded = true
            tell(false)
            gone
        }
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    }
}
