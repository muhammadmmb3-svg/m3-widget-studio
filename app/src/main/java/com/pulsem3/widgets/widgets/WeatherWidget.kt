package com.pulsem3.widgets.widgets

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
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
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.pulsem3.widgets.data.WeatherService
import com.pulsem3.widgets.data.WidgetRepository
import kotlinx.coroutines.flow.first

class WeatherWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = WidgetRepository(context)
        val settings = repo.settingsFlow.first()
        val tempLabel = settings.weatherTempC?.let { "${it}°" } ?: "--°"

        provideContent {
            PulseGlanceTheme.Apply(settings.palette) {
                val bg = GlanceTheme.colors.primaryContainer.getColor(context)
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(settings.cornerRadiusDp.dp)
                        .background(PulseGlanceTheme.translucent(bg, settings.opacityPercent))
                        .clickable(actionRunCallback<RefreshWeatherAction>())
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = settings.weatherCity,
                            style = TextStyle(
                                color = GlanceTheme.colors.onPrimaryContainer,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = GlanceModifier.defaultWeight()
                        )
                        Text(
                            text = settings.weatherIcon,
                            style = TextStyle(fontSize = 24.sp)
                        )
                    }
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = tempLabel,
                            style = TextStyle(
                                color = GlanceTheme.colors.onPrimaryContainer,
                                fontSize = 44.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = GlanceModifier.width(10.dp))
                        Column {
                            Text(
                                text = settings.weatherCondition,
                                style = TextStyle(
                                    color = GlanceTheme.colors.primary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = if (settings.weatherTempC != null)
                                    "H:${settings.weatherHighC}° L:${settings.weatherLowC}° • ${settings.weatherHumidity}%"
                                else "Tap to fetch live weather",
                                style = TextStyle(
                                    color = GlanceTheme.colors.onPrimaryContainer,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

class RefreshWeatherAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val repo = WidgetRepository(context)
        val settings = repo.settingsFlow.first()
        val snap = WeatherService.fetch(settings.weatherLat, settings.weatherLon)
        if (snap != null) repo.saveWeather(snap)
        WeatherWidget().updateAll(context)
    }
}

class WeatherWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeatherWidget()
}
