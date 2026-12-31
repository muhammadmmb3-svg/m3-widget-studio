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
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import com.pulsem3.widgets.data.SystemMetrics
import com.pulsem3.widgets.data.WeatherService
import com.pulsem3.widgets.data.WidgetRepository
import kotlinx.coroutines.flow.first

/**
 * Smart LIVE adaptive widget (NO fake static PNGs!).
 * Automatically adapts to the category of whichever skin the user picked in M3 FOR GALAXY:
 *  - Clocks -> live Scallop Analog + Digital Clock
 *  - Battery/Storage -> live Battery Ring card
 *  - Calendar/Agenda/Date -> live Dot-Matrix Date card
 *  - Weather -> live Open-Meteo Weather Expressive card
 */
class GallerySkinWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()
        val snap = SystemMetrics.readSnapshot(context)
        val slug = settings.selectedWidgetSkin.lowercase()

        provideContent {
            val size = LocalSize.current
            PulseGlanceTheme.Apply(settings.palette) {
                val cardBg = GlanceTheme.colors.surface.getColor(context)
                    .copy(alpha = settings.opacityPercent.coerceIn(45, 100) / 100f)
                val primary = GlanceTheme.colors.primary.getColor(context)
                val container = GlanceTheme.colors.primaryContainer.getColor(context)
                val secondary = GlanceTheme.colors.secondary.getColor(context)
                val onSurface = GlanceTheme.colors.onSurface.getColor(context)

                val sideDp = minOf(size.width.value, size.height.value).coerceAtLeast(80f)
                val bmpSize = (sideDp * 3f).toInt().coerceIn(320, 768)

                val bmp = when {
                    slug.contains("battery") || slug.contains("storage") -> {
                        ExpressiveCanvas.drawBatteryRing(
                            percent = snap.batteryPercent,
                            isCharging = snap.isCharging,
                            ringColor = primary.toArgb(),
                            trackColor = container.toArgb(),
                            coreColor = cardBg.toArgb(),
                            textColor = onSurface.toArgb(),
                            sizePx = bmpSize,
                            subtitle = if (snap.isCharging) "Charging ⚡" else "Live status",
                            pillLeft = "RAM ${snap.ramPercent}%",
                            pillRight = "${snap.storageFreeGb}GB free"
                        )
                    }
                    slug.contains("weather") -> {
                        ExpressiveCanvas.drawExpressiveWeatherCard(
                            city = settings.weatherCity,
                            tempText = settings.weatherTempC?.let { "${it}°" } ?: "--°",
                            condition = settings.weatherCondition,
                            hiLo = "H:${settings.weatherHighC}° L:${settings.weatherLowC}°",
                            humidity = "Hum ${settings.weatherHumidity}%",
                            bgColor = cardBg.toArgb(),
                            accentColor = primary.toArgb(),
                            textColor = onSurface.toArgb(),
                            sizePx = bmpSize
                        )
                    }
                    slug.contains("calendar") || slug.contains("date") || slug.contains("agenda") -> {
                        ExpressiveCanvas.drawDotMatrixDate(
                            bgColor = cardBg.toArgb(),
                            dotColor = onSurface.toArgb(),
                            labelColor = primary.toArgb(),
                            sizePx = bmpSize
                        )
                    }
                    else -> {
                        ExpressiveCanvas.drawScallopClock(
                            bgColor = cardBg.toArgb(),
                            hourHandColor = onSurface.toArgb(),
                            minuteHandColor = primary.toArgb(),
                            accentDotColor = secondary.toArgb(),
                            textColor = onSurface.toArgb(),
                            sizePx = bmpSize,
                            dialColor = container.copy(alpha = 0.65f).toArgb(),
                            showDigitalHeader = true,
                            use24Hour = settings.use24HourClock
                        )
                    }
                }

                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .clickable(actionRunCallback<RefreshGallerySkinAction>())
                ) {
                    Image(
                        provider = ImageProvider(bmp),
                        contentDescription = "M3 Live Smart Widget",
                        contentScale = ContentScale.FillBounds,
                        modifier = GlanceModifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

class RefreshGallerySkinAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val repo = WidgetRepository(context)
        val settings = repo.settingsFlow.first()
        val w = WeatherService.fetch(settings.weatherLat, settings.weatherLon)
        if (w != null) repo.saveWeather(w)
        GallerySkinWidget().updateAll(context)
    }
}

class GallerySkinWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = GallerySkinWidget()
}
