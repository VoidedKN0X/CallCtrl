package com.vknxworks.callctrl.data.reminders

import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.combine
import java.io.File
import com.vknxworks.callctrl.data.crypto.KeptFile
import com.vknxworks.callctrl.data.crypto.Kept
import com.vknxworks.callctrl.data.crypto.DataKeyStore
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.vknxworks.callctrl.calls.CallNotifications
import com.vknxworks.callctrl.container
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.util.Calendar

/** "Remind me to call this number back at [at]". */
@Serializable
data class Reminder(
    val id: Long,
    val number: String,
    /** The caller's name when the reminder was made (shown if the contact can't be looked up later). */
    val name: String = "",
    /** Milliseconds since 1970. */
    val at: Long,
)

/** The times offered for a call-back reminder. Pure Kotlin. */
object ReminderTimes {
    const val MAX_REMINDERS = 50

    enum class Choice { MIN_15, MIN_30, HOUR_1, HOUR_3, EVENING, TOMORROW }

    /** When [choice] is, counted from [now]; null when it isn't on offer any more (this evening, after 18:30). */
    fun at(choice: Choice, now: Long, calendar: Calendar = Calendar.getInstance()): Long? = when (choice) {
        Choice.MIN_15 -> now + 15 * MINUTE
        Choice.MIN_30 -> now + 30 * MINUTE
        Choice.HOUR_1 -> now + 60 * MINUTE
        Choice.HOUR_3 -> now + 180 * MINUTE
        Choice.EVENING -> {
            calendar.timeInMillis = now
            calendar.set(Calendar.HOUR_OF_DAY, 19)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            calendar.timeInMillis.takeIf { it - now >= 30 * MINUTE }
        }
        Choice.TOMORROW -> {
            calendar.timeInMillis = now
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 9)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            calendar.timeInMillis
        }
    }

    private const val MINUTE = 60_000L
}

/**
 * Call-back reminders: kept in one file sealed with the app's data key (`files/reminders.bin`), and handed to
 * Android's alarm clock, which wakes CallCtrl at the chosen time to show a notification. The alarms are inexact
 * on purpose (no extra permission): Android may show a reminder a few minutes late while the phone is idle.
 * Alarms don't survive a restart, so they are set again when the phone starts and when CallCtrl starts.
 *
 * Reminders that can't be opened are kept and come back by themselves ([Kept]); new ones can be set meanwhile.
 */
class Reminders(private val context: Context, keys: DataKeyStore, scope: CoroutineScope, onNotSaved: () -> Unit = {}) {
    private val _items = MutableStateFlow<List<Reminder>>(emptyList())
    val items: StateFlow<List<Reminder>> = _items

    /** Removed in this run: a file that opens later doesn't bring them back. */
    private val gone = java.util.Collections.synchronizedSet(mutableSetOf<Long>())

    private val kept = Kept(file(context.filesDir, keys, gone), emptyList(), keys, scope, onChange = ::show, goOn = true, onNotSaved = onNotSaved, retries = com.vknxworks.callctrl.data.notes.KEEP_TRYING)

    /** The reminders file is there but can't be opened right now. */
    val unreadable: StateFlow<Boolean> = kept.unreadable

    /** Earlier reminders that can't be opened are kept: that file, or one from before a new start. */
    val aside: StateFlow<Boolean> = kept.aside

    /** Reads the reminders and sets their alarms again. Once per start. */
    fun start() = kept.start()

    fun retry() = kept.retry()

    /** Every reminder that is new here gets its alarm: also the ones just read, and earlier ones that open again. */
    private fun show(list: List<Reminder>) {
        val had = _items.value.mapTo(HashSet()) { it.id }
        _items.value = list
        list.forEach { if (it.id !in had) setAlarm(it) }
    }

    /** Waits until the reminders are read and their alarms set, a few seconds longer when the phone's secure storage is busy. */
    suspend fun await() {
        withTimeoutOrNull(8_000) { combine(kept.ready, kept.unreadable) { ready, shut -> ready && !shut }.first { it } }
    }

    /** Adds a reminder and sets its alarm. Null when there are too many. */
    suspend fun add(number: String, name: String, at: Long): Reminder? = withContext(Dispatchers.IO) {
        if (number.isBlank()) return@withContext null
        var item: Reminder? = null
        kept.change { list ->
            if (list.size >= ReminderTimes.MAX_REMINDERS) return@change list
            val id = (list.maxOfOrNull { it.id } ?: 0L).coerceAtLeast(System.currentTimeMillis() / 1000) + 1
            val new = Reminder(id, number.take(64), name.take(80), at)
            item = new
            (list + new).sortedBy { it.at }
        }
        item
    }

    /** Removes a reminder (cancelled, or shown). */
    suspend fun remove(id: Long) = withContext(Dispatchers.IO) {
        cancelAlarm(id)
        gone += id
        kept.change { list -> if (list.none { it.id == id }) list else list.filterNot { it.id == id } }
        Unit
    }

    private fun alarmIntent(item: Reminder): PendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, ReminderReceiver::class.java)
            .setAction(ReminderReceiver.ACTION_FIRE)
            // One PendingIntent per reminder: the data makes them differ.
            .setData(Uri.fromParts("callctrl-reminder", item.id.toString(), null))
            .putExtra(ReminderReceiver.EXTRA_ID, item.id)
            .putExtra(ReminderReceiver.EXTRA_NUMBER, item.number)
            .putExtra(ReminderReceiver.EXTRA_NAME, item.name),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun setAlarm(item: Reminder) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        // Inexact, but allowed while the phone is idle. A time that has passed fires straight away.
        runCatching { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, item.at, alarmIntent(item)) }
    }

    private fun cancelAlarm(id: Long) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        runCatching { am.cancel(alarmIntent(Reminder(id, "", "", 0L))) }
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        private val serializer = ListSerializer(Reminder.serializer())
        private const val DAY = 24 * 60 * 60_000L

        internal fun file(dir: File, keys: DataKeyStore, gone: Set<Long> = emptySet(), now: () -> Long = System::currentTimeMillis) = KeptFile(
            dir, "reminders.bin", keys, emptyList(),
            decode = { text -> json.decodeFromString(serializer, text).sortedBy { it.at } },
            encode = { json.encodeToString(serializer, it) },
            // One that was due longer ago is no use any more.
            merge = { here, older -> (here + older.filter { o -> o.id !in gone && o.at > now() - DAY && here.none { it.id == o.id } }).sortedBy { it.at } },
        )
    }
}

/**
 * Android's alarm for a call-back reminder, and the phone starting up again (alarms are forgotten then).
 * Not exported: only Android's alarm clock (through CallCtrl's own immutable PendingIntent) and the system's
 * start-up broadcast reach it.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext
        when (intent.action) {
            ACTION_FIRE -> {
                val id = intent.getLongExtra(EXTRA_ID, 0L)
                val number = intent.getStringExtra(EXTRA_NUMBER).orEmpty()
                val name = intent.getStringExtra(EXTRA_NAME).orEmpty()
                if (number.isBlank()) return
                val pending = goAsync()
                Thread {
                    try {
                        CallNotifications.reminder(app, id, number, name)
                        runBlocking {
                            val reminders = app.container.reminders
                            reminders.await()
                            reminders.remove(id)
                        }
                    } catch (e: Throwable) {
                        // The notification is what matters; the list is tidied at the next start.
                    } finally {
                        pending.finish()
                    }
                }.start()
            }
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED -> {
                val pending = goAsync()
                Thread {
                    try {
                        runBlocking { app.container.reminders.await() }
                        // A restart stops Shizuku: say so now when calls are meant to be recorded on their own.
                        val mode = runBlocking { app.container.settings.load().recordMode }
                        com.vknxworks.callctrl.recording.RecordingNotifications.checkAfterRestart(app, mode)
                    } catch (e: Throwable) {
                    } finally {
                        pending.finish()
                    }
                }.start()
            }
        }
    }

    companion object {
        const val ACTION_FIRE = "com.vknxworks.callctrl.REMINDER"
        const val EXTRA_ID = "id"
        const val EXTRA_NUMBER = "number"
        const val EXTRA_NAME = "name"
    }
}
