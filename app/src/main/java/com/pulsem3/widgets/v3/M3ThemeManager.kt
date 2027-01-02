package com.pulsem3.widgets.v3

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import org.json.JSONObject
import java.io.InputStream

/**
 * Stable, zero-crash Material 3 Expressive theme engine for M3 FOR GALAXY.
 * Reads all 20 bundled themes from assets/pixel_themes/.
 */
object M3ThemeManager {

    private const val PREFS = "m3_theme_prefs"
    private const val KEY_THEME_ID = "active_theme_id"
    private const val KEY_MODE = "active_theme_mode" // "auto", "light", "dark"
    private const val DEFAULT_THEME_ID = "01_aurora_obsidian"
    private const val ASSET_ROOT = "pixel_themes"

    data class ThemeSummary(
        val id: String,
        val name: String,
        val category: String,
        val seed: Int,
        val secondary: Int,
        val tertiary: Int,
        val shape: String,
        val defaultDark: Boolean,
        val amoled: Boolean,
        val wpKey: String
    )

    data class ThemeColors(
        val primary: Int,
        val onPrimary: Int,
        val primaryContainer: Int,
        val onPrimaryContainer: Int,
        val secondary: Int,
        val onSecondary: Int,
        val secondaryContainer: Int,
        val tertiary: Int,
        val background: Int,
        val onBackground: Int,
        val surface: Int,
        val onSurface: Int,
        val surfaceVariant: Int,
        val onSurfaceVariant: Int,
        val surfaceContainerLow: Int,
        val surfaceContainer: Int,
        val surfaceContainerHigh: Int,
        val surfaceContainerHighest: Int,
        val outline: Int,
        val outlineVariant: Int,
        val isDark: Boolean
    )

    data class ThemeDetail(
        val summary: ThemeSummary,
        val light: ThemeColors,
        val dark: ThemeColors,
        val cardRadiusDp: Float,
        val wallpaperAssetPath: String
    )

    private var cachedList: List<ThemeSummary>? = null
    private val cachedDetails = mutableMapOf<String, ThemeDetail>()

    private fun parseHex(value: String?, fallback: Int): Int {
        if (value.isNullOrBlank()) return fallback
        return try {
            Color.parseColor(value.trim())
        } catch (_: Throwable) {
            fallback
        }
    }

    private fun readAssetText(context: Context, path: String): String? {
        return try {
            context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (_: Throwable) {
            null
        }
    }

    fun getThemes(context: Context): List<ThemeSummary> {
        cachedList?.let { if (it.isNotEmpty()) return it }
        val text = readAssetText(context, "$ASSET_ROOT/themes_index.json") ?: return emptyList()
        val result = mutableListOf<ThemeSummary>()
        try {
            val root = JSONObject(text)
            val arr = root.optJSONArray("themes") ?: return emptyList()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("id").trim()
                if (id.isEmpty()) continue
                result.add(
                    ThemeSummary(
                        id = id,
                        name = o.optString("name", id),
                        category = o.optString("category", "Expressive"),
                        seed = parseHex(o.optString("seed"), 0xFF66E0F5.toInt()),
                        secondary = parseHex(o.optString("sec"), 0xFF9E86F7.toInt()),
                        tertiary = parseHex(o.optString("ter"), 0xFFE6C892.toInt()),
                        shape = o.optString("shape", "squircle"),
                        defaultDark = o.optBoolean("dark", true),
                        amoled = o.optBoolean("amoled", false),
                        wpKey = o.optString("wp", "aurora_dark")
                    )
                )
            }
        } catch (_: Throwable) {
            return emptyList()
        }
        if (result.isNotEmpty()) {
            cachedList = result
        }
        return result
    }

    private fun fallbackColors(dark: Boolean): ThemeColors {
        return if (dark) {
            ThemeColors(
                primary = 0xFFA1EAF7.toInt(),
                onPrimary = 0xFF05424D.toInt(),
                primaryContainer = 0xFF126D7D.toInt(),
                onPrimaryContainer = 0xFFDAF7FC.toInt(),
                secondary = 0xFFB9ACEC.toInt(),
                onSecondary = 0xFF1A0C50.toInt(),
                secondaryContainer = 0xFF2D1D68.toInt(),
                tertiary = 0xFFE7D4B1.toInt(),
                background = 0xFF0A0E0F.toInt(),
                onBackground = 0xFFE8ECED.toInt(),
                surface = 0xFF0A0E0F.toInt(),
                onSurface = 0xFFE8ECED.toInt(),
                surfaceVariant = 0xFF314649.toInt(),
                onSurfaceVariant = 0xFFBDCED1.toInt(),
                surfaceContainerLow = 0xFF131A1B.toInt(),
                surfaceContainer = 0xFF192325.toInt(),
                surfaceContainerHigh = 0xFF202F31.toInt(),
                surfaceContainerHighest = 0xFF273B3F.toInt(),
                outline = 0xFF83A0A5.toInt(),
                outlineVariant = 0xFF3B5054.toInt(),
                isDark = true
            )
        } else {
            ThemeColors(
                primary = 0xFF11A2BB.toInt(),
                onPrimary = 0xFFFFFFFF.toInt(),
                primaryContainer = 0xFFD2F3F9.toInt(),
                onPrimaryContainer = 0xFF063D46.toInt(),
                secondary = 0xFF4428AF.toInt(),
                onSecondary = 0xFFFFFFFF.toInt(),
                secondaryContainer = 0xFFDDD7F4.toInt(),
                tertiary = 0xFFA47B32.toInt(),
                background = 0xFFF9FAFB.toInt(),
                onBackground = 0xFF151D1E.toInt(),
                surface = 0xFFF9FAFB.toInt(),
                onSurface = 0xFF151D1E.toInt(),
                surfaceVariant = 0xFFE0E9EB.toInt(),
                onSurfaceVariant = 0xFF3E575B.toInt(),
                surfaceContainerLow = 0xFFF3F6F7.toInt(),
                surfaceContainer = 0xFFEDF2F3.toInt(),
                surfaceContainerHigh = 0xFFE3EBED.toInt(),
                surfaceContainerHighest = 0xFFD9E5E7.toInt(),
                outline = 0xFF67888E.toInt(),
                outlineVariant = 0xFFC3D2D5.toInt(),
                isDark = false
            )
        }
    }

    private fun parseScheme(obj: JSONObject?, dark: Boolean): ThemeColors {
        val fb = fallbackColors(dark)
        if (obj == null) return fb
        return ThemeColors(
            primary = parseHex(obj.optString("primary"), fb.primary),
            onPrimary = parseHex(obj.optString("onPrimary"), fb.onPrimary),
            primaryContainer = parseHex(obj.optString("primaryContainer"), fb.primaryContainer),
            onPrimaryContainer = parseHex(obj.optString("onPrimaryContainer"), fb.onPrimaryContainer),
            secondary = parseHex(obj.optString("secondary"), fb.secondary),
            onSecondary = parseHex(obj.optString("onSecondary"), fb.onSecondary),
            secondaryContainer = parseHex(obj.optString("secondaryContainer"), fb.secondaryContainer),
            tertiary = parseHex(obj.optString("tertiary"), fb.tertiary),
            background = parseHex(obj.optString("background"), fb.background),
            onBackground = parseHex(obj.optString("onBackground"), fb.onBackground),
            surface = parseHex(obj.optString("surface"), fb.surface),
            onSurface = parseHex(obj.optString("onSurface"), fb.onSurface),
            surfaceVariant = parseHex(obj.optString("surfaceVariant"), fb.surfaceVariant),
            onSurfaceVariant = parseHex(obj.optString("onSurfaceVariant"), fb.onSurfaceVariant),
            surfaceContainerLow = parseHex(obj.optString("surfaceContainerLow"), fb.surfaceContainerLow),
            surfaceContainer = parseHex(obj.optString("surfaceContainer"), fb.surfaceContainer),
            surfaceContainerHigh = parseHex(obj.optString("surfaceContainerHigh"), fb.surfaceContainerHigh),
            surfaceContainerHighest = parseHex(obj.optString("surfaceContainerHighest"), fb.surfaceContainerHighest),
            outline = parseHex(obj.optString("outline"), fb.outline),
            outlineVariant = parseHex(obj.optString("outlineVariant"), fb.outlineVariant),
            isDark = dark
        )
    }

    fun getThemeDetail(context: Context, themeId: String): ThemeDetail {
        cachedDetails[themeId]?.let { return it }
        val summary = getThemes(context).firstOrNull { it.id == themeId }
            ?: getThemes(context).firstOrNull()
            ?: ThemeSummary(
                id = DEFAULT_THEME_ID,
                name = "Aurora Obsidian",
                category = "Luxury Dark",
                seed = 0xFF66E0F5.toInt(),
                secondary = 0xFF9E86F7.toInt(),
                tertiary = 0xFFE6C892.toInt(),
                shape = "squircle",
                defaultDark = true,
                amoled = false,
                wpKey = "aurora_dark"
            )

        val text = readAssetText(context, "$ASSET_ROOT/themes/${summary.id}/theme.json")
        var light = fallbackColors(false)
        var dark = fallbackColors(true)
        var cardRadiusDp = 28f
        var wpPath = "$ASSET_ROOT/wallpapers/pixel_${summary.wpKey}.jpg"

        if (!text.isNullOrBlank()) {
            try {
                val root = JSONObject(text)
                val scheme = root.optJSONObject("colorScheme")
                light = parseScheme(scheme?.optJSONObject("light"), false)
                dark = parseScheme(scheme?.optJSONObject("dark"), true)
                val shapes = root.optJSONObject("shapes")
                if (shapes != null) {
                    cardRadiusDp = shapes.optDouble("cardRadiusDp", 28.0).toFloat().coerceIn(8f, 40f)
                }
                val wp = root.optString("wallpaper").trim()
                if (wp.isNotEmpty()) {
                    wpPath = "$ASSET_ROOT/$wp"
                }
            } catch (_: Throwable) {
                // Keep safe fallbacks
            }
        }

        val detail = ThemeDetail(summary, light, dark, cardRadiusDp, wpPath)
        cachedDetails[summary.id] = detail
        return detail
    }

    fun getActiveThemeId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_THEME_ID, DEFAULT_THEME_ID) ?: DEFAULT_THEME_ID
    }

    fun getActiveMode(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_MODE, "auto") ?: "auto"
    }

    fun getActiveTheme(context: Context): ThemeDetail {
        return getThemeDetail(context, getActiveThemeId(context))
    }

    fun resolveColors(detail: ThemeDetail, mode: String): ThemeColors {
        val useDark = when (mode) {
            "dark" -> true
            "light" -> false
            else -> detail.summary.defaultDark
        }
        return if (useDark) detail.dark else detail.light
    }

    fun getColors(context: Context): ThemeColors {
        val detail = getActiveTheme(context)
        val mode = getActiveMode(context)
        return resolveColors(detail, mode)
    }

    fun applyTheme(context: Context, themeId: String, mode: String = "auto") {
        val safeMode = when (mode) {
            "light", "dark", "auto" -> mode
            else -> "auto"
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_ID, themeId)
            .putString(KEY_MODE, safeMode)
            .apply()
        broadcastWidgetsRefresh(context)
    }

    fun resetToDefault(context: Context) {
        applyTheme(context, DEFAULT_THEME_ID, "auto")
    }

    fun broadcastWidgetsRefresh(context: Context) {
        try {
            val mgr = AppWidgetManager.getInstance(context)
            val cn = ComponentName(context, M3AdaptiveClockWidgetProvider::class.java)
            val ids = mgr.getAppWidgetIds(cn)
            if (ids != null && ids.isNotEmpty()) {
                val intent = Intent(context, M3AdaptiveClockWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        } catch (_: Throwable) {
            // Safe no-op if widget provider isn't active
        }
    }

    fun loadThemeWallpaperBitmap(
        context: Context,
        detail: ThemeDetail,
        maxWidth: Int = 1080,
        maxHeight: Int = 2400
    ): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.assets.open(detail.wallpaperAssetPath).use { stream: InputStream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            var sample = 1
            while (bounds.outWidth / sample > maxWidth * 2 || bounds.outHeight / sample > maxHeight * 2) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.assets.open(detail.wallpaperAssetPath).use { stream: InputStream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }
        } catch (_: Throwable) {
            null
        }
    }
}
