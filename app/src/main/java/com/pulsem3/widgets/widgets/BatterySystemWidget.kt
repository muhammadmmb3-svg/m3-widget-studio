package com.pulsem3.widgets.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.pulsem3.widgets.data.SystemMetrics
import com.pulsem3.widgets.data.WidgetRepository
import kotlinx.coroutines.flow.first

class BatterySystemWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()
        val snap = SystemMetrics.readSnapshot(context)

        provideContent {
            PulseGlanceTheme.Apply(settings.palette) {
                val bg = GlanceTheme.colors.surface.getColor(context)
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(settings.cornerRadiusDp.dp)
                        .background(PulseGlanceTheme.translucent(bg, settings.opacityPercent))
                        .clickable(actionRunCallback<RefreshSystemMetricsAction>())
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (snap.isCharging) "Battery ⚡" else "System",
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = GlanceModifier.defaultWeight()
                        )
                        Text(
                            text = "Tap to refresh",
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        )
                    }
                    Spacer(modifier = GlanceModifier.height(14.dp))
                    MetricBar("Battery", "${snap.batteryPercent}%", snap.batteryPercent / 100f)
                    Spacer(modifier = GlanceModifier.height(12.dp))
                    MetricBar("RAM", "${snap.ramPercent}%", snap.ramPercent / 100f)
                    Spacer(modifier = GlanceModifier.height(12.dp))
                    MetricBar("Storage", "${snap.storageFreeGb} GB free", snap.storagePercent / 100f)
                }
            }
        }
    }
}

@Composable
private fun MetricBar(label: String, valueText: String, progress: Float) {
    Column(modifier = GlanceModifier.fillMaxWidth()) {
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Text(
                text = label,
                style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 13.sp),
                modifier = GlanceModifier.defaultWeight()
            )
            Text(
                text = valueText,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Spacer(modifier = GlanceModifier.height(5.dp))
        LinearProgressIndicator(
            progress = progress.coerceIn(0f, 1f),
            modifier = GlanceModifier.fillMaxWidth().height(10.dp).cornerRadius(5.dp),
            color = GlanceTheme.colors.primary,
            backgroundColor = GlanceTheme.colors.surfaceVariant
        )
    }
}

class RefreshSystemMetricsAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        BatterySystemWidget().updateAll(context)
    }
}

class BatterySystemWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BatterySystemWidget()
}
