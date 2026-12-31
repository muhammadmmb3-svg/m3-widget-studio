package com.pulsem3.widgets.widgets

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.pulsem3.widgets.data.WidgetRepository
import kotlinx.coroutines.flow.first

class SearchPillWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()

        provideContent {
            val size = LocalSize.current
            val compact = size.width < 180.dp
            val searchIntent = Intent(Intent.ACTION_WEB_SEARCH).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val voiceIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            PulseGlanceTheme.Apply(settings.palette) {
                val bg = GlanceTheme.colors.surfaceVariant.getColor(context)
                val pillRadius = (settings.cornerRadiusDp.coerceAtLeast(28)).dp
                Row(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(pillRadius)
                        .background(PulseGlanceTheme.translucent(bg, settings.opacityPercent))
                        .clickable(actionStartActivity(searchIntent))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = GlanceModifier
                            .size(30.dp)
                            .cornerRadius(15.dp)
                            .background(GlanceTheme.colors.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "G",
                            style = TextStyle(
                                color = GlanceTheme.colors.onPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Spacer(modifier = GlanceModifier.width(10.dp))
                    Text(
                        text = if (compact) "Search" else "Search the web...",
                        modifier = GlanceModifier.defaultWeight(),
                        maxLines = 1,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    if (!compact) {
                        Box(
                            modifier = GlanceModifier
                                .size(30.dp)
                                .cornerRadius(15.dp)
                                .background(GlanceTheme.colors.secondaryContainer)
                                .clickable(actionStartActivity(voiceIntent)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "↗",
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSecondaryContainer,
                                    fontSize = 14.sp,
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

class SearchPillWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SearchPillWidget()
}
