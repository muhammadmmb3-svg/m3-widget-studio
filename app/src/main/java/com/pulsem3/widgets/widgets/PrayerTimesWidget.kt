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
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.pulsem3.widgets.MainActivity
import com.pulsem3.widgets.data.WidgetRepository
import kotlinx.coroutines.flow.first
import java.util.Calendar

class PrayerTimesWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    private val schedule = listOf(
        Triple("Fajr", 5 * 60 + 15, "5:15 AM"),
        Triple("Dhuhr", 12 * 60 + 15, "12:15 PM"),
        Triple("Asr", 15 * 60 + 45, "3:45 PM"),
        Triple("Maghrib", 17 * 60 + 30, "5:30 PM"),
        Triple("Isha", 19 * 60 + 0, "7:00 PM")
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()
        val cal = Calendar.getInstance()
        val nowMins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val next = schedule.firstOrNull { it.second > nowMins } ?: schedule.first()
        val diff = if (next.second > nowMins) next.second - nowMins else (1440 - nowMins + next.second)
        val hrs = diff / 60
        val mins = diff % 60

        provideContent {
            PulseGlanceTheme.Apply(settings.palette) {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(settings.cornerRadiusDp.dp)
                        .background(GlanceTheme.colors.primaryContainer)
                        .clickable(actionStartActivity<MainActivity>())
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("NEXT PRAYER", style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 10.sp, fontWeight = FontWeight.Bold))
                        Spacer(GlanceModifier.defaultWeight())
                        Text("in ${hrs}h ${mins}m", style = TextStyle(color = GlanceTheme.colors.onPrimaryContainer, fontSize = 10.sp, fontWeight = FontWeight.Medium))
                    }
                    Spacer(GlanceModifier.height(4.dp))
                    Text("${next.first} • ${next.third}", style = TextStyle(color = GlanceTheme.colors.onPrimaryContainer, fontSize = 20.sp, fontWeight = FontWeight.Bold))
                    Spacer(GlanceModifier.height(6.dp))
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        schedule.forEach { (name, _, _) ->
                            val isNext = name == next.first
                            Text(
                                text = name.take(3),
                                modifier = GlanceModifier.defaultWeight(),
                                style = TextStyle(
                                    color = if (isNext) GlanceTheme.colors.primary else GlanceTheme.colors.onSurfaceVariant,
                                    fontSize = 10.sp,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

class PrayerTimesWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PrayerTimesWidget()
}
