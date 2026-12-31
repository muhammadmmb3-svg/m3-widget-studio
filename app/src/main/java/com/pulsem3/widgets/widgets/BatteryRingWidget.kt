package com.pulsem3.widgets.widgets

import android.content.Context
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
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
                val track = GlanceTheme.colors.primaryContainer.getColor(context).copy(alpha = 0.45f)
                val core = GlanceTheme.colors.surface.getColor(context)
                    .copy(alpha = settings.opacityPercent.coerceIn(45, 100) / 100f)
                val txt = GlanceTheme.colors.onSurface.getColor(context)
                val sideDp = minOf(size.width.value, size.height.value).coerceAtLeast(80f)
                val bmpSize = (sideDp * 3f).toInt().coerceIn(280, 768)

                val bmp = ExpressiveCanvas.drawBatteryRing(
                    percent = snap.batteryPercent,
                    isCharging = snap.isCharging,
                    ringColor = ring.toArgb(),
                    trackColor = track.toArgb(),
                    coreColor = core.toArgb(),
                    textColor = txt.toArgb(),
                    sizePx = bmpSize
                )

                val isWide = size.width.value > size.height.value * 1.38f
                if (isWide) {
                    val cardBg = PulseGlanceTheme.translucent(
                        GlanceTheme.colors.surface.getColor(context),
                        settings.opacityPercent
                    )
                    Row(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .background(cardBg)
                            .cornerRadius(settings.cornerRadiusDp.dp)
                            .clickable(actionRunCallback<RefreshBatteryRingAction>())
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            provider = ImageProvider(bmp),
                            contentDescription = "Battery Ring",
                            contentScale = ContentScale.FillBounds,
                            modifier = GlanceModifier.size((sideDp * 0.82f).dp)
                        )
                        Spacer(GlanceModifier.width(14.dp))
                        Column {
                            Text(
                                text = "Battery",
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurfaceVariant,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                            Text(
                                text = "${snap.batteryPercent}%",
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurface,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = if (snap.isCharging) "Charging ⚡" else "RAM ${snap.ramPercent}% • ${snap.storageFreeGb}GB free",
                                style = TextStyle(
                                    color = GlanceTheme.colors.primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                } else {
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
}

class RefreshBatteryRingAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        BatteryRingWidget().updateAll(context)
    }
}

class BatteryRingWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BatteryRingWidget()
}
