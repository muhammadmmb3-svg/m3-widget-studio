package com.pulsem3.widgets.v3

import android.content.Context
import android.os.Build

/**
 * All 28 adaptive digital clock styles from digital-clocks-adaptive.html.
 * Pulls live Material You accent color on Android 12+ (API 31+).
 */
object M3AdaptiveClocks {

    data class ClockSpec(
        val id: String,
        val name: String,
        val fontFamily: String,
        val sizeCqw: Int,
        val fallbackColorHex: String,
        val extraCss: String = "",
        val stacked: Boolean = false
    )

    val ALL: List<ClockSpec> = listOf(
        ClockSpec("orbit", "Orbit", "Orbitron", 17, "#0aa5c2", "text-shadow:0 0 14px #0bd"),
        ClockSpec("poster", "Poster", "Bebas Neue", 32, "#ff4d2e"),
        ClockSpec("terminal", "Terminal", "VT323", 30, "#22a84a", "text-shadow:0 0 8px #0f4"),
        ClockSpec("amber_lcd", "Amber LCD", "Share Tech Mono", 22, "#d98e00"),
        ClockSpec("editorial", "Editorial", "Playfair Display", 24, "#6b7fb3", "font-style:italic"),
        ClockSpec("neon_tube", "Neon tube", "Monoton", 18, "#e83fb4", "text-shadow:0 0 18px #f0a"),
        ClockSpec("synthwave", "Synthwave", "Audiowide", 18, "#ff5e7e", "text-shadow:3px 3px #00b8d9"),
        ClockSpec("blueprint", "Blueprint", "Major Mono Display", 16, "#2f86d6"),
        ClockSpec("block", "Block", "Rubik Mono One", 14, "#d4a500"),
        ClockSpec("script", "Script", "Pacifico", 21, "#d6568a"),
        ClockSpec("arcade", "Arcade", "Press Start 2P", 12, "#e63946", "text-shadow:4px 4px #1d3557"),
        ClockSpec("cockpit", "Cockpit", "Michroma", 15, "#5aa832"),
        ClockSpec("starfield", "Starfield", "Codystar", 22, "#7c83ff", "text-shadow:0 0 6px #fff"),
        ClockSpec("marquee", "Marquee", "Bungee Shade", 17, "#c4513f"),
        ClockSpec("air", "Air", "Comfortaa", 22, "#1d98ac"),
        ClockSpec("impact", "Impact", "Anton", 32, "#888888", "letter-spacing:.04em"),
        ClockSpec("pixel", "Pixel", "Silkscreen", 19, "#6f8f4e"),
        ClockSpec("roman", "Roman", "Cinzel", 21, "#b8942f"),
        ClockSpec("nixie", "Nixie", "Nixie One", 27, "#ff7a1f", "text-shadow:0 0 6px #ff6a00,0 0 22px #ff4500"),
        ClockSpec("dot_matrix", "Dot matrix", "Doto", 24, "#ff3b30"),
        ClockSpec("google_sans_bulky", "Google Sans bulky", "Google Sans Flex", 24, "#4285f4", "font-weight:1000;font-variation-settings:'ROND' 100", stacked = true),
        ClockSpec("google_sans_wide", "Google Sans wide", "Google Sans Flex", 19, "#e8710a", "font-weight:900;font-stretch:151%;font-variation-settings:'ROND' 100"),
        ClockSpec("m3_tall", "M3 tall", "Google Sans Flex", 40, "#9a6cf0", "font-weight:700;font-stretch:25%;font-variation-settings:'ROND' 100"),
        ClockSpec("m3_thin", "M3 thin", "Google Sans Flex", 30, "#0f9d8a", "font-weight:100;font-variation-settings:'ROND' 100"),
        ClockSpec("m3_roboto_flex", "M3 Roboto Flex", "Roboto Flex", 22, "#d6457a", "font-weight:1000;font-stretch:151%"),
        ClockSpec("samsung_stacked", "Samsung style stacked", "Outfit", 24, "#3b6fe0", "font-weight:600", stacked = true),
        ClockSpec("samsung_thin", "Samsung style thin", "Outfit", 30, "#8a8f99", "font-weight:200"),
        ClockSpec("samsung_sharp", "Samsung style sharp", "Urbanist", 28, "#1a9e5c", "font-weight:800")
    )

    fun resolveMaterialYouSeedHex(context: Context): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                val color = context.getColor(android.R.color.system_accent1_500)
                String.format("#%06X", 0xFFFFFF and color)
            } catch (_: Throwable) {
                "#6750a4"
            }
        } else {
            "#6750a4"
        }
    }
}
