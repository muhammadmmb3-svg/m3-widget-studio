package com.pulsem3.widgets.widgets

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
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
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.pulsem3.widgets.data.SystemMetrics
import com.pulsem3.widgets.data.WidgetRepository
import kotlinx.coroutines.flow.first
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class TallClockWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()
        val now = LocalTime.now()
        val hh = now.format(DateTimeFormatter.ofPattern(if (settings.use24HourClock) "HH" else "hh", Locale.getDefault()))
        val mm = now.format(DateTimeFormatter.ofPattern("mm", Locale.getDefault()))
        val badge = SystemMetrics.formatAmPm(settings.use24HourClock)

        provideContent {
            val size = LocalSize.current
            val side = minOf(size.width.value, size.height.value).coerceIn(100f, 340f)
            val hrSp = (side * 0.42f).sp
            val minSp = (side * 0.25f).sp
            val badgeSp = (side * 0.085f).coerceIn(10f, 16f).sp

            PulseGlanceTheme.Apply(settings.palette) {
                val baseBg = GlanceTheme.colors.surface.getColor(context)
                val bg = PulseGlanceTheme.translucent(baseBg, settings.opacityPercent)

                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(bg)
                        .cornerRadius(settings.cornerRadiusDp.dp)
                        .clickable(actionRunCallback<ToggleTallClock24hAction>())
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = hh,
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = hrSp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(GlanceModifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = mm,
                                style = TextStyle(
                                    color = GlanceTheme.colors.primary,
                                    fontSize = minSp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(GlanceModifier.height(4.dp))
                            Box(
                                modifier = GlanceModifier
                                    .background(GlanceTheme.colors.primaryContainer)
                                    .cornerRadius(99.dp)
                                    .padding(horizontal = 9.dp, vertical = 3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = badge,
                                    style = TextStyle(
                                        color = GlanceTheme.colors.onPrimaryContainer,
                                        fontSize = badgeSp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

class ToggleTallClock24hAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        WidgetRepository(context).toggleUse24Hour()
        TallClockWidget().updateAll(context)
        ClockDateWidget().updateAll(context)
    }
}

class TallClockWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TallClockWidget()
}
