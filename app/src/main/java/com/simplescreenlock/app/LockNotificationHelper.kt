package com.simplescreenlock.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/**
 * Builds the silent, low-priority "Tap to Lock Screen" notification.
 * The notification is optional and can be turned off in Settings.
 */
object LockNotificationHelper {

    private const val CHANNEL_ID = "lock_shortcut"
    private const val NOTIFICATION_ID = 1001

    /**
     * Shows the notification when the toggle is on and notifications are
     * allowed. Otherwise it hides it. Safe to call often.
     */
    fun update(context: Context) {
        val manager = NotificationManagerCompat.from(context)

        if (!Prefs.showNotification(context) || !manager.areNotificationsEnabled()) {
            manager.cancel(NOTIFICATION_ID)
            return
        }

        createChannel(context)

        try {
            manager.notify(NOTIFICATION_ID, buildNotification(context))
        } catch (e: SecurityException) {
            // The user revoked the notification permission. Nothing else to do.
        }
    }

    /** Creates the low-importance channel. It is silent and never vibrates. */
    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.channel_description)
            setSound(null, null)
            enableVibration(false)
            enableLights(false)
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(context: Context): Notification {
        // Both the tap and the "Lock Now" button open MainActivity in lock mode.
        val lockIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_LOCK
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val tapIntent = PendingIntent.getActivity(context, 10, lockIntent, flags)
        val buttonIntent = PendingIntent.getActivity(context, 11, lockIntent, flags)

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notification_title))
            .setContentText(context.getString(R.string.notification_text))
            .setContentIntent(tapIntent)
            .addAction(
                R.drawable.ic_notification,
                context.getString(R.string.notification_button),
                buttonIntent
            )
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setSilent(true)
            .build()
    }
}
