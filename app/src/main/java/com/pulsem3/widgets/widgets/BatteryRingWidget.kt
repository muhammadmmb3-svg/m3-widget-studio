package com.pulsem3.widgets.widgets

import android.content.Context
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import com.pulsem3.widgets.data.SystemMetrics
import com.pulsem3.widgets.data.WidgetRepository
import kotlinx.coroutines.flow.first

class BatteryRingWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()
        val snap = SystemMetrics.readSnapshot(context)

        provideContent {
            PulseGlanceTheme.Apply(settings.palette) {
                val ring = GlanceTheme.colors.primary.getColor(context)
                val track = GlanceTheme.colors.primaryContainer.getColor(context).copy(alpha = 0.45f)
                val core = GlanceTheme.colors.surface.getColor(context).copy(alpha = settings.opacityPercent.coerceIn(45, 100) / 100f)
                val txt = GlanceTheme.colors.onSurface.getColor(context)

                val bmp = ExpressiveCanvas.drawBatteryRing(
                    percent = snap.batteryPercent,
                    isCharging = snap.isCharging,
                    ringColor = ring.toArgb(),
                    trackColor = track.toArgb(),
                    coreColor = core.toArgb(),
                    textColor = txt.toArgb()
                )

                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .clickable(actionRunCallback<RefreshBatteryRingAction>()),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(bmp),
                        contentDescription = "Battery Ring",
                        contentScale = ContentScale.Fit,
                        modifier = GlanceModifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

class RefreshBatteryRingAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        BatteryRingWidget().updateAll(context)
    }
}

class BatteryRingWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BatteryRingWidget()
}
