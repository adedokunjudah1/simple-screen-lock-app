package com.simplescreenlock.app

import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

/**
 * Small storage helper for the five settings toggles.
 * All values are plain booleans, so there is no database and no extra library.
 */
object Prefs {

    private const val FILE = \"simple_screen_lock_prefs\"

    private const val KEY_LOCK_ON_LAUNCH = \"lock_on_launch\"
    private const val KEY_SHOW_NOTIFICATION = \"show_notification\"
    private const val KEY_SHOW_TILE = \"show_tile\"
    private const val KEY_VIBRATE = \"vibrate_on_lock\"
    private const val KEY_SOUND = \"play_lock_sound\"
    private const val KEY_NOTIFICATIONS_ASKED = \"notifications_asked\"

    private fun store(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun lockOnLaunch(context: Context): Boolean =
        store(context).getBoolean(KEY_LOCK_ON_LAUNCH, true)

    fun setLockOnLaunch(context: Context, value: Boolean) =
        store(context).edit().putBoolean(KEY_LOCK_ON_LAUNCH, value).apply()

    fun showNotification(context: Context): Boolean =
        store(context).getBoolean(KEY_SHOW_NOTIFICATION, true)

    fun setShowNotification(context: Context, value: Boolean) =
        store(context).edit().putBoolean(KEY_SHOW_NOTIFICATION, value).apply()

    fun showTile(context: Context): Boolean =
        store(context).getBoolean(KEY_SHOW_TILE, true)

    fun setShowTile(context: Context, value: Boolean) =
        store(context).edit().putBoolean(KEY_SHOW_TILE, value).apply()

    fun vibrateOnLock(context: Context): Boolean =
        store(context).getBoolean(KEY_VIBRATE, false)

    fun setVibrateOnLock(context: Context, value: Boolean) =
        store(context).edit().putBoolean(KEY_VIBRATE, value).apply()

    fun playLockSound(context: Context): Boolean =
        store(context).getBoolean(KEY_SOUND, false)

    fun setPlayLockSound(context: Context, value: Boolean) =
        store(context).edit().putBoolean(KEY_SOUND, value).apply()

    /** True after the app asked once for the Android 13+ notification permission. */
    fun notificationsAsked(context: Context): Boolean =
        store(context).getBoolean(KEY_NOTIFICATIONS_ASKED, false)

    fun setNotificationsAsked(context: Context, value: Boolean) =
        store(context).edit().putBoolean(KEY_NOTIFICATIONS_ASKED, value).apply()

    /**
     * True when the user has switched our Accessibility service on.
     * We read the system list; we never read screen content.
     */
    fun isAccessibilityEnabled(context: Context): Boolean {
        val component = ComponentName(context, LockAccessibilityService::class.java)
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        return enabledServices.split(':').any { entry ->
            entry.equals(component.flattenToString(), ignoreCase = true) ||
                entry.equals(component.flattenToShortString(), ignoreCase = true)
        }
    }

    /** True when the system lets this app show notifications. */
    fun canPostNotifications(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()
}
