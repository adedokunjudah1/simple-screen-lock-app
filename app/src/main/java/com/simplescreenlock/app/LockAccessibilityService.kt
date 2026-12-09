package com.simplescreenlock.app

import android.accessibilityservice.AccessibilityButtonController
import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.RequiresApi

/**
 * The only service in the app.
 *
 * It does one thing: it lets the app ask Android to turn the screen off with
 * the official accessibility action GLOBAL_ACTION_LOCK_SCREEN (Android 9+).
 * The service does not read window content and does not watch what you type.
 *
 * The same service also supports the Accessibility Button: the user picks
 * Simple Screen Lock in Settings > Accessibility > Accessibility button.
 */
class LockAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        // Keep the "Tap to Lock Screen" notification in sync when the service starts.
        LockNotificationHelper.update(this)

        // Accessibility Button support (Android 8.0+).
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            registerAccessibilityButton()
        }
    }

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        return super.onUnbind(intent)
    }

    /** Required by the API. This app does not use accessibility events. */
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    /** Required by the API. */
    override fun onInterrupt() = Unit

    /**
     * Listens for the Accessibility Button.
     * Android 14 removed the old onAccessibilityButtonClicked callback, so the
     * official AccessibilityButtonController is used instead.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    private fun registerAccessibilityButton() {
        val callback = object : AccessibilityButtonController.AccessibilityButtonCallback() {
            override fun onClicked(controller: AccessibilityButtonController) {
                ScreenLocker.lock(this@LockAccessibilityService)
            }
        }
        accessibilityButtonController.registerAccessibilityButtonCallback(callback)
    }

    companion object {
        /** Holds the running service so other app parts can ask for a lock. */
        @Volatile
        var instance: LockAccessibilityService? = null
            private set
    }
}

/**
 * Helper that performs the lock, plus the optional vibration and sound.
 * The system lock screen stays in charge; the user unlocks with the normal
 * Fingerprint, Face, PIN or Pattern.
 */
object ScreenLocker {

    /** GLOBAL_ACTION_LOCK_SCREEN exists from Android 9 (API 28). */
    private const val MIN_LOCK_API = Build.VERSION_CODES.P

    /**
     * Locks the screen now.
     * @param forceVibrate true for the "Lock with Vibration" shortcut.
     * @return true when Android accepted the lock request.
     */
    fun lock(context: Context, forceVibrate: Boolean = false): Boolean {
        if (Build.VERSION.SDK_INT < MIN_LOCK_API) return false

        val service = LockAccessibilityService.instance ?: return false

        if (forceVibrate || Prefs.vibrateOnLock(context)) {
            vibrate(context)
        }
        if (Prefs.playLockSound(context)) {
            playLockSound(context)
        }

        return service.performGlobalAction(
            AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN
        )
    }

    /** Short 40 ms vibration. The VIBRATE permission needs no user dialog. */
    private fun vibrate(context: Context) {
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(40)
        }
    }

    /** Returns the phone vibrator, or null when there is none. */
    private fun getVibrator(context: Context): Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    /** Plays the normal system key sound. No extra permission and no media file. */
    private fun playLockSound(context: Context) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        audio.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD)
    }
}
