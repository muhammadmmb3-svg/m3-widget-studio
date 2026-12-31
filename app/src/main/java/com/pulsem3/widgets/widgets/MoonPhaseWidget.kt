package com.pulsem3.widgets.widgets

import android.content.Context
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
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.pulsem3.widgets.MainActivity
import com.pulsem3.widgets.data.WidgetRepository
import kotlinx.coroutines.flow.first
import kotlin.math.cos
import kotlin.math.PI

class MoonPhaseWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    private fun computeMoon(): Triple<String, String, Int> {
        val synodic = 29.53058867
        val refMillis = 947182440000L // Jan 6, 2000 18:14 UTC new moon
        val daysSince = (System.currentTimeMillis() - refMillis) / 86400000.0
        val phase = ((daysSince % synodic) + synodic) % synodic
        val frac = phase / synodic
        val illum = ((1.0 - cos(2.0 * PI * frac)) * 50.0).toInt().coerceIn(0, 100)
        val info = when {
            frac < 0.06 || frac > 0.94 -> "🌑" to "New Moon"
            frac < 0.22 -> "🌒" to "Waxing Crescent"
            frac < 0.28 -> "🌓" to "First Quarter"
            frac < 0.44 -> "🌔" to "Waxing Gibbous"
            frac < 0.56 -> "🌕" to "Full Moon"
            frac < 0.72 -> "🌖" to "Waning Gibbous"
            frac < 0.78 -> "🌗" to "Last Quarter"
            else -> "🌘" to "Waning Crescent"
        }
        return Triple(info.first, info.second, illum)
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()
        val (emoji, name, illum) = computeMoon()
        provideContent {
            PulseGlanceTheme.Apply(settings.palette) {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(settings.cornerRadiusDp.dp)
                        .background(GlanceTheme.colors.secondaryContainer)
                        .clickable(actionStartActivity<MainActivity>())
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(emoji, style = TextStyle(fontSize = 36.sp))
                    Spacer(GlanceModifier.height(4.dp))
                    Text(name, maxLines = 1, style = TextStyle(color = GlanceTheme.colors.onSecondaryContainer, fontSize = 12.sp, fontWeight = FontWeight.Bold))
                    Text("$illum% lit", style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 11.sp, fontWeight = FontWeight.Medium))
                }
            }
        }
    }
}

class MoonPhaseWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MoonPhaseWidget()
}
