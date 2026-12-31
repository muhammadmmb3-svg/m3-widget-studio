package com.pulsem3.widgets.widgets

import android.app.ActivityManager
import android.content.Context
import android.os.Environment
import android.os.StatFs
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.pulsem3.widgets.MainActivity
import com.pulsem3.widgets.data.WidgetRepository
import kotlinx.coroutines.flow.first

class StorageRamWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()

        val stat = StatFs(Environment.getDataDirectory().path)
        val totalStorageGb = (stat.totalBytes / (1024.0 * 1024.0 * 1024.0))
        val freeStorageGb = (stat.availableBytes / (1024.0 * 1024.0 * 1024.0))
        val usedStoragePct = (((totalStorageGb - freeStorageGb) / totalStorageGb) * 100).toInt().coerceIn(0, 100)

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
        val freeRamGb = memInfo.availMem / (1024.0 * 1024.0 * 1024.0)
        val usedRamPct = (((totalRamGb - freeRamGb) / totalRamGb) * 100).toInt().coerceIn(0, 100)

        provideContent {
            PulseGlanceTheme.Apply(settings.palette) {
                val bg = GlanceTheme.colors.surfaceVariant.getColor(context)
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(settings.cornerRadiusDp.dp)
                        .background(PulseGlanceTheme.translucent(bg, settings.opacityPercent))
                        .clickable(actionStartActivity<MainActivity>())
                        .padding(14.dp),
                    verticalArrangement = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DEVICE HEALTH",
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(GlanceModifier.height(8.dp))
                    MetricRow("Storage", "${usedStoragePct}% • ${"%.1f".format(freeStorageGb)} GB free", usedStoragePct)
                    Spacer(GlanceModifier.height(10.dp))
                    MetricRow("RAM", "${usedRamPct}% • ${"%.1f".format(freeRamGb)} GB free", usedRamPct)
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun MetricRow(label: String, detail: String, pct: Int) {
    Column(modifier = GlanceModifier.fillMaxWidth()) {
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(GlanceModifier.defaultWeight())
            Text(
                text = detail,
                maxLines = 1,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 11.sp
                )
            )
        }
        Spacer(GlanceModifier.height(4.dp))
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(8.dp)
                .cornerRadius(4.dp)
                .background(GlanceTheme.colors.surface)
        ) {
            Box(
                modifier = GlanceModifier
                    .defaultWeight()
                    .fillMaxHeight()
                    .cornerRadius(4.dp)
                    .background(GlanceTheme.colors.primary)
            ) {}
            val emptyWeightDp = (((100 - pct).coerceIn(0, 95)) * 1.4f).dp
            if (emptyWeightDp > 2.dp) {
                Box(modifier = GlanceModifier.width(emptyWeightDp).fillMaxHeight()) {}
            }
        }
    }
}

class StorageRamWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StorageRamWidget()
}
