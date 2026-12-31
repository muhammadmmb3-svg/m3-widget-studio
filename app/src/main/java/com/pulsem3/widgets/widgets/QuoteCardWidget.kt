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
import java.util.Calendar

class QuoteCardWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    private val quotes = listOf(
        "Small daily builds beat big someday plans." to "M3 Studio",
        "Stay curious. Ship ugly. Refine into art." to "Builder Note",
        "Focus on the one step right in front of you." to "Daily Reminder",
        "Simplicity is the hardest feature to design." to "Craft",
        "Discipline compounds faster than motivation." to "Daily Note",
        "Make it live, make it yours, make it count." to "M3 FOR GALAXY",
        "Good design feels quiet until you need it." to "Expressive"
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()
        val idx = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % quotes.size
        val (quote, author) = quotes[idx]

        provideContent {
            PulseGlanceTheme.Apply(settings.palette) {
                val bg = GlanceTheme.colors.secondaryContainer.getColor(context)
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(settings.cornerRadiusDp.dp)
                        .background(PulseGlanceTheme.translucent(bg, settings.opacityPercent))
                        .clickable(actionStartActivity<MainActivity>())
                        .padding(16.dp),
                    verticalArrangement = Alignment.CenterVertically
                ) {
                    Text(
                        text = "QUOTE OF THE DAY",
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(GlanceModifier.height(6.dp))
                    Text(
                        text = quote,
                        maxLines = 4,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSecondaryContainer,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(GlanceModifier.height(6.dp))
                    Text(
                        text = "— $author",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }
    }
}

class QuoteCardWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuoteCardWidget()
}
