package com.pulsem3.widgets.v3

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import androidx.core.content.ContextCompat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

enum class WallCategory(val label: String, val subtitle: String, val accentHex: String) {
    EXPRESSIVE("M3 Expressive", "Scallops, arches & bold flat geometry", "#A8C7FA"),
    REALISTIC("Atmospheric", "Silky lighting, horizons & depth gradients", "#FF8A65"),
    AMOLED("AMOLED Minimal", "True black contrast & crisp shapes", "#D0BCFF"),
    LIVE_SYNC("Material You", "Auto-synced to your system wallpaper tones", "#9CD6B5")
}

data class WallSpec(
    val id: Int,
    val title: String,
    val category: WallCategory,
    val c1: String,
    val c2: String,
    val c3: String,
    val style: Int
)

object M3WallpaperLibrary {
    val all: List<WallSpec> = listOf(
        // Material 3 Expressive (10)
        WallSpec(1, "Cobalt Scallop", WallCategory.EXPRESSIVE, "#1A1B2E", "#A8C7FA", "#D0BCFF", 0),
        WallSpec(2, "Crimson Arch", WallCategory.EXPRESSIVE, "#2B1114", "#FF8A80", "#FFD180", 1),
        WallSpec(3, "Matcha Pills", WallCategory.EXPRESSIVE, "#102019", "#9CD6B5", "#E8F5E9", 2),
        WallSpec(4, "Lavender Cookie", WallCategory.EXPRESSIVE, "#1E1630", "#D0BCFF", "#F8BBD0", 0),
        WallSpec(5, "Sunset Bauhaus", WallCategory.EXPRESSIVE, "#2A150E", "#FFAB91", "#FFE082", 3),
        WallSpec(6, "Ocean Clover", WallCategory.EXPRESSIVE, "#0A1E2B", "#80DEEA", "#A8C7FA", 4),
        WallSpec(7, "Rose Geometry", WallCategory.EXPRESSIVE, "#2A101D", "#F48FB1", "#D0BCFF", 1),
        WallSpec(8, "Slate Orbit", WallCategory.EXPRESSIVE, "#171C26", "#90CAF9", "#E0F2F1", 4),
        WallSpec(9, "Honeycomb Pop", WallCategory.EXPRESSIVE, "#241D0D", "#FFE082", "#FFAB91", 2),
        WallSpec(10, "Candy Dots", WallCategory.EXPRESSIVE, "#1B152B", "#CE93D8", "#80DEEA", 3),

        // Hyper-Realistic Atmospheric Gradients (10)
        WallSpec(11, "Crimson Silk", WallCategory.REALISTIC, "#1E0A0E", "#B83A2D", "#FF9A76", 10),
        WallSpec(12, "Midnight Aurora", WallCategory.REALISTIC, "#040B14", "#0D5E6B", "#64FFDA", 11),
        WallSpec(13, "Desert Dusk", WallCategory.REALISTIC, "#1E1019", "#C85A32", "#FFD180", 12),
        WallSpec(14, "Alpine Mist", WallCategory.REALISTIC, "#0E1722", "#3B5978", "#DCE8F5", 13),
        WallSpec(15, "Violet Nebula", WallCategory.REALISTIC, "#0D071E", "#5E35B1", "#FF80AB", 11),
        WallSpec(16, "Golden Horizon", WallCategory.REALISTIC, "#1A120A", "#C77822", "#FFF1A8", 12),
        WallSpec(17, "Deep Pacific", WallCategory.REALISTIC, "#030D1C", "#0D47A1", "#4DD0E1", 10),
        WallSpec(18, "Ember Glow", WallCategory.REALISTIC, "#160707", "#A3241B", "#FFCA28", 10),
        WallSpec(19, "Emerald Canopy", WallCategory.REALISTIC, "#05140E", "#1B6B46", "#A5D6A7", 13),
        WallSpec(20, "Peach Cloud", WallCategory.REALISTIC, "#21121A", "#E57373", "#FFE0B2", 12),

        // AMOLED Minimal (10)
        WallSpec(21, "Void Ring", WallCategory.AMOLED, "#000000", "#1E2235", "#A8C7FA", 20),
        WallSpec(22, "Obsidian Wave", WallCategory.AMOLED, "#000000", "#181822", "#D0BCFF", 21),
        WallSpec(23, "Stealth Grid", WallCategory.AMOLED, "#000000", "#141820", "#80DEEA", 22),
        WallSpec(24, "Crimson Halo", WallCategory.AMOLED, "#000000", "#2A0F14", "#FF6B6B", 20),
        WallSpec(25, "Carbon Arc", WallCategory.AMOLED, "#000000", "#161B19", "#9CD6B5", 21),
        WallSpec(26, "Amber Horizon", WallCategory.AMOLED, "#000000", "#24190C", "#FFD54F", 20),
        WallSpec(27, "Pure Monolith", WallCategory.AMOLED, "#000000", "#1A1A22", "#E8EAF6", 22),
        WallSpec(28, "Midnight Pill", WallCategory.AMOLED, "#000000", "#14172B", "#82B1FF", 21),
        WallSpec(29, "Neon Whisper", WallCategory.AMOLED, "#000000", "#1D0E26", "#EA80FC", 20),
        WallSpec(30, "Zero Dusk", WallCategory.AMOLED, "#000000", "#1A1412", "#FFAB91", 22),

        // Live Material You Sync (10)
        WallSpec(31, "Live Scallop", WallCategory.LIVE_SYNC, "#1A1B2E", "#A8C7FA", "#D0BCFF", 30),
        WallSpec(32, "Live Aurora", WallCategory.LIVE_SYNC, "#1A1B2E", "#A8C7FA", "#D0BCFF", 31),
        WallSpec(33, "Live Arch", WallCategory.LIVE_SYNC, "#1A1B2E", "#A8C7FA", "#D0BCFF", 32),
        WallSpec(34, "Live Silk", WallCategory.LIVE_SYNC, "#1A1B2E", "#A8C7FA", "#D0BCFF", 33),
        WallSpec(35, "Live Orbit", WallCategory.LIVE_SYNC, "#1A1B2E", "#A8C7FA", "#D0BCFF", 30),
        WallSpec(36, "Live Horizon", WallCategory.LIVE_SYNC, "#1A1B2E", "#A8C7FA", "#D0BCFF", 31),
        WallSpec(37, "Live Clover", WallCategory.LIVE_SYNC, "#1A1B2E", "#A8C7FA", "#D0BCFF", 32),
        WallSpec(38, "Live Wave", WallCategory.LIVE_SYNC, "#1A1B2E", "#A8C7FA", "#D0BCFF", 33),
        WallSpec(39, "Live Halo", WallCategory.LIVE_SYNC, "#1A1B2E", "#A8C7FA", "#D0BCFF", 30),
        WallSpec(40, "Live Dusk", WallCategory.LIVE_SYNC, "#1A1B2E", "#A8C7FA", "#D0BCFF", 31)
    )

    private fun resolveColors(context: Context, spec: WallSpec): Triple<Int, Int, Int> {
        return if (spec.category == WallCategory.LIVE_SYNC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Triple(
                ContextCompat.getColor(context, android.R.color.system_neutral1_900),
                ContextCompat.getColor(context, android.R.color.system_accent1_300),
                ContextCompat.getColor(context, android.R.color.system_accent3_200)
            )
        } else {
            Triple(Color.parseColor(spec.c1), Color.parseColor(spec.c2), Color.parseColor(spec.c3))
        }
    }

    private fun scallopPath(cx: Float, cy: Float, rBase: Float, amp: Float, lobes: Int): Path {
        val p = Path()
        val steps = 140
        for (i in 0..steps) {
            val a = 2.0 * PI * i / steps
            val r = rBase + amp * cos(lobes * a).toFloat()
            val x = cx + r * cos(a).toFloat()
            val y = cy + r * sin(a).toFloat()
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        return p
    }

    fun render(context: Context, spec: WallSpec, wPx: Int, hPx: Int): Bitmap {
        val bmp = Bitmap.createBitmap(wPx, hPx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val w = wPx.toFloat()
        val h = hPx.toFloat()
        val (bg, a1, a2) = resolveColors(context, spec)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)

        c.drawColor(bg)

        when (spec.style) {
            0, 30 -> { // Bold Scallop Center + corner discs
                p.color = a1; p.alpha = 52
                c.drawPath(scallopPath(w * 0.5f, h * 0.52f, w * 0.56f, w * 0.06f, 12), p)
                p.color = a2; p.alpha = 95
                c.drawPath(scallopPath(w * 0.5f, h * 0.52f, w * 0.36f, w * 0.045f, 8), p)
                p.color = a1; p.alpha = 200
                c.drawCircle(w * 0.85f, h * 0.14f, w * 0.18f, p)
                p.alpha = 255
            }
            1, 32 -> { // Layered Arches
                p.color = a1; p.alpha = 70
                c.drawRoundRect(RectF(w * 0.10f, h * 0.18f, w * 0.90f, h * 1.1f), w * 0.42f, w * 0.42f, p)
                p.color = a2; p.alpha = 110
                c.drawRoundRect(RectF(w * 0.24f, h * 0.34f, w * 0.76f, h * 1.1f), w * 0.28f, w * 0.28f, p)
                p.alpha = 255
            }
            2 -> { // Expressive stacked pills
                p.color = a1; p.alpha = 80
                c.drawRoundRect(RectF(w * 0.08f, h * 0.18f, w * 0.62f, h * 0.34f), w * 0.08f, w * 0.08f, p)
                p.color = a2; p.alpha = 120
                c.drawRoundRect(RectF(w * 0.36f, h * 0.38f, w * 0.92f, h * 0.56f), w * 0.09f, w * 0.09f, p)
                p.color = a1; p.alpha = 160
                c.drawCircle(w * 0.28f, h * 0.74f, w * 0.20f, p)
                p.alpha = 255
            }
            3 -> { // Bauhaus geometric constellation
                p.color = a1; p.alpha = 120
                c.drawCircle(w * 0.26f, h * 0.26f, w * 0.26f, p)
                p.color = a2; p.alpha = 140
                c.drawRoundRect(RectF(w * 0.44f, h * 0.36f, w * 0.94f, h * 0.68f), w * 0.14f, w * 0.14f, p)
                p.color = a1; p.alpha = 70
                c.drawCircle(w * 0.72f, h * 0.80f, w * 0.30f, p)
                p.alpha = 255
            }
            4 -> { // Clover & Orbit rings
                p.color = a1; p.alpha = 65
                c.drawPath(scallopPath(w * 0.5f, h * 0.46f, w * 0.44f, w * 0.09f, 4), p)
                p.style = Paint.Style.STROKE; p.strokeWidth = w * 0.025f; p.color = a2; p.alpha = 150
                c.drawCircle(w * 0.5f, h * 0.46f, w * 0.34f, p)
                c.drawCircle(w * 0.5f, h * 0.46f, w * 0.18f, p)
                p.style = Paint.Style.FILL; p.alpha = 255
            }
            10, 33 -> { // Silky multi-radial depth glow
                p.shader = LinearGradient(0f, 0f, w, h, bg, a1, Shader.TileMode.CLAMP)
                c.drawRect(0f, 0f, w, h, p)
                p.shader = RadialGradient(w * 0.25f, h * 0.32f, w * 0.85f, a2, Color.TRANSPARENT, Shader.TileMode.CLAMP)
                p.alpha = 165; c.drawRect(0f, 0f, w, h, p)
                p.shader = RadialGradient(w * 0.82f, h * 0.72f, w * 0.75f, a1, Color.TRANSPARENT, Shader.TileMode.CLAMP)
                p.alpha = 180; c.drawRect(0f, 0f, w, h, p)
                p.shader = null; p.alpha = 255
            }
            11, 31 -> { // Aurora sweeping ribbons
                p.shader = LinearGradient(0f, 0f, 0f, h, bg, Color.BLACK, Shader.TileMode.CLAMP)
                c.drawRect(0f, 0f, w, h, p)
                p.shader = RadialGradient(w * 0.5f, h * 0.30f, w * 0.9f, a1, Color.TRANSPARENT, Shader.TileMode.CLAMP)
                p.alpha = 195; c.drawRect(0f, 0f, w, h, p)
                p.shader = RadialGradient(w * 0.18f, h * 0.62f, w * 0.7f, a2, Color.TRANSPARENT, Shader.TileMode.CLAMP)
                p.alpha = 155; c.drawRect(0f, 0f, w, h, p)
                p.shader = null; p.alpha = 255
            }
            12 -> { // Layered horizon sunset glow
                p.shader = LinearGradient(0f, 0f, 0f, h * 0.72f, bg, a1, Shader.TileMode.CLAMP)
                c.drawRect(0f, 0f, w, h, p)
                p.shader = RadialGradient(w * 0.5f, h * 0.64f, w * 0.62f, a2, Color.TRANSPARENT, Shader.TileMode.CLAMP)
                c.drawRect(0f, 0f, w, h, p)
                p.shader = null
                p.color = bg; p.alpha = 220
                val ridge = Path().apply {
                    moveTo(0f, h * 0.74f); lineTo(w * 0.32f, h * 0.66f); lineTo(w * 0.68f, h * 0.72f); lineTo(w, h * 0.63f); lineTo(w, h); lineTo(0f, h); close()
                }
                c.drawPath(ridge, p); p.alpha = 255
            }
            13 -> { // Misty layered ridge lines
                p.shader = LinearGradient(0f, 0f, 0f, h, bg, a1, Shader.TileMode.CLAMP)
                c.drawRect(0f, 0f, w, h, p); p.shader = null
                for (layer in 0..3) {
                    val baseY = h * (0.50f + layer * 0.11f)
                    val path = Path().apply {
                        moveTo(0f, baseY)
                        for (x in 0..20) {
                            val fx = x / 20f
                            val y = baseY + sin(fx * PI * 2.2 + layer * 1.3).toFloat() * h * 0.035f
                            lineTo(fx * w, y)
                        }
                        lineTo(w, h); lineTo(0f, h); close()
                    }
                    p.color = if (layer % 2 == 0) a2 else bg
                    p.alpha = 55 + layer * 42
                    c.drawPath(path, p)
                }
                p.alpha = 255
            }
            20 -> { // AMOLED glowing halo ring
                p.style = Paint.Style.STROKE; p.strokeWidth = w * 0.018f
                p.color = a2; p.alpha = 180
                c.drawCircle(w * 0.5f, h * 0.5f, min(w, h) * 0.34f, p)
                p.style = Paint.Style.FILL
                p.shader = RadialGradient(w * 0.5f, h * 0.5f, w * 0.52f, a1, Color.TRANSPARENT, Shader.TileMode.CLAMP)
                p.alpha = 140; c.drawRect(0f, 0f, w, h, p)
                p.shader = null; p.alpha = 255
            }
            21 -> { // AMOLED sleek bottom wave
                p.color = a1; p.alpha = 255
                val wave = Path().apply {
                    moveTo(0f, h * 0.72f)
                    cubicTo(w * 0.28f, h * 0.62f, w * 0.70f, h * 0.80f, w, h * 0.66f)
                    lineTo(w, h); lineTo(0f, h); close()
                }
                c.drawPath(wave, p)
                p.color = a2; p.alpha = 120
                c.drawCircle(w * 0.5f, h * 0.34f, w * 0.14f, p)
                p.alpha = 255
            }
            else -> { // AMOLED hairline grid + accent dot
                p.color = a1; p.alpha = 110; p.strokeWidth = 2f
                val step = w / 10f
                for (i in 1..9) c.drawLine(i * step, 0f, i * step, h, p)
                var y = step
                while (y < h) { c.drawLine(0f, y, w, y, p); y += step }
                p.color = a2; p.alpha = 210
                c.drawCircle(w * 0.5f, h * 0.5f, w * 0.08f, p)
                p.alpha = 255
            }
        }
        return bmp
    }
}
