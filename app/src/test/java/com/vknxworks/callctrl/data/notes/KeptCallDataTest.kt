package com.vknxworks.callctrl.data.notes

import com.vknxworks.callctrl.data.crypto.DataKeyStore
import com.vknxworks.callctrl.data.crypto.KeyWrapper
import com.vknxworks.callctrl.data.reminders.Reminder
import com.vknxworks.callctrl.data.reminders.Reminders
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Notes and reminders that open again join the newer ones, without what was removed since. */
class KeptCallDataTest {
    @get:Rule val folder = TemporaryFolder()
    private val dir get() = folder.root

    private val keys by lazy {
        DataKeyStore(dir, object : KeyWrapper {
            override fun wrap(plain: ByteArray) = plain.reversedArray()
            override fun unwrap(wrapped: ByteArray) = wrapped.reversedArray()
        })
    }

    private fun aside(name: String) = File(dir, name).renameTo(File(dir, "$name.unreadable-1"))
    private fun notes(vararg n: CallNote) = n.associateBy { CallNoteRules.key(it.callId, it.date) }

    @Test fun notes() {
        CallNotesStore.file(dir, keys).save(notes(CallNote(1, 1, "old"), CallNote(2, 2, "two"), CallNote(3, 3, "removed")))
        aside("call_notes.bin")
        CallNotesStore.file(dir, keys).save(notes(CallNote(1, 1, "new")))
        val all = CallNotesStore.file(dir, keys, gone = setOf(CallNoteRules.key(3, 3))).load()!!
        assertEquals(setOf("new", "two"), all.values.map { it.note }.toSet())
    }

    @Test fun reminders() {
        val day = 24 * 60 * 60_000L
        Reminders.file(dir, keys).save(listOf(Reminder(1, "1", "past", 5 * day), Reminder(2, "2", "just missed", 10 * day - 1), Reminder(3, "3", "later", 11 * day), Reminder(4, "4", "removed", 11 * day)))
        aside("reminders.bin")
        Reminders.file(dir, keys).save(listOf(Reminder(5, "5", "new", 10 * day + 1)))
        val all = Reminders.file(dir, keys, gone = setOf(4L), now = { 10 * day }).load()!!
        assertEquals(listOf("just missed", "new", "later"), all.map { it.name })
    }

    /** An export says so when notes are missing in it: while the key is busy, and while earlier ones are only kept aside. */
    @Test fun wholeOnlyWithEveryNote() = kotlinx.coroutines.runBlocking {
        var busy = false
        fun keys() = DataKeyStore(dir, object : KeyWrapper {
            override fun wrap(plain: ByteArray) = plain.reversedArray()
            override fun unwrap(wrapped: ByteArray) = if (busy) error("busy") else wrapped.reversedArray()
            override fun isBusy(error: Throwable) = busy
        })
        val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Default)
        try {
            assertEquals(true, CallNotesStore(dir, keys(), scope).apply { start() }.whole())
            CallNotesStore.file(dir, keys()).save(notes(CallNote(1, 1, "old")))
            CallNotesStore(dir, keys(), scope).apply { start() }.let { assertEquals(true, it.whole()); assertEquals(1, it.notes.value.size) }
            busy = true
            assertEquals(false, CallNotesStore(dir, keys(), scope).apply { start() }.whole())
            busy = false
            File(dir, "call_notes.bin").writeText("damaged"); aside("call_notes.bin")
            assertEquals(false, CallNotesStore(dir, keys(), scope).apply { start() }.whole())
        } finally {
            scope.coroutineContext[kotlinx.coroutines.Job]!!.cancel()
        }
    }
}
