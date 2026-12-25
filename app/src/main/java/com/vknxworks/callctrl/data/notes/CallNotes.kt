package com.vknxworks.callctrl.data.notes

import java.io.File
import com.vknxworks.callctrl.data.crypto.KeptFile
import com.vknxworks.callctrl.data.crypto.Kept
import com.vknxworks.callctrl.data.crypto.DataKeyStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/**
 * Your own note and tags on one call. The call itself stays in Android's call log; this only says which call
 * ([callId] and [date], the call log's own number and time of the call) and what you wrote.
 */
@Serializable
data class CallNote(
    val callId: Long,
    val date: Long,
    val note: String = "",
    val tags: List<String> = emptyList(),
) {
    val empty: Boolean get() = note.isBlank() && tags.isEmpty()
}

/** How long a change that can't be saved is tried again: for a day, as long as the app runs. */
internal val KEEP_TRYING: List<Long> = listOf(300L, 1_000L, 4_000L, 15_000L, 60_000L) + List(288) { 300_000L }

/** Rules for notes and tags. Pure Kotlin. */
object CallNoteRules {
    const val MAX_NOTE = 500
    const val MAX_TAGS = 8
    const val MAX_TAG = 24

    /** The key of the call a note belongs to. The time is part of it: the call log reuses numbers of deleted calls. */
    fun key(callId: Long, date: Long): String = "$callId@$date"

    /** "work, Follow up ,#work" becomes [work, follow up]: trimmed, without #, lower case, no doubles. */
    fun parseTags(text: String): List<String> = text.split(',', ';', '\n')
        .map { it.trim().trimStart('#').trim().lowercase().take(MAX_TAG) }
        .filter { it.isNotEmpty() }
        .distinct()
        .take(MAX_TAGS)

    fun clean(note: CallNote): CallNote = note.copy(
        note = note.note.trim().take(MAX_NOTE),
        tags = parseTags(note.tags.joinToString(",")),
    )

    /** Whether [note] has [query] in its text or as (the start of) a tag. A leading # looks at tags only. */
    fun matches(note: CallNote, query: String): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return false
        if (q.startsWith("#")) {
            val tag = q.trimStart('#')
            return tag.isNotEmpty() && note.tags.any { it.startsWith(tag) }
        }
        return note.note.lowercase().contains(q) || note.tags.any { it.startsWith(q) }
    }
}

/**
 * Notes and tags on calls, kept in one file sealed with the app's data key (`files/call_notes.bin`), like
 * finished recordings. Read once, in the background; nothing on the call or screening path touches it.
 *
 * Notes that can't be opened are kept and come back by themselves ([Kept]); new ones can be made meanwhile.
 */
class CallNotesStore(dir: File, keys: DataKeyStore, scope: CoroutineScope, onNotSaved: () -> Unit = {}) {
    private val _notes = MutableStateFlow<Map<String, CallNote>>(emptyMap())
    /** Notes by [CallNoteRules.key]. */
    val notes: StateFlow<Map<String, CallNote>> = _notes

    /** Removed in this run: a file that opens later doesn't bring them back. */
    private val gone = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    private val kept = Kept(file(dir, keys, gone), emptyMap(), keys, scope, onChange = { _notes.value = it }, goOn = true, onNotSaved = onNotSaved, retries = KEEP_TRYING)

    /** The notes file is there but can't be opened right now. */
    val unreadable: StateFlow<Boolean> = kept.unreadable

    /** Earlier notes that can't be opened are kept: that file, or one from before a new start. */
    val aside: StateFlow<Boolean> = kept.aside

    fun start() = kept.start()

    /** Tries the notes file again after it couldn't be opened. */
    fun retry() = kept.retry()

    /** Whether [notes] is all of them, once they were read: false while earlier ones can't be opened. */
    suspend fun whole(): Boolean {
        kept.ready.first { it }
        return !kept.unreadable.value && !kept.aside.value
    }

    /** Saves [note] (an empty one removes it). */
    suspend fun put(note: CallNote) {
        val clean = CallNoteRules.clean(note)
        val key = CallNoteRules.key(clean.callId, clean.date)
        if (clean.empty) gone += key else gone -= key
        kept.change { map -> if (clean.empty) map - key else map + (key to clean) }
    }

    /** The calls are deleted: so are their notes. */
    suspend fun forget(keys: Collection<String>) {
        if (keys.isEmpty()) return
        gone += keys
        kept.change { map -> map - keys.toSet() }
    }

    /** The whole call history was cleared: every note goes, also the ones that can't be opened. Throws an IOException when one stays. */
    suspend fun forgetAll() = kept.wipe()

    companion object {
        private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        private val serializer = ListSerializer(CallNote.serializer())

        internal fun file(dir: File, keys: DataKeyStore, gone: Set<String> = emptySet()) = KeptFile(
            dir, "call_notes.bin", keys, emptyMap(),
            decode = { text -> json.decodeFromString(serializer, text).associateBy { CallNoteRules.key(it.callId, it.date) } },
            encode = { json.encodeToString(serializer, it.values.toList()) },
            merge = { now, older -> older.filterKeys { it !in gone } + now },
        )
    }
}
