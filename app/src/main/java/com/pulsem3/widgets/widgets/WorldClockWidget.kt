package com.pulsem3.widgets.widgets

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.pulsem3.widgets.MainActivity
import com.pulsem3.widgets.data.WidgetRepository
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class WorldClockWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()
        val now = Date()
        val pattern = if (settings.use24HourClock) "HH:mm" else "h:mm a"
        val localFmt = SimpleDateFormat(pattern, Locale.getDefault())
        val utcFmt = SimpleDateFormat(pattern, Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val localCity = TimeZone.getDefault().id.substringAfterLast("/").replace("_", " ")
        val localTime = localFmt.format(now)
        val utcTime = utcFmt.format(now)

        provideContent {
            val size = LocalSize.current
            val stacked = size.width < 180.dp

            PulseGlanceTheme.Apply(settings.palette) {
                val bg = GlanceTheme.colors.surfaceVariant.getColor(context)
                if (stacked) {
                    Column(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .cornerRadius(settings.cornerRadiusDp.dp)
                            .background(PulseGlanceTheme.translucent(bg, settings.opacityPercent))
                            .clickable(actionStartActivity<MainActivity>())
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ZoneBlock(localCity, localTime, true, GlanceModifier)
                        Spacer(GlanceModifier.height(8.dp))
                        ZoneBlock("UTC", utcTime, false, GlanceModifier)
                    }
                } else {
                    Row(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .cornerRadius(settings.cornerRadiusDp.dp)
                            .background(PulseGlanceTheme.translucent(bg, settings.opacityPercent))
                            .clickable(actionStartActivity<MainActivity>())
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ZoneBlock(localCity, localTime, true, GlanceModifier.defaultWeight().fillMaxHeight())
                        Spacer(GlanceModifier.width(8.dp))
                        ZoneBlock("UTC", utcTime, false, GlanceModifier.defaultWeight().fillMaxHeight())
                    }
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun ZoneBlock(city: String, time: String, isPrimary: Boolean, modifier: GlanceModifier) {
    Column(
        modifier = modifier
            .cornerRadius(16.dp)
            .background(if (isPrimary) GlanceTheme.colors.primaryContainer else GlanceTheme.colors.surface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = city.uppercase(),
            maxLines = 1,
            style = TextStyle(
                color = if (isPrimary) GlanceTheme.colors.primary else GlanceTheme.colors.onSurfaceVariant,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(GlanceModifier.height(4.dp))
        Text(
            text = time,
            maxLines = 1,
            style = TextStyle(
                color = if (isPrimary) GlanceTheme.colors.onPrimaryContainer else GlanceTheme.colors.onSurface,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

class WorldClockWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WorldClockWidget()
}
