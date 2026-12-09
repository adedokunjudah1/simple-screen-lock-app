package com.simplescreenlock.app

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.service.quicksettings.TileService
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.simplescreenlock.app.databinding.ActivitySettingsBinding

/**
 * Settings screen. Open it with the long-press shortcut "Open Settings".
 * It has five toggles, the double-tap to wake guide, and two info buttons.
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Back arrow in the small toolbar.
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupToggles()
        setupDoubleTapWake()
        setupInfoButtons()
    }

    /** Reads the saved values, then listens for changes. */
    private fun setupToggles() {
        binding.switchLockOnTap.isChecked = Prefs.lockOnLaunch(this)
        binding.switchNotification.isChecked = Prefs.showNotification(this)
        binding.switchTile.isChecked = Prefs.showTile(this)
        binding.switchVibrate.isChecked = Prefs.vibrateOnLock(this)
        binding.switchSound.isChecked = Prefs.playLockSound(this)

        binding.switchLockOnTap.setOnCheckedChangeListener { _, checked ->
            Prefs.setLockOnLaunch(this, checked)
        }

        binding.switchNotification.setOnCheckedChangeListener { _, checked ->
            Prefs.setShowNotification(this, checked)
            // Android 13+ needs a runtime permission for notifications.
            if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATIONS
                )
            }
            LockNotificationHelper.update(this)
        }

        binding.switchTile.setOnCheckedChangeListener { _, checked ->
            Prefs.setShowTile(this, checked)
            // Ask the system to reload the tile so its state changes now.
            TileService.requestListeningState(
                this, ComponentName(this, LockTileService::class.java)
            )
        }

        binding.switchVibrate.setOnCheckedChangeListener { _, checked ->
            Prefs.setVibrateOnLock(this, checked)
        }

        binding.switchSound.setOnCheckedChangeListener { _, checked ->
            Prefs.setPlayLockSound(this, checked)
        }
    }

    /** Double-tap to wake is a system feature. We only open the Display settings. */
    private fun setupDoubleTapWake() {
        binding.buttonDoubleTap.setOnClickListener {
            try {
                startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
            } catch (e: ActivityNotFoundException) {
                try {
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                } catch (e2: ActivityNotFoundException) {
                    Toast.makeText(this, R.string.msg_settings_not_found, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setupInfoButtons() {
        binding.buttonUninstall.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.uninstall_title)
                .setMessage(R.string.uninstall_body)
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }

        binding.buttonAbout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.about_title)
                .setMessage(getString(R.string.about_body, BuildConfig.VERSION_NAME))
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == REQUEST_NOTIFICATIONS) {
            val granted = grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                Toast.makeText(this, R.string.msg_notifications_blocked, Toast.LENGTH_LONG).show()
            }
            LockNotificationHelper.update(this)
        }
    }

    private companion object {
        const val REQUEST_NOTIFICATIONS = 42
    }
}
