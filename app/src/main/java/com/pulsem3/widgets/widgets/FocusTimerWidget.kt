package com.pulsem3.widgets.widgets

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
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
import com.pulsem3.widgets.data.WidgetRepository
import kotlinx.coroutines.flow.first

private val PRESET_MIN_KEY = ActionParameters.Key<Int>("preset_min")

class FocusTimerWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()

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
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = if (settings.focusRunning) "Focusing…" else "Focus Ready",
                                style = TextStyle(
                                    color = GlanceTheme.colors.primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "${settings.focusMinutes}:00",
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurface,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Button(
                            text = if (settings.focusRunning) "Pause" else "Start",
                            onClick = actionRunCallback<ToggleFocusAction>()
                        )
                    }
                    Spacer(modifier = GlanceModifier.height(10.dp))
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        listOf(15, 25, 50).forEachIndexed { idx, mins ->
                            if (idx > 0) Spacer(modifier = GlanceModifier.width(6.dp))
                            Button(
                                text = "${mins}m",
                                onClick = actionRunCallback<SetFocusPresetAction>(
                                    actionParametersOf(PRESET_MIN_KEY to mins)
                                ),
                                modifier = GlanceModifier.defaultWeight().height(38.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

class ToggleFocusAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        WidgetRepository(context).toggleFocusRunning()
        FocusTimerWidget().updateAll(context)
    }
}

class SetFocusPresetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val mins = parameters[PRESET_MIN_KEY] ?: 25
        WidgetRepository(context).setFocusPreset(mins)
        FocusTimerWidget().updateAll(context)
    }
}

class FocusTimerWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FocusTimerWidget()
}
