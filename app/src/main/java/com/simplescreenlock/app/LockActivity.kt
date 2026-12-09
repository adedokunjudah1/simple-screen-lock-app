package com.simplescreenlock.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper

/**
 * Invisible activity used by the home screen widget.
 *
 * A widget cannot start an activity from a broadcast on Android 10 and newer,
 * so the widget opens this transparent activity instead. It locks at once and
 * closes. Nothing is drawn on the screen.
 *
 * If the Accessibility service is not connected yet (for example just after the
 * phone restarted), it tries a few more times for about one second. If it still
 * cannot lock, it opens the app so the user can fix the setting.
 */
class LockActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private var tries = 0

    private val retry = Runnable { attemptLock() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        attemptLock()
    }

    private fun attemptLock() {
        val forceVibrate = intent?.action == MainActivity.ACTION_LOCK_VIBRATE

        if (ScreenLocker.lock(this, forceVibrate)) {
            finishNow()
            return
        }

        // The service may still be connecting. Try again shortly.
        if (tries < MAX_TRIES) {
            tries++
            handler.postDelayed(retry, RETRY_DELAY_MS)
            return
        }

        // Accessibility is off or not ready. Open the app to explain and fix it.
        try {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .setAction(MainActivity.ACTION_LOCK_TO_OPEN)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (e: Exception) {
            // Nothing else we can do.
        }
        finishNow()
    }

    private fun finishNow() {
        handler.removeCallbacks(retry)
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }

    override fun onDestroy() {
        handler.removeCallbacks(retry)
        super.onDestroy()
    }

    private companion object {
        const val MAX_TRIES = 6
        const val RETRY_DELAY_MS = 150L
    }
}
