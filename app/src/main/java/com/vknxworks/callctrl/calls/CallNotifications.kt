package com.vknxworks.callctrl.calls

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Person
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.Icon
import android.net.Uri
import com.vknxworks.callctrl.MainActivity
import com.vknxworks.callctrl.R
import com.vknxworks.callctrl.container
import com.vknxworks.callctrl.data.Phone

/**
 * The call notifications: a full-screen one for an incoming call (the call screen on the lock screen, a banner
 * otherwise), an ongoing one with hang up, and missed calls.
 */
object CallNotifications {
    const val CH_INCOMING = "incoming_calls"
    const val CH_ONGOING = "ongoing_calls"
    const val CH_MISSED = "missed_calls"
    const val CH_SCREENED = "screened_calls"
    const val CH_REMINDER = "call_back_reminders"
    private const val ID_CALL = 1
    const val ID_MISSED = 2
    private const val ID_SCREENED = 3
    private const val ID_RULES = 4
    private const val ID_QUIET = 5
    /** Call-back reminders use this number plus the reminder's own, so several can show at once. */
    private const val ID_REMINDER_BASE = 1000
    private var screenedCount = 0
    private val photos = android.util.LruCache<String, Bitmap>(8)

    @Volatile private var channelsMade = false

    fun channels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        nm.createNotificationChannel(NotificationChannel(CH_INCOMING, context.getString(R.string.ch_incoming), NotificationManager.IMPORTANCE_HIGH).apply {
            description = context.getString(R.string.ch_incoming_desc)
            // Android plays the ringtone itself (with each contact's own ringtone), so the notification stays quiet.
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        })
        nm.createNotificationChannel(NotificationChannel(CH_ONGOING, context.getString(R.string.ch_ongoing), NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = context.getString(R.string.ch_ongoing_desc)
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        })
        nm.createNotificationChannel(NotificationChannel(CH_MISSED, context.getString(R.string.ch_missed), NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = context.getString(R.string.ch_missed_desc)
        })
        nm.createNotificationChannel(NotificationChannel(CH_REMINDER, context.getString(R.string.ch_reminder), NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = context.getString(R.string.ch_reminder_desc)
        })
        // Rejected by call screening: quiet (no sound, no vibration, no banner), only in the notification shade.
        nm.createNotificationChannel(NotificationChannel(CH_SCREENED, context.getString(R.string.ch_screened), NotificationManager.IMPORTANCE_LOW).apply {
            description = context.getString(R.string.ch_screened_desc)
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        })
    }

    private fun callScreen(context: Context): PendingIntent = PendingIntent.getActivity(
        context, 0,
        Intent(context, InCallActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun action(context: Context, action: String, req: Int): PendingIntent = PendingIntent.getBroadcast(
        context, req,
        Intent(context, CallActionReceiver::class.java).setAction(action),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun person(context: Context, info: CallInfo): Person {
        val photo: Bitmap? = info.caller.photoUri?.let { uri ->
            photos.get(uri) ?: runCatching { context.contentResolver.openInputStream(Uri.parse(uri))?.use { BitmapFactory.decodeStream(it) } }.getOrNull()?.also { photos.put(uri, it) }
        }
        val name = info.caller.name ?: info.number?.let { Phone.format(context, it) } ?: context.getString(R.string.unknown_caller)
        return Person.Builder().setName(name).setImportant(true).apply { if (photo != null) setIcon(Icon.createWithBitmap(photo)) }.build()
    }

    /** Shows the notification for the most important call: ringing first, then the ongoing one. */
    fun update(context: Context, calls: List<CallInfo>) {
        // Runs on every change during a call; the channels only need making once per process.
        if (!channelsMade) {
            channels(context)
            channelsMade = true
        }
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val main = calls.firstOrNull { it.ringing } ?: calls.firstOrNull { !it.ended }
        if (main == null) {
            nm.cancel(ID_CALL)
            return
        }
        val who = person(context, main)
        val n = if (main.ringing) {
            Notification.Builder(context, CH_INCOMING)
                .setSmallIcon(R.drawable.ic_stat_call)
                .setStyle(Notification.CallStyle.forIncomingCall(who, action(context, CallActionReceiver.DECLINE, 1), action(context, CallActionReceiver.ANSWER, 2)))
                .setContentText(main.accountLabel ?: context.getString(R.string.state_incoming))
                .setCategory(Notification.CATEGORY_CALL)
                .setFullScreenIntent(callScreen(context), true)
                .setContentIntent(callScreen(context))
                .setOngoing(true)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .build()
        } else {
            val text = when {
                main.held -> context.getString(R.string.state_held)
                main.outgoing -> context.getString(R.string.state_calling)
                main.choosingSim -> context.getString(R.string.state_choose_sim)
                else -> context.getString(R.string.state_ongoing)
            }
            Notification.Builder(context, CH_ONGOING)
                .setSmallIcon(R.drawable.ic_stat_call)
                .setStyle(Notification.CallStyle.forOngoingCall(who, action(context, CallActionReceiver.HANG_UP, 3)))
                .setContentText(text)
                .setCategory(Notification.CATEGORY_CALL)
                .setUsesChronometer(main.active && main.connectedAt > 0)
                .apply { if (main.connectedAt > 0) setWhen(main.connectedAt) }
                .setShowWhen(main.active)
                .setFullScreenIntent(callScreen(context), false)
                .setContentIntent(callScreen(context))
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .build()
        }
        runCatching { nm.notify(ID_CALL, n) }
    }

    fun cancelAll(context: Context) {
        context.getSystemService(NotificationManager::class.java)?.cancel(ID_CALL)
    }

    /** "Missed call from Anna" (or "3 missed calls"), with call back and message. */
    fun missed(context: Context, count: Int, number: String?) {
        channels(context)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (count <= 0) {
            nm.cancel(ID_MISSED)
            return
        }
        val caller = number?.takeIf { it.isNotBlank() }?.let { com.vknxworks.callctrl.data.ContactsRepository.lookup(context, it) }
        val who = caller?.name ?: number?.takeIf { it.isNotBlank() }?.let { Phone.format(context, it) } ?: context.getString(R.string.unknown_caller)
        val open = PendingIntent.getActivity(
            context, 10,
            Intent(context, MainActivity::class.java).setAction(MainActivity.ACTION_SHOW_RECENTS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val b = Notification.Builder(context, CH_MISSED)
            .setSmallIcon(R.drawable.ic_stat_missed)
            .setContentTitle(if (count == 1) context.getString(R.string.missed_one) else context.resources.getQuantityString(R.plurals.missed_many, count, count))
            .setContentText(if (count == 1) who else context.getString(R.string.missed_last, who))
            .setCategory(Notification.CATEGORY_MISSED_CALL)
            .setContentIntent(open)
            .setAutoCancel(true)
            // The caller's name only shows on the lock screen when the phone allows private notification content.
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setPublicVersion(
                Notification.Builder(context, CH_MISSED).setSmallIcon(R.drawable.ic_stat_missed)
                    .setContentTitle(context.resources.getQuantityString(R.plurals.missed_many, count, count)).build(),
            )
        if (count == 1 && !number.isNullOrBlank()) {
            val callBack = callBack(context, number, 11, ID_MISSED)
            val message = PendingIntent.getActivity(
                context, 12,
                messageIntent(context, number),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            // Calling from the phone's lock screen needs the phone unlocked first, so nobody can call out from it.
            b.addAction(
                Notification.Action.Builder(Icon.createWithResource(context, R.drawable.ic_stat_call), context.getString(R.string.call_back), callBack)
                    .setAuthenticationRequired(true)
                    .build(),
            )
            b.addAction(Notification.Action.Builder(Icon.createWithResource(context, R.drawable.ic_stat_message), context.getString(R.string.message), message).build())
            val remind = PendingIntent.getBroadcast(
                context, 13,
                Intent(context, CallActionReceiver::class.java).setAction(CallActionReceiver.REMIND)
                    .putExtra(CallActionReceiver.EXTRA_NUMBER, number)
                    .putExtra(CallActionReceiver.EXTRA_NAME, caller?.name.orEmpty()),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            b.addAction(Notification.Action.Builder(Icon.createWithResource(context, R.drawable.ic_stat_missed), context.getString(R.string.remind_in_hour), remind).build())
        }
        runCatching { nm.notify(ID_MISSED, b.build()) }
    }

    /**
     * The "Call back" button of a notification. Normally it places the call straight away; with "Confirm before
     * calling" on it opens the keypad with the number filled in instead, so a slip of the thumb doesn't call.
     * Reads the saved settings: call it off the main thread. [cancelId] is the notification to take away.
     */
    private fun callBack(context: Context, number: String, request: Int, cancelId: Int): PendingIntent {
        val confirm = runCatching { kotlinx.coroutines.runBlocking { context.container.settings.load().confirmCalls } }.getOrDefault(false)
        return if (confirm) {
            PendingIntent.getActivity(
                context, request,
                Intent(context, MainActivity::class.java).setAction(Intent.ACTION_DIAL).setData(Uri.fromParts("tel", number, null))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        } else {
            PendingIntent.getBroadcast(
                context, request,
                Intent(context, CallActionReceiver::class.java).setAction(CallActionReceiver.CALL_BACK)
                    .setData(Uri.fromParts("callctrl-call", request.toString(), null))
                    .putExtra(CallActionReceiver.EXTRA_NUMBER, number)
                    .putExtra(CallActionReceiver.EXTRA_NOTIFICATION, cancelId),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        }
    }

    /**
     * "Call back Sam": the reminder you set on a call. The name only shows on the lock screen when the phone
     * allows private notification content. Call it off the main thread.
     */
    fun reminder(context: Context, id: Long, number: String, savedName: String) {
        channels(context)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val notificationId = ID_REMINDER_BASE + (id % 100_000L).toInt()
        val found = runCatching { com.vknxworks.callctrl.data.ContactsRepository.lookup(context, number).name }.getOrNull()
        val who = found ?: savedName.takeIf { it.isNotBlank() } ?: Phone.format(context, number).ifBlank { number }
        val request = 100 + (id % 100_000L).toInt() * 4
        val open = PendingIntent.getActivity(
            context, request,
            Intent(context, MainActivity::class.java).setAction(Intent.ACTION_DIAL).setData(Uri.fromParts("tel", number, null))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val message = PendingIntent.getActivity(
            context, request + 1,
            messageIntent(context, number),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val title = context.getString(R.string.reminder_title, who)
        val n = Notification.Builder(context, CH_REMINDER)
            .setSmallIcon(R.drawable.ic_stat_call)
            .setContentTitle(title)
            .setContentText(if (who == number) context.getString(R.string.reminder_text) else Phone.format(context, number).ifBlank { number })
            .setCategory(Notification.CATEGORY_REMINDER)
            .setContentIntent(open)
            .setAutoCancel(true)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setPublicVersion(
                Notification.Builder(context, CH_REMINDER).setSmallIcon(R.drawable.ic_stat_call)
                    .setContentTitle(context.getString(R.string.reminder_public)).build(),
            )
            // Calling from the phone's lock screen needs the phone unlocked first, so nobody can call out from it.
            .addAction(
                Notification.Action.Builder(Icon.createWithResource(context, R.drawable.ic_stat_call), context.getString(R.string.action_call), callBack(context, number, request + 2, notificationId))
                    .setAuthenticationRequired(true)
                    .build(),
            )
            .addAction(Notification.Action.Builder(Icon.createWithResource(context, R.drawable.ic_stat_message), context.getString(R.string.message), message).build())
            .build()
        runCatching { nm.notify(notificationId, n) }
    }

    /** The screening rules or quiet mode can't be read, so calls ring without them; gone again when they can. */
    fun rulesUnreadable(context: Context, screening: Boolean, unreadable: Boolean) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val id = if (screening) ID_RULES else ID_QUIET
        if (!unreadable) return nm.cancel(id)
        channels(context)
        val open = PendingIntent.getActivity(
            context, 20 + id,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val body = context.getString(if (screening) R.string.rules_unreadable_note else R.string.quiet_unreadable_note)
        val n = Notification.Builder(context, CH_REMINDER)
            .setSmallIcon(R.drawable.ic_stat_blocked)
            .setContentTitle(context.getString(if (screening) R.string.rules_unreadable else R.string.quiet_unreadable))
            .setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body))
            .setCategory(Notification.CATEGORY_ERROR)
            .setContentIntent(open)
            .setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .build()
        runCatching { nm.notify(id, n) }
    }

    /**
     * "Rejected a call from +44 20 …": a quiet notification after call screening rejected a call. Calls rejected
     * while it's still showing are counted on it. Tapping it opens Recents.
     */
    @Synchronized
    fun screened(context: Context, number: String?) {
        channels(context)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val stillShowing = runCatching { nm.activeNotifications.any { it.id == ID_SCREENED } }.getOrDefault(false)
        screenedCount = if (stillShowing) screenedCount + 1 else 1
        val count = screenedCount
        val who = number?.let { Phone.format(context, it) } ?: context.getString(R.string.unknown_caller)
        val open = PendingIntent.getActivity(
            context, 20,
            Intent(context, MainActivity::class.java).setAction(MainActivity.ACTION_SHOW_RECENTS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val title = context.resources.getQuantityString(R.plurals.screened_title, count, count)
        val n = Notification.Builder(context, CH_SCREENED)
            .setSmallIcon(R.drawable.ic_stat_blocked)
            .setContentTitle(title)
            .setContentText(if (count == 1) who else context.getString(R.string.screened_last, who))
            .setCategory(Notification.CATEGORY_STATUS)
            .setContentIntent(open)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setPublicVersion(Notification.Builder(context, CH_SCREENED).setSmallIcon(R.drawable.ic_stat_blocked).setContentTitle(title).build())
            .build()
        runCatching { nm.notify(ID_SCREENED, n) }
    }

    /**
     * "Message" on a notification: opens the number in your messaging app. It goes to the phone's default SMS app
     * by name when there is one, so no other app can put itself in between; the notification's intent can't be
     * changed by whoever fires it (FLAG_IMMUTABLE).
     */
    private fun messageIntent(context: Context, number: String): Intent =
        Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", number, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .setPackage(runCatching { android.provider.Telephony.Sms.getDefaultSmsPackage(context) }.getOrNull())
}
