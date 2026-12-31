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
import androidx.glance.appwidget.LinearProgressIndicator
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

class HydrationHabitWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()
        val progress = (settings.waterCount.toFloat() / settings.waterGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

        provideContent {
            PulseGlanceTheme.Apply(settings.palette) {
                val bg = GlanceTheme.colors.secondaryContainer.getColor(context)
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(settings.cornerRadiusDp.dp)
                        .background(PulseGlanceTheme.translucent(bg, settings.opacityPercent))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Water",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSecondaryContainer,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = "${settings.waterCount}/${settings.waterGoal}",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSecondaryContainer,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = progress,
                        modifier = GlanceModifier.fillMaxWidth().height(9.dp).cornerRadius(5.dp),
                        color = GlanceTheme.colors.primary,
                        backgroundColor = GlanceTheme.colors.surface
                    )
                    Spacer(modifier = GlanceModifier.height(12.dp))
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        Button(
                            text = "−",
                            onClick = actionRunCallback<RemoveWaterAction>(),
                            modifier = GlanceModifier.defaultWeight().height(40.dp)
                        )
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Button(
                            text = "+",
                            onClick = actionRunCallback<AddWaterAction>(),
                            modifier = GlanceModifier.defaultWeight().height(40.dp)
                        )
                    }
                }
            }
        }
    }
}

class AddWaterAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        WidgetRepository(context).adjustWater(+1)
        HydrationHabitWidget().updateAll(context)
    }
}

class RemoveWaterAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        WidgetRepository(context).adjustWater(-1)
        HydrationHabitWidget().updateAll(context)
    }
}

class HydrationHabitWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HydrationHabitWidget()
}
