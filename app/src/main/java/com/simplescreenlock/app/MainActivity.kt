package com.simplescreenlock.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.simplescreenlock.app.databinding.ActivityMainBinding

/**
 * One-tap lock screen. Tapping the app icon locks the phone and closes the app.
 *
 * If Accessibility is not enabled yet, this activity shows the one-time
 * \"One Permission Needed\" setup screen, with the extra \"Allow restricted
 * settings\" step that Android 13 and newer add for apps installed from a file.
 */
class MainActivity : AppCompatActivity() {

    private var showingSetup = false
    private var wentToSettings = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        askForNotificationPermission()
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    /** Locks, or shows the setup screen when Accessibility is still off. */
    private fun handleIntent(intent: Intent?) {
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
        if (showingSetup) return
        showingSetup = true

        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonEnableAccessibility.setOnClickListener {
            wentToSettings = true
            openAccessibilitySettings()
        }

        // Opens the App info screen, where \"Allow restricted settings\" lives.
        binding.buttonAllowRestricted.setOnClickListener {
            openAppInfo()
        }
    }

    override fun onResume() {
        super.onResume()
        if (!showingSetup) return

        // Back from phone settings with Accessibility now on: close the setup screen.
        if (Prefs.isAccessibilityEnabled(this)) {
            showingSetup = false
            Toast.makeText(this, R.string.msg_accessibility_on, Toast.LENGTH_LONG).show()
            LockNotificationHelper.update(this)
            finish()
            return
        }

        // Came back but the switch is still off: Android probably blocked it.
        if (wentToSettings) {
            wentToSettings = false
            showRestrictedHelp()
        }
    }

    /** Explains the Android 13+ \"Restricted setting\" block and the fix. */
    private fun showRestrictedHelp() {
        if (isFinishing) return

        AlertDialog.Builder(this)
            .setTitle(R.string.restricted_title)
            .setMessage(R.string.restricted_body)
            .setPositiveButton(R.string.restricted_button) { _, _ -> openAppInfo() }
            .setNegativeButton(android.R.string.ok, null)
            .show()
    }

    /** Opens this app's App info page. Step 1 of the restricted-setting fix. */
    private fun openAppInfo() {
        try {
            startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts(\"package\", packageName, null)
                )
            )
        } catch (e: Exception) {
            openAccessibilitySettings()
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

    /**
     * Android 13 and newer need a runtime permission for notifications.
     * The app asks once, and only when the notification toggle is on.
     */
    private fun askForNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (!Prefs.showNotification(this)) return
        if (Prefs.notificationsAsked(this)) return

        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Prefs.setNotificationsAsked(this, true)
            requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                REQUEST_NOTIFICATIONS
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_NOTIFICATIONS) {
            // Show the notification now when the user allowed it.
            LockNotificationHelper.update(this)
        }
    }

    companion object {
        /** Action used by the notification and the \"Lock Screen\" shortcut. */
        const val ACTION_LOCK = \"com.simplescreenlock.app.action.LOCK\"

        /** Action used by the \"Lock with Vibration\" shortcut. */
        const val ACTION_LOCK_VIBRATE = \"com.simplescreenlock.app.action.LOCK_VIBRATE\"

        /** Action used by the widget when Accessibility is off (open the app). */
        const val ACTION_LOCK_TO_OPEN = \"com.simplescreenlock.app.action.LOCK_TO_OPEN\"

        private const val REQUEST_NOTIFICATIONS = 7
    }
}
