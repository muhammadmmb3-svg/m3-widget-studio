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
import com.pulsem3.widgets.MainActivity
import com.pulsem3.widgets.data.WidgetRepository
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CalendarAgendaWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetRepository(context).settingsFlow.first()
        val cal = Calendar.getInstance()
        val dayNum = cal.get(Calendar.DAY_OF_MONTH)
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val daysLeft = daysInMonth - dayNum
        val monthPct = ((dayNum.toFloat() / daysInMonth.toFloat()) * 100).toInt().coerceIn(1, 100)
        val dayName = SimpleDateFormat("EEEE", Locale.getDefault()).format(cal.time).uppercase()
        val monthYear = SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(cal.time)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val maxDayOfYear = cal.getActualMaximum(Calendar.DAY_OF_YEAR)
        val yearPct = ((dayOfYear.toFloat() / maxDayOfYear.toFloat()) * 100).toInt()

        provideContent {
            val size = LocalSize.current
            val compact = size.width < 150.dp || size.height < 100.dp

            PulseGlanceTheme.Apply(settings.palette) {
                val bg = GlanceTheme.colors.primaryContainer.getColor(context)
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(settings.cornerRadiusDp.dp)
                        .background(PulseGlanceTheme.translucent(bg, settings.opacityPercent))
                        .clickable(actionStartActivity<MainActivity>())
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .cornerRadius(14.dp)
                                .background(GlanceTheme.colors.primary)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = dayName.take(3),
                                style = TextStyle(
                                    color = GlanceTheme.colors.onPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Spacer(GlanceModifier.width(8.dp))
                        Text(
                            text = monthYear,
                            maxLines = 1,
                            style = TextStyle(
                                color = GlanceTheme.colors.onPrimaryContainer,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                    Spacer(GlanceModifier.height(6.dp))
                    Text(
                        text = "$dayNum",
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = if (compact) 30.sp else 40.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    if (!compact) {
                        Spacer(GlanceModifier.height(4.dp))
                        Text(
                            text = "$daysLeft days left in month • Year $yearPct%",
                            maxLines = 1,
                            style = TextStyle(
                                color = GlanceTheme.colors.onPrimaryContainer,
                                fontSize = 11.sp
                            )
                        )
                        Spacer(GlanceModifier.height(6.dp))
                        // Simple native pill progress bar
                        val filledSteps = (monthPct / 10).coerceIn(1, 10)
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .cornerRadius(4.dp)
                                .background(GlanceTheme.colors.surfaceVariant)
                        ) {
                            Box(
                                modifier = GlanceModifier
                                    .defaultWeight()
                                    .fillMaxHeight()
                                    .cornerRadius(4.dp)
                                    .background(GlanceTheme.colors.primary)
                            ) {}
                            if (filledSteps < 10) {
                                Box(
                                    modifier = GlanceModifier
                                        .width(((10 - filledSteps) * 14).dp)
                                        .fillMaxHeight()
                                ) {}
                            }
                        }
                    }
                }
            }
        }
    }
}

class CalendarAgendaWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CalendarAgendaWidget()
}
