package com.vknxworks.callctrl

import android.content.Context
import com.vknxworks.callctrl.calls.CallNotifications
import com.vknxworks.callctrl.data.CallHistory
import com.vknxworks.callctrl.data.ContactsRepository
import com.vknxworks.callctrl.data.crypto.DataKeyStore
import com.vknxworks.callctrl.data.crypto.KeystoreWrapper
import com.vknxworks.callctrl.data.lock.LockReset
import com.vknxworks.callctrl.data.lock.LockVault
import com.vknxworks.callctrl.data.notes.CallNotesStore
import com.vknxworks.callctrl.data.quiet.QuietStore
import com.vknxworks.callctrl.data.reminders.Reminders
import com.vknxworks.callctrl.data.screening.ScreeningStore
import com.vknxworks.callctrl.data.settings.SettingsRepository
import com.vknxworks.callctrl.recording.RecordingStore
import com.vknxworks.callctrl.ui.lock.AppLock
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** "Forgot PIN?" that also deletes the call recordings, as you chose (see [LockReset]). */
const val RESET_RECORDINGS = "keep, without recordings"

/** Manual dependency container; one per process. */
class AppContainer(val context: Context) {
    /** Background work that outlives a screen. A failure there must never close the app. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main + CoroutineExceptionHandler { _, _ -> })

    val settings = SettingsRepository(context, appScope)
    val contacts = ContactsRepository(context, appScope)
    val history = CallHistory(context, appScope)

    /** Call screening rules (Settings > Call screening), also read by the screening service. */
    val screening = ScreeningStore(context, appScope) { CallNotifications.rulesUnreadable(context, screening = true, it) }

    /**
     * The key finished call recordings are encrypted with at rest (`files/data.key`, wrapped by a Keystore key).
     * Making this object reads nothing; the key is only asked for on background threads, when a recording is
     * sealed or opened. Nothing on the call or screening path uses it.
     */
    private val dataKeys = DataKeyStore(context.filesDir, KeystoreWrapper(DATA_KEY_ALIAS))

    /** Call recordings (Settings > Call recording), in CallCtrl's private files. */
    val recordings = RecordingStore(context, appScope, dataKeys)

    /** Scheduled quiet mode (Settings > Quiet mode), also read by the screening service. */
    val quiet = QuietStore(context, appScope) { CallNotifications.rulesUnreadable(context, screening = false, it) }

    /** Your notes and tags on calls, sealed with the data key like recordings. */
    val notes = CallNotesStore(context.filesDir, dataKeys, appScope, ::notSaved)

    /** Call-back reminders, sealed with the data key like recordings. */
    val reminders = Reminders(context, dataKeys, appScope, ::notSaved)

    /** A note or a reminder is only in memory for now. */
    private fun notSaved() {
        android.os.Handler(android.os.Looper.getMainLooper()).post { android.widget.Toast.makeText(context, R.string.not_saved, android.widget.Toast.LENGTH_LONG).show() }
    }

    /** Open the Recordings screen (from a call-recording notification). */
    val showRecordings = MutableStateFlow(false)

    /** A number another app (or a missed call) asked to dial; the keypad picks it up. */
    val dialNumber = MutableStateFlow<String?>(null)

    /** Open the Recents tab (from the missed-call notification). */
    val showRecents = MutableStateFlow(false)

    /** The app lock's PIN and fingerprint key (the shared Ctrl series lock). */
    val vault = LockVault(context, "callctrl")

    suspend fun enableLock(pin: String) {
        AppLock.markUnlocked()
        withContext(Dispatchers.Default) { vault.setUp(pin) }
    }

    /** After the PIN was confirmed. Nothing is sealed with the lock here. Throws, still on, when it can't or the app locked. */
    fun disableLock() = vault.turnOff()

    /**
     * "Forgot PIN?", after the screen lock linked to the app lock was entered (without it the lock screen only
     * offers to erase everything). The PIN can't be recovered. Your call history and contacts belong to the phone, so they are
     * left alone; CallCtrl's own settings are reset and the lock turned off. Call recordings are deleted only when
     * you choose to ([RESET_RECORDINGS]); the app lock was what kept them private.
     * With [LockReset.ERASE], Android clears all of it. Runs to the end, also when the screen goes ([LockReset]).
     */
    fun resetLock(what: String) {
        appScope.launch {
            val ok = LockReset.run(vault, what, { LockReset.eraseApp(context) }) {
                settings.safe.wipe()
                // Something stayed: the lock stays too.
                check(screening.reset()) { "the screening rules are still there" }
                check(quiet.file.reset()) { "the quiet hours are still there" }
                if (what == RESET_RECORDINGS) check(recordings.deleteAll()) { "a recording is still there" }
            }
            if (!ok) LockReset.tellFailed(context) else if (what != LockReset.ERASE) AppLock.markUnlocked()
        }
    }

    /** At the start: a reset that was cut off goes on where it was, before anything is shown. */
    fun finishReset() {
        vault.unfinishedReset?.let(::resetLock)
    }

    fun onLocked() {
        vault.close()
        // Decrypted copies of recordings made for playing or sharing don't stay in the cache behind the lock.
        recordings.clearTemp()
    }

    fun onUnlocked() {
        AppLock.markUnlocked()
    }

    /** Starts watching contacts and call history (once their permissions are granted). */
    fun startData() {
        contacts.start()
        history.start()
    }

    init {
        AppLock.onLocked = { onLocked() }
        // Recordings: fix any cut off by a crash, then apply "Delete after" (both off the main thread).
        appScope.launch {
            recordings.clearTemp()
            recordings.repairUnfinished()
            recordings.autoDelete(settings.load().recordAutoDelete)
            // Then, in the background and only when no call is on: encrypt finished recordings that aren't yet.
            recordings.reload()
        }
        // Notes on calls, and the alarms of call-back reminders (alarms don't survive a restart of the phone).
        notes.start()
        reminders.start()
    }

    private companion object {
        const val DATA_KEY_ALIAS = "callctrl_data_at_rest"
    }
}

val Context.container: AppContainer
    get() = (applicationContext as CallCtrlApp).container
