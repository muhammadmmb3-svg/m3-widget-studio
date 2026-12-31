package com.pulsem3.widgets.widgets

import android.content.Context
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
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
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.size
import com.pulsem3.widgets.data.WidgetRepository
import kotlinx.coroutines.flow.first

class DotDateWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()

        provideContent {
            val size = LocalSize.current
            PulseGlanceTheme.Apply(settings.palette) {
                val bg = GlanceTheme.colors.surface.getColor(context)
                    .copy(alpha = settings.opacityPercent.coerceIn(45, 100) / 100f)
                val dot = GlanceTheme.colors.onSurface.getColor(context)
                val label = GlanceTheme.colors.primary.getColor(context)

                val sideDp = minOf(size.width.value, size.height.value).coerceAtLeast(80f)
                val bmpSize = (sideDp * 3f).toInt().coerceIn(280, 768)

                val bmp = ExpressiveCanvas.drawDotMatrixDate(
                    bgColor = bg.toArgb(),
                    dotColor = dot.toArgb(),
                    labelColor = label.toArgb(),
                    sizePx = bmpSize
                )

                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .clickable(actionRunCallback<RefreshDotDateAction>()),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(bmp),
                        contentDescription = "Dot-Matrix Date Card",
                        contentScale = ContentScale.Fit,
                        modifier = GlanceModifier.size((sideDp * 0.96f).dp)
                    )
                }
            }
        }
    }
}

class RefreshDotDateAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        DotDateWidget().updateAll(context)
    }
}

class DotDateWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DotDateWidget()
}
