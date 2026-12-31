package com.pulsem3.widgets.widgets

import android.content.Context
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.updateAll
import androidx.glance.color.ColorProvider
import androidx.glance.color.ColorProviders
import androidx.glance.material3.ColorProviders as M3ColorProviders
import androidx.glance.unit.ColorProvider as GlanceColorProvider
import com.pulsem3.widgets.data.PalettePreset

object PulseGlanceTheme {

    fun providersFor(preset: PalettePreset): ColorProviders? = when (preset) {
        PalettePreset.DYNAMIC -> null
        PalettePreset.VIOLET -> M3ColorProviders(
            light = lightColorScheme(
                primary = Color(0xFF6750A4), onPrimary = Color.White,
                primaryContainer = Color(0xFFEADDFF), onPrimaryContainer = Color(0xFF21005D),
                secondaryContainer = Color(0xFFE8DEF8), onSecondaryContainer = Color(0xFF1D192B),
                surface = Color(0xFFFEF7FF), onSurface = Color(0xFF1D1B20),
                surfaceVariant = Color(0xFFE7E0EC), onSurfaceVariant = Color(0xFF49454F)
            ),
            dark = darkColorScheme(
                primary = Color(0xFFD0BCFF), onPrimary = Color(0xFF381E72),
                primaryContainer = Color(0xFF4F378B), onPrimaryContainer = Color(0xFFEADDFF),
                secondaryContainer = Color(0xFF4A4458), onSecondaryContainer = Color(0xFFE8DEF8),
                surface = Color(0xFF141218), onSurface = Color(0xFFE6E0E9),
                surfaceVariant = Color(0xFF49454F), onSurfaceVariant = Color(0xFFCAC4D0)
            )
        )
        PalettePreset.MINT -> M3ColorProviders(
            light = lightColorScheme(
                primary = Color(0xFF006B5B), onPrimary = Color.White,
                primaryContainer = Color(0xFF9DF2E0), onPrimaryContainer = Color(0xFF00201B),
                secondaryContainer = Color(0xFFCCE8E2), onSecondaryContainer = Color(0xFF06201B),
                surface = Color(0xFFF4FBF9), onSurface = Color(0xFF161D1C),
                surfaceVariant = Color(0xFFDAE5E2), onSurfaceVariant = Color(0xFF3F4947)
            ),
            dark = darkColorScheme(
                primary = Color(0xFF81D5C4), onPrimary = Color(0xFF00382F),
                primaryContainer = Color(0xFF005044), onPrimaryContainer = Color(0xFF9DF2E0),
                secondaryContainer = Color(0xFF334B46), onSecondaryContainer = Color(0xFFCCE8E2),
                surface = Color(0xFF0E1513), onSurface = Color(0xFFDDE4E2),
                surfaceVariant = Color(0xFF3F4947), onSurfaceVariant = Color(0xFFBEC9C6)
            )
        )
        PalettePreset.AMOLED -> M3ColorProviders(
            light = darkColorScheme(
                primary = Color(0xFFA8C7FA), onPrimary = Color(0xFF062E6F),
                primaryContainer = Color(0xFF1A1A1A), onPrimaryContainer = Color(0xFFE3E3E3),
                secondaryContainer = Color(0xFF262626), onSecondaryContainer = Color(0xFFD4D4D4),
                surface = Color(0xFF000000), onSurface = Color(0xFFFFFFFF),
                surfaceVariant = Color(0xFF1C1C1C), onSurfaceVariant = Color(0xFFB5B5B5)
            ),
            dark = darkColorScheme(
                primary = Color(0xFFA8C7FA), onPrimary = Color(0xFF062E6F),
                primaryContainer = Color(0xFF1A1A1A), onPrimaryContainer = Color(0xFFE3E3E3),
                secondaryContainer = Color(0xFF262626), onSecondaryContainer = Color(0xFFD4D4D4),
                surface = Color(0xFF000000), onSurface = Color(0xFFFFFFFF),
                surfaceVariant = Color(0xFF1C1C1C), onSurfaceVariant = Color(0xFFB5B5B5)
            )
        )
        PalettePreset.SUNSET -> M3ColorProviders(
            light = lightColorScheme(
                primary = Color(0xFFB33B15), onPrimary = Color.White,
                primaryContainer = Color(0xFFFFDBCF), onPrimaryContainer = Color(0xFF3D0C00),
                secondaryContainer = Color(0xFFFFE0D3), onSecondaryContainer = Color(0xFF2C160E),
                surface = Color(0xFFFFF8F6), onSurface = Color(0xFF231917),
                surfaceVariant = Color(0xFFF5DDD5), onSurfaceVariant = Color(0xFF53433E)
            ),
            dark = darkColorScheme(
                primary = Color(0xFFFFB59D), onPrimary = Color(0xFF5E1700),
                primaryContainer = Color(0xFF8C2705), onPrimaryContainer = Color(0xFFFFDBCF),
                secondaryContainer = Color(0xFF5D4036), onSecondaryContainer = Color(0xFFFFDBCF),
                surface = Color(0xFF1A110F), onSurface = Color(0xFFF1DFD9),
                surfaceVariant = Color(0xFF53433E), onSurfaceVariant = Color(0xFFD8C2BA)
            )
        )
    }

    /** Applies the user's glass opacity slider cleanly on dark/light card backgrounds. */
    fun translucent(base: Color, opacityPercent: Int): GlanceColorProvider {
        val alpha = (opacityPercent.coerceIn(45, 100) / 100f)
        return ColorProvider(day = base.copy(alpha = alpha), night = base.copy(alpha = alpha))
    }

    @Composable
    fun Apply(preset: PalettePreset, content: @Composable () -> Unit) {
        val custom = providersFor(preset)
        if (custom != null) {
            GlanceTheme(colors = custom, content = content)
        } else {
            GlanceTheme(content = content)
        }
    }

    suspend fun refreshAllWidgets(context: Context) {
        ClockDateWidget().updateAll(context)
        BatterySystemWidget().updateAll(context)
        HydrationHabitWidget().updateAll(context)
        QuickTodoWidget().updateAll(context)
        StickyNoteWidget().updateAll(context)
        FocusTimerWidget().updateAll(context)
        WeatherWidget().updateAll(context)
        HabitStreakWidget().updateAll(context)
        ScallopClockWidget().updateAll(context)
        TallClockWidget().updateAll(context)
        BatteryRingWidget().updateAll(context)
        DotDateWidget().updateAll(context)
        GallerySkinWidget().updateAll(context)
        SearchPillWidget().updateAll(context)
        QuickTogglesWidget().updateAll(context)
        CalendarAgendaWidget().updateAll(context)
        StorageRamWidget().updateAll(context)
        QuoteCardWidget().updateAll(context)
        WorldClockWidget().updateAll(context)
        ChaiTrackerWidget().updateAll(context)
        MoonPhaseWidget().updateAll(context)
        PrayerTimesWidget().updateAll(context)
    }
}
