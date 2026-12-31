package com.pulsem3.widgets.widgets

import android.content.Context
import android.content.Intent
import android.provider.Settings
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
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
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

class QuickTogglesWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()

        provideContent {
            val size = LocalSize.current
            val stacked = size.height >= 100.dp && size.width < 220.dp

            val tiles = listOf(
                Triple("Wi-Fi", "◉", Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)),
                Triple("BT", "◈", Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)),
                Triple("Sound", "♪", Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)),
                Triple("Display", "☀", Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            )

            PulseGlanceTheme.Apply(settings.palette) {
                val bg = GlanceTheme.colors.surfaceVariant.getColor(context)
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(settings.cornerRadiusDp.dp)
                        .background(PulseGlanceTheme.translucent(bg, settings.opacityPercent))
                        .padding(8.dp)
                ) {
                    if (stacked) {
                        Column(modifier = GlanceModifier.fillMaxSize()) {
                            Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                                ToggleTile(tiles[0], GlanceModifier.defaultWeight().fillMaxHeight())
                                Spacer(GlanceModifier.width(6.dp))
                                ToggleTile(tiles[1], GlanceModifier.defaultWeight().fillMaxHeight())
                            }
                            Spacer(GlanceModifier.height(6.dp))
                            Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                                ToggleTile(tiles[2], GlanceModifier.defaultWeight().fillMaxHeight())
                                Spacer(GlanceModifier.width(6.dp))
                                ToggleTile(tiles[3], GlanceModifier.defaultWeight().fillMaxHeight())
                            }
                        }
                    } else {
                        Row(modifier = GlanceModifier.fillMaxSize()) {
                            tiles.forEachIndexed { idx, tile ->
                                ToggleTile(tile, GlanceModifier.defaultWeight().fillMaxHeight())
                                if (idx < tiles.lastIndex) Spacer(GlanceModifier.width(6.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun ToggleTile(tile: Triple<String, String, Intent>, modifier: GlanceModifier) {
    val (label, glyph, intent) = tile
    Column(
        modifier = modifier
            .cornerRadius(16.dp)
            .background(GlanceTheme.colors.primaryContainer)
            .clickable(actionStartActivity(intent))
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = glyph,
            style = TextStyle(
                color = GlanceTheme.colors.primary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = label,
            maxLines = 1,
            style = TextStyle(
                color = GlanceTheme.colors.onPrimaryContainer,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

class QuickTogglesWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuickTogglesWidget()
}
