package com.simplescreenlock.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

/**
 * The 1x1 home screen widget.
 *
 * One tap locks the screen. The tap opens the invisible [LockActivity], which
 * locks at once and closes. This works even when the app process was not
 * running, and it does not show the app on the screen.
 */
class LockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            appWidgetManager.updateAppWidget(appWidgetId, buildViews(context))
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        // Old widget taps from an earlier version of the app.
        if (intent.action == ACTION_WIDGET_LOCK) {
            if (!ScreenLocker.lock(context)) {
                val fallback = Intent(context, MainActivity::class.java)
                    .setAction(MainActivity.ACTION_LOCK_TO_OPEN)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try {
                    context.startActivity(fallback)
                } catch (e: Exception) {
                    // The system blocked a background activity start.
                }
            }
            return
        }
        super.onReceive(context, intent)
    }

    companion object {
        /** Action sent by widgets created by an earlier version of the app. */
        const val ACTION_WIDGET_LOCK = "com.simplescreenlock.app.action.WIDGET_LOCK"

        /** Builds the widget view with one tap handler on the whole square. */
        fun buildViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_lock)

            val intent = Intent(context, LockActivity::class.java)
                .setAction(MainActivity.ACTION_LOCK)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            views.setOnClickPendingIntent(R.id.widgetRoot, pendingIntent)
            views.setContentDescription(
                R.id.widgetRoot,
                context.getString(R.string.widget_description)
            )
            return views
        }
    }
}
