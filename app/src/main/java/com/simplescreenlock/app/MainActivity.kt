package com.simplescreenlock.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simplescreenlock.app.databinding.ActivityMainBinding

/**
 * One-tap lock screen. Tapping the app icon locks the phone and closes the app.
 *
 * If Accessibility is not enabled yet, this activity shows the one-time
 * "One Permission Needed" setup screen instead.
 */
class MainActivity : AppCompatActivity() {

    private var showingSetup = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val action = intent?.action
        val fromShortcut = action == ACTION_LOCK || action == ACTION_LOCK_VIBRATE
        val forceVibrate = action == ACTION_LOCK_VIBRATE

        // Keep the optional notification in sync with the current settings.
        LockNotificationHelper.update(this)

        // No Accessibility permission yet: show the setup screen.
        if (!Prefs.isAccessibilityEnabled(this)) {
            showSetupScreen()
            return
        }

        // A launcher tap locks unless the user turned that toggle off.
        if (fromShortcut || Prefs.lockOnLaunch(this)) {
            val locked = ScreenLocker.lock(this, forceVibrate)
            if (!locked) {
                Toast.makeText(this, R.string.msg_android_9_needed, Toast.LENGTH_LONG).show()
            }
            // Close the app right away. Nothing stays in memory.
            finish()
            return
        }

        Toast.makeText(this, R.string.msg_lock_on_tap_off, Toast.LENGTH_SHORT).show()
        finish()
    }

    /** Builds the one-time permission screen. */
    private fun showSetupScreen() {
        showingSetup = true

        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonEnableAccessibility.setOnClickListener {
            openAccessibilitySettings()
        }
    }

    override fun onResume() {
        super.onResume()

        // Back from phone settings with Accessibility now on: close the setup screen.
        if (showingSetup && Prefs.isAccessibilityEnabled(this)) {
            showingSetup = false
            Toast.makeText(this, R.string.msg_accessibility_on, Toast.LENGTH_LONG).show()
            LockNotificationHelper.update(this)
            finish()
        }
    }

    /** Opens the system Accessibility screen, with a fallback if it is missing. */
    private fun openAccessibilitySettings() {
        try {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        } catch (e: Exception) {
            try {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            } catch (e2: Exception) {
                Toast.makeText(this, R.string.msg_settings_not_found, Toast.LENGTH_LONG).show()
            }
        }
    }

    companion object {
        /** Action used by the notification and the "Lock Screen" shortcut. */
        const val ACTION_LOCK = "com.simplescreenlock.app.action.LOCK"

        /** Action used by the "Lock with Vibration" shortcut. */
        const val ACTION_LOCK_VIBRATE = "com.simplescreenlock.app.action.LOCK_VIBRATE"
    }
}
