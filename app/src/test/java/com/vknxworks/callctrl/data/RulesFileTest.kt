package com.vknxworks.callctrl.data

import com.vknxworks.callctrl.data.quiet.QuietHours
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class RulesFileTest {
    private val dir: File = Files.createTempDirectory("rules").toFile()
    private val file = File(dir, "quiet.json")
    private val copy = File(dir, "safe/quiet.json.copy")
    private val told = ArrayList<Boolean>()
    private fun open() = RulesFile(file, copy, QuietHours.serializer(), QuietHours(), QuietHours::cleaned) { told += it }
    private val mine = QuietHours(enabled = true, startMinute = 60)

    @Test fun oneDamagedFileComesFromTheCopy() = runBlocking {
        assertTrue(open().update { mine })
        file.writeBytes(file.readBytes().dropLast(3).toByteArray())
        assertEquals(mine, open().current())
        // There twice again.
        copy.delete()
        assertEquals(mine, open().current())
        assertEquals(emptyList<Boolean>(), told)
    }

    @Test fun bothDamagedIsSaidAndNothingIsWritten() = runBlocking {
        open().update { mine }
        val whole = file.readText()
        for (f in listOf(file, copy)) f.writeText("{\"enabled\":tr")
        val r = open()
        assertEquals(QuietHours(), r.current())
        assertFalse(r.update { it.copy(enabled = true) })
        assertEquals("{\"enabled\":tr", file.readText())
        assertEquals(listOf(true), told)
        // Readable after all, at the next call.
        file.writeText(whole)
        assertEquals(mine, r.current())
        assertEquals(listOf(true, false), told)
    }

    @Test fun startingOverKeepsWhatCantBeRead() = runBlocking {
        for (f in listOf(file, copy)) { f.parentFile!!.mkdirs(); f.writeText("x${f.name}") }
        val r = open()
        r.ensureLoaded()
        assertTrue(r.startNew())
        assertFalse(r.unreadable.value)
        assertTrue(r.update { mine })
        assertEquals(mine, open().current())
        assertEquals(2, dir.list()!!.count { "unreadable" in it })
        assertTrue(r.reset())
        assertEquals(QuietHours(), open().current())
        assertEquals(listOf("safe"), dir.list()!!.toList())
    }

    @Test fun nothingSavedIsNotDamaged() = runBlocking {
        assertEquals(QuietHours(), open().current())
        assertEquals(emptyList<Boolean>(), told)
    }

    /** The file of an earlier version, and one that Android 10 was still writing. */
    @Test fun filesOfEarlierVersions() = runBlocking {
        file.writeText("""{"enabled":true,"startMinute":60}""")
        assertEquals(mine, open().current())
        file.writeText("{")
        File(dir, "quiet.json.bak").writeText("""{"enabled":true,"startMinute":120}""")
        assertEquals(120, open().current().startMinute)
    }
}
