package com.pulsem3.widgets.widgets

import android.content.Context
import androidx.compose.ui.graphics.toArgb
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import com.pulsem3.widgets.data.SystemMetrics
import com.pulsem3.widgets.data.WidgetRepository
import kotlinx.coroutines.flow.first

class BatteryRingWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()
        val snap = SystemMetrics.readSnapshot(context)

        provideContent {
            val size = LocalSize.current
            PulseGlanceTheme.Apply(settings.palette) {
                val ring = GlanceTheme.colors.primary.getColor(context)
                val track = GlanceTheme.colors.primaryContainer.getColor(context)
                val core = GlanceTheme.colors.surface.getColor(context)
                    .copy(alpha = settings.opacityPercent.coerceIn(45, 100) / 100f)
                val txt = GlanceTheme.colors.onSurface.getColor(context)

                val sideDp = minOf(size.width.value, size.height.value).coerceAtLeast(80f)
                val bmpSize = (sideDp * 3f).toInt().coerceIn(320, 768)

                val bmp = ExpressiveCanvas.drawBatteryRing(
                    percent = snap.batteryPercent,
                    isCharging = snap.isCharging,
                    ringColor = ring.toArgb(),
                    trackColor = track.toArgb(),
                    coreColor = core.toArgb(),
                    textColor = txt.toArgb(),
                    sizePx = bmpSize,
                    subtitle = if (snap.isCharging) "Charging ⚡" else "Live status",
                    pillLeft = "RAM ${snap.ramPercent}%",
                    pillRight = "${snap.storageFreeGb}GB free"
                )

                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .clickable(actionRunCallback<RefreshBatteryRingAction>()),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(bmp),
                        contentDescription = "Battery Ring",
                        contentScale = ContentScale.FillBounds,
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
