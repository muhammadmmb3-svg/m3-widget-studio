package com.pulsem3.widgets.v3

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.pulsem3.widgets.R
import java.util.Calendar

/**
 * Real home-screen AppWidgetProvider for all 28 Adaptive Digital Clocks.
 * Tap any pinned clock widget to cycle smoothly to the next style.
 */
class M3AdaptiveClockWidgetProvider : AppWidgetProvider() {

    companion object {
        private const val PREFS = "m3_adaptive_clocks"
        private const val KEY_PENDING = "pending_clock_id"
        const val ACTION_TICK = "com.pulsem3.widgets.ACTION_ADAPTIVE_CLOCK_TICK"
        const val ACTION_CYCLE = "com.pulsem3.widgets.ACTION_ADAPTIVE_CLOCK_CYCLE"

        fun setPendingClockId(context: Context, clockId: String) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_PENDING, clockId).apply()
        }

        fun setWidgetClockId(context: Context, appWidgetId: Int, clockId: String) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString("clock_$appWidgetId", clockId).apply()
        }

        fun getWidgetClockId(context: Context, appWidgetId: Int): String {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val saved = prefs.getString("clock_$appWidgetId", null)
            if (saved != null) return saved
            val pending = prefs.getString(KEY_PENDING, null)
            if (pending != null) {
                prefs.edit().putString("clock_$appWidgetId", pending).apply()
                return pending
            }
            return M3AdaptiveClocks.ALL.first().id
        }

        fun updateWidget(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
            val clockId = getWidgetClockId(context, appWidgetId)
            val opts = manager.getAppWidgetOptions(appWidgetId)
            val minW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 220).coerceAtLeast(140)
            val minH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110).coerceAtLeast(80)
            val density = context.resources.displayMetrics.density
            val wPx = (minW * density).toInt().coerceIn(320, 1080)
            val hPx = (minH * density).toInt().coerceIn(160, 720)

            val bmp = M3AdaptiveClockRenderer.render(context, clockId, wPx, hPx, useMaterialYou = true)
            val views = RemoteViews(context.packageName, R.layout.m3_adaptive_clock_widget)
            views.setImageViewBitmap(R.id.m3_clock_img, bmp)

            val cycleIntent = Intent(context, M3AdaptiveClockWidgetProvider::class.java).apply {
                action = ACTION_CYCLE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
            val pi = PendingIntent.getBroadcast(context, appWidgetId, cycleIntent, flags)
            views.setOnClickPendingIntent(R.id.m3_clock_img, pi)

            manager.updateAppWidget(appWidgetId, views)
        }

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val cn = ComponentName(context, M3AdaptiveClockWidgetProvider::class.java)
            manager.getAppWidgetIds(cn).forEach { id -> updateWidget(context, manager, id) }
        }

        fun scheduleNextMinuteTick(context: Context) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, M3AdaptiveClockWidgetProvider::class.java).apply { action = ACTION_TICK }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
            val pi = PendingIntent.getBroadcast(context, 7701, intent, flags)

            val cal = Calendar.getInstance().apply {
                set(Calendar.SECOND, 1)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.MINUTE, 1)
            }
            try {
                am.set(AlarmManager.RTC, cal.timeInMillis, pi)
            } catch (_: Throwable) {
            }
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { updateWidget(context, appWidgetManager, it) }
        scheduleNextMinuteTick(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        updateWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_CYCLE -> {
                val wid = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (wid != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    val cur = getWidgetClockId(context, wid)
                    val curIdx = M3AdaptiveClocks.ALL.indexOfFirst { it.id == cur }.coerceAtLeast(0)
                    val next = M3AdaptiveClocks.ALL[(curIdx + 1) % M3AdaptiveClocks.ALL.size]
                    setWidgetClockId(context, wid, next.id)
                    updateWidget(context, AppWidgetManager.getInstance(context), wid)
                }
            }
            ACTION_TICK,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_USER_PRESENT -> {
                updateAll(context)
                scheduleNextMinuteTick(context)
            }
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val editor = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        appWidgetIds.forEach { editor.remove("clock_$it") }
        editor.apply()
    }
}
