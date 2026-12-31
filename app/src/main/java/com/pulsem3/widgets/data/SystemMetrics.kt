package com.pulsem3.widgets.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class SystemSnapshot(
    val batteryPercent: Int,
    val isCharging: Boolean,
    val ramPercent: Int,
    val storagePercent: Int,
    val storageFreeGb: Int
)

object SystemMetrics {

    fun readSnapshot(context: Context): SystemSnapshot {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale) else 0
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val ramPct = if (memInfo.totalMem > 0) {
            (((memInfo.totalMem - memInfo.availMem).toDouble() / memInfo.totalMem) * 100).toInt().coerceIn(0, 100)
        } else 0

        val stat = StatFs(Environment.getDataDirectory().path)
        val totalBytes = stat.totalBytes
        val availBytes = stat.availableBytes
        val storagePct = if (totalBytes > 0) {
            (((totalBytes - availBytes).toDouble() / totalBytes) * 100).toInt().coerceIn(0, 100)
        } else 0
        val freeGb = (availBytes / (1024L * 1024L * 1024L)).toInt()

        return SystemSnapshot(
            batteryPercent = batteryPct,
            isCharging = isCharging,
            ramPercent = ramPct,
            storagePercent = storagePct,
            storageFreeGb = freeGb
        )
    }

    fun formatTime(use24Hour: Boolean): String {
        val pattern = if (use24Hour) "HH:mm" else "h:mm"
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }

    fun formatAmPm(use24Hour: Boolean): String {
        if (use24Hour) return "24H"
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("a", Locale.getDefault()))
    }

    fun formatDate(): String {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
    }
}
