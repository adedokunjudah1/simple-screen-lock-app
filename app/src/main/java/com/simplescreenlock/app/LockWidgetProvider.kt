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
 * One tap locks the screen. If the Accessibility service is not connected yet,
 * the app opens and locks, or shows the setup screen when the service is off.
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
        if (intent.action == ACTION_WIDGET_LOCK) {
            if (!ScreenLocker.lock(context)) {
                // Service not ready yet, or Accessibility is off.
                // MainActivity locks when it can, or shows the setup screen.
                val fallback = Intent(context, MainActivity::class.java)
                    .setAction(MainActivity.ACTION_LOCK)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallback)
            }
            return
        }
        super.onReceive(context, intent)
    }

    companion object {
        /** Action sent when the widget is tapped. */
        const val ACTION_WIDGET_LOCK = "com.simplescreenlock.app.action.WIDGET_LOCK"

        /** Builds the widget view with one tap handler on the whole square. */
        fun buildViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_lock)
            val intent = Intent(context, LockWidgetProvider::class.java)
                .setAction(ACTION_WIDGET_LOCK)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widgetRoot, pendingIntent)
            return views
        }
    }
}
