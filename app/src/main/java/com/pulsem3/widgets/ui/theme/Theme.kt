package com.pulsem3.widgets.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.pulsem3.widgets.data.PalettePreset

@Composable
fun PulseM3Theme(
    preset: PalettePreset = PalettePreset.DYNAMIC,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when (preset) {
        PalettePreset.DYNAMIC -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (darkTheme) darkColorScheme() else lightColorScheme()
            }
        }
        PalettePreset.VIOLET -> if (darkTheme) darkColorScheme(
            primary = Color(0xFFD0BCFF),
            primaryContainer = Color(0xFF4F378B),
            secondaryContainer = Color(0xFF4A4458)
        ) else lightColorScheme(
            primary = Color(0xFF6750A4),
            primaryContainer = Color(0xFFEADDFF),
            secondaryContainer = Color(0xFFE8DEF8)
        )
        PalettePreset.MINT -> if (darkTheme) darkColorScheme(
            primary = Color(0xFF81D5C4),
            primaryContainer = Color(0xFF005044),
            secondaryContainer = Color(0xFF334B46)
        ) else lightColorScheme(
            primary = Color(0xFF006B5B),
            primaryContainer = Color(0xFF9DF2E0),
            secondaryContainer = Color(0xFFCCE8E2)
        )
        PalettePreset.AMOLED -> darkColorScheme(
            primary = Color(0xFFA8C7FA),
            primaryContainer = Color(0xFF1A1A1A),
            secondaryContainer = Color(0xFF262626),
            background = Color(0xFF000000),
            surface = Color(0xFF0A0A0A)
        )
        PalettePreset.SUNSET -> if (darkTheme) darkColorScheme(
            primary = Color(0xFFFFB59D),
            primaryContainer = Color(0xFF8C2705),
            secondaryContainer = Color(0xFF5D4036)
        ) else lightColorScheme(
            primary = Color(0xFFB33B15),
            primaryContainer = Color(0xFFFFDBCF),
            secondaryContainer = Color(0xFFFFE0D3)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
