package com.pulsem3.widgets.widgets

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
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
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.pulsem3.widgets.data.WidgetRepository
import kotlinx.coroutines.flow.first

class HabitStreakWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()
        val doneToday = (settings.habitDaysMask and (1 shl 6)) != 0
        val count = (0..6).count { (settings.habitDaysMask and (1 shl it)) != 0 }

        provideContent {
            PulseGlanceTheme.Apply(settings.palette) {
                val bg = GlanceTheme.colors.surface.getColor(context)
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(settings.cornerRadiusDp.dp)
                        .background(PulseGlanceTheme.translucent(bg, settings.opacityPercent))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = settings.habitName,
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurface,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "$count/7 days active 🔥",
                                style = TextStyle(
                                    color = GlanceTheme.colors.primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                        Button(
                            text = if (doneToday) "Done ✓" else "Check",
                            onClick = actionRunCallback<ToggleHabitTodayAction>()
                        )
                    }
                    Spacer(modifier = GlanceModifier.height(10.dp))
                    Row(modifier = GlanceModifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        val labels = listOf("M", "T", "W", "T", "F", "S", "T")
                        labels.forEachIndexed { idx, label ->
                            val checked = (settings.habitDaysMask and (1 shl idx)) != 0
                            Column(
                                modifier = GlanceModifier.defaultWeight(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (checked) "●" else "○",
                                    style = TextStyle(
                                        color = if (checked) GlanceTheme.colors.primary else GlanceTheme.colors.onSurfaceVariant,
                                        fontSize = 18.sp
                                    )
                                )
                                Text(
                                    text = label,
                                    style = TextStyle(
                                        color = GlanceTheme.colors.onSurfaceVariant,
                                        fontSize = 10.sp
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

class ToggleHabitTodayAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        WidgetRepository(context).toggleHabitToday()
        HabitStreakWidget().updateAll(context)
    }
}

class HabitStreakWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HabitStreakWidget()
}
