package com.pulsem3.widgets.studio300

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

data class LiveReading(
    val title: String,
    val primary: String,
    val secondary: String,
    val progress: Float
)

object M3LiveData300 {
    private const val PREFS = "m3_studio_300_prefs"

    fun getCounter(context: Context, key: String, default: Int = 0): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("cnt_$key", default)

    fun bumpCounter(context: Context, key: String, delta: Int, maxVal: Int = 99999): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val next = (prefs.getInt("cnt_$key", 0) + delta).coerceIn(0, maxVal)
        prefs.edit().putInt("cnt_$key", next).apply()
        return next
    }

    fun saveSelectedId(context: Context, appWidgetId: Int, specId: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString("widget_$appWidgetId", specId).apply()
    }

    fun getSelectedId(context: Context, appWidgetId: Int, fallbackId: String): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("widget_$appWidgetId", fallbackId) ?: fallbackId

    fun read(context: Context, family: String): LiveReading {
        val now = Date()
        val cal = Calendar.getInstance()
        val timeFmt = SimpleDateFormat("h:mm", Locale.getDefault())
        val ampmFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
        val dayFmt = SimpleDateFormat("d MMM", Locale.getDefault())
        val weekFmt = SimpleDateFormat("EEE", Locale.getDefault())

        return when (family) {
            "clock-stacked", "world-clock" -> LiveReading(
                if (family == "world-clock") "WORLD CLOCK" else "CLOCK",
                timeFmt.format(now),
                "${weekFmt.format(now)} ${dayFmt.format(now)} · Live",
                ((cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)) / 1440f).coerceIn(0.05f, 1f)
            )
            "analog-clock" -> LiveReading(
                "ANALOG",
                ampmFmt.format(now),
                weekFmt.format(now) + " · " + dayFmt.format(now),
                (cal.get(Calendar.MINUTE) / 60f).coerceIn(0.05f, 1f)
            )
            "calendar", "agenda" -> LiveReading(
                if (family == "agenda") "AGENDA" else "CALENDAR",
                dayFmt.format(now),
                "${weekFmt.format(now)} · Tap to open",
                (cal.get(Calendar.DAY_OF_MONTH) / 31f).coerceIn(0.05f, 1f)
            )
            "battery" -> {
                val bi = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                val level = bi?.getIntExtra(BatteryManager.EXTRA_LEVEL, 80) ?: 80
                val scale = bi?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
                val pct = (level * 100) / scale.coerceAtLeast(1)
                val status = bi?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
                val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
                LiveReading("BATTERY", "$pct%", if (charging) "Charging · Live" else "Discharging · Live", pct / 100f)
            }
            "storage" -> {
                val st = StatFs(Environment.getDataDirectory().path)
                val total = st.totalBytes.toDouble().coerceAtLeast(1.0)
                val avail = st.availableBytes.toDouble()
                val usedPct = (((total - avail) / total) * 100).toInt().coerceIn(1, 99)
                val freeGb = String.format(Locale.US, "%.1f GB free", avail / (1024.0 * 1024.0 * 1024.0))
                LiveReading("STORAGE", "$usedPct%", freeGb, usedPct / 100f)
            }
            "ram" -> {
                val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                val mi = ActivityManager.MemoryInfo()
                am.getMemoryInfo(mi)
                val total = mi.totalMem.toDouble().coerceAtLeast(1.0)
                val usedPct = (((total - mi.availMem) / total) * 100).toInt().coerceIn(1, 99)
                val freeGb = String.format(Locale.US, "%.1f GB free", mi.availMem / (1024.0 * 1024.0 * 1024.0))
                LiveReading("RAM", "$usedPct%", freeGb, usedPct / 100f)
            }
            "moon-phase" -> {
                val days = (System.currentTimeMillis() / 86400000.0 - 10957.0) % 29.53058867
                val age = if (days < 0) days + 29.53058867 else days
                val name = when {
                    age < 1.8 -> "New Moon"
                    age < 7.4 -> "Waxing"
                    age < 11.0 -> "First Qtr"
                    age < 14.8 -> "Gibbous"
                    age < 18.4 -> "Full Moon"
                    age < 22.1 -> "Waning"
                    age < 25.8 -> "Last Qtr"
                    else -> "Crescent"
                }
                val pct = ((1.0 - abs(age - 14.765) / 14.765) * 100).toInt().coerceIn(0, 100)
                LiveReading("MOON PHASE", name, "$pct% illuminated", pct / 100f)
            }
            "chai" -> {
                val c = getCounter(context, "chai", 2)
                LiveReading("CHAI TRACKER", "$c cups", "Tap to +1 today", (c / 6f).coerceIn(0.1f, 1f))
            }
            "water" -> {
                val c = getCounter(context, "water", 4)
                LiveReading("WATER", "$c / 8", "Tap to +1 glass", (c / 8f).coerceIn(0.1f, 1f))
            }
            "steps" -> {
                val c = getCounter(context, "steps", 6420)
                LiveReading("STEPS", "$c", "Goal 10,000", (c / 10000f).coerceIn(0.1f, 1f))
            }
            "habit" -> {
                val c = getCounter(context, "habit", 5)
                LiveReading("HABIT", "$c days", "Active streak", (c / 30f).coerceIn(0.1f, 1f))
            }
            "prayer" -> {
                val hr = cal.get(Calendar.HOUR_OF_DAY)
                val next = when {
                    hr < 5 -> "Fajr"
                    hr < 13 -> "Dhuhr"
                    hr < 16 -> "Asr"
                    hr < 18 -> "Maghrib"
                    hr < 20 -> "Isha"
                    else -> "Fajr"
                }
                LiveReading("PRAYER", next, "Next · Live", ((hr % 6) / 6f).coerceIn(0.15f, 1f))
            }
            "countdown" -> {
                val daysLeft = (365 - cal.get(Calendar.DAY_OF_YEAR)).coerceAtLeast(0)
                LiveReading("COUNTDOWN", "$daysLeft d", "Days left in year", (1f - daysLeft / 365f).coerceIn(0.05f, 1f))
            }
            "quote" -> {
                val quotes = listOf(
                    "Build clean." to "Ship fast.",
                    "Flat beats blur." to "Zero lag.",
                    "Small steps." to "Daily wins.",
                    "Stay focused." to "Keep going."
                )
                val q = quotes[cal.get(Calendar.DAY_OF_YEAR) % quotes.size]
                LiveReading("QUOTE", q.first, q.second, 0.72f)
            }
            else -> LiveReading(
                family.replace("-", " ").uppercase(Locale.getDefault()),
                timeFmt.format(now),
                "${weekFmt.format(now)} · Live M3",
                ((cal.get(Calendar.MINUTE) + 1) / 60f).coerceIn(0.12f, 1f)
            )
        }
    }
}
