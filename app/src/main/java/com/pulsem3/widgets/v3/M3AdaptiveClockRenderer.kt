package com.pulsem3.widgets.v3

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import java.util.Calendar
import kotlin.math.min

/**
 * Native offline Canvas renderer for all 28 adaptive digital clocks.
 * Produces crisp bitmaps for both the in-app Clocks tab and real home-screen AppWidgets.
 */
object M3AdaptiveClockRenderer {

    private fun shiftHue(color: Int, degrees: Float): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        hsv[0] = (hsv[0] + degrees + 360f) % 360f
        hsv[1] = hsv[1].coerceAtLeast(0.35f)
        hsv[2] = hsv[2].coerceAtLeast(0.82f)
        return Color.HSVToColor(hsv)
    }

    private fun resolveColors(context: Context, spec: M3AdaptiveClocks.ClockSpec, index: Int, useMaterialYou: Boolean): Pair<Int, Int> {
        val base = if (useMaterialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                context.getColor(android.R.color.system_accent1_200)
            } catch (_: Throwable) {
                Color.parseColor(spec.fallbackColorHex)
            }
        } else {
            Color.parseColor(spec.fallbackColorHex)
        }
        val hueOffset = ((index % 5) - 2) * 18f
        return Pair(shiftHue(base, hueOffset), shiftHue(base, hueOffset + 48f))
    }

    private fun styleFor(id: String): Triple<Typeface, Float, Float> {
        // Returns (typeface, textScaleX, letterSpacing)
        return when (id) {
            "orbit" -> Triple(Typeface.create("sans-serif-black", Typeface.BOLD), 1.18f, 0.06f)
            "poster" -> Triple(Typeface.create("sans-serif-condensed", Typeface.BOLD), 0.88f, 0.02f)
            "terminal" -> Triple(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD), 0.92f, 0.04f)
            "amber_lcd" -> Triple(Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL), 1.0f, 0.05f)
            "editorial" -> Triple(Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC), 1.0f, 0.0f)
            "neon_tube" -> Triple(Typeface.create("sans-serif-thin", Typeface.NORMAL), 1.1f, 0.08f)
            "synthwave" -> Triple(Typeface.create("sans-serif-medium", Typeface.BOLD_ITALIC), 1.14f, 0.04f)
            "blueprint" -> Triple(Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL), 1.05f, 0.12f)
            "block" -> Triple(Typeface.create("sans-serif-black", Typeface.BOLD), 1.24f, 0.02f)
            "script" -> Triple(Typeface.create("cursive", Typeface.BOLD), 1.02f, 0.0f)
            "arcade" -> Triple(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD), 1.12f, 0.06f)
            "cockpit" -> Triple(Typeface.create("sans-serif-medium", Typeface.BOLD), 1.22f, 0.08f)
            "starfield" -> Triple(Typeface.create("sans-serif-light", Typeface.NORMAL), 1.05f, 0.10f)
            "marquee" -> Triple(Typeface.create("sans-serif-black", Typeface.BOLD), 1.08f, 0.04f)
            "air" -> Triple(Typeface.create("sans-serif-light", Typeface.NORMAL), 1.0f, 0.05f)
            "impact" -> Triple(Typeface.create("sans-serif-condensed", Typeface.BOLD), 0.86f, 0.04f)
            "pixel" -> Triple(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD), 1.0f, 0.08f)
            "roman" -> Triple(Typeface.create(Typeface.SERIF, Typeface.BOLD), 1.06f, 0.06f)
            "nixie" -> Triple(Typeface.create("sans-serif-thin", Typeface.NORMAL), 0.96f, 0.06f)
            "dot_matrix" -> Triple(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD), 0.96f, 0.10f)
            "google_sans_bulky" -> Triple(Typeface.create("sans-serif-black", Typeface.BOLD), 1.04f, -0.02f)
            "google_sans_wide" -> Triple(Typeface.create("sans-serif-black", Typeface.BOLD), 1.32f, -0.01f)
            "m3_tall" -> Triple(Typeface.create("sans-serif-condensed", Typeface.BOLD), 0.62f, -0.01f)
            "m3_thin" -> Triple(Typeface.create("sans-serif-thin", Typeface.NORMAL), 1.0f, 0.01f)
            "m3_roboto_flex" -> Triple(Typeface.create("sans-serif-black", Typeface.BOLD), 1.28f, -0.02f)
            "samsung_stacked" -> Triple(Typeface.create("sans-serif-medium", Typeface.BOLD), 0.98f, 0.0f)
            "samsung_thin" -> Triple(Typeface.create("sans-serif-thin", Typeface.NORMAL), 0.96f, 0.02f)
            "samsung_sharp" -> Triple(Typeface.create("sans-serif-black", Typeface.BOLD), 1.0f, 0.01f)
            else -> Triple(Typeface.create("sans-serif-medium", Typeface.BOLD), 1.0f, 0.0f)
        }
    }

    fun render(
        context: Context,
        clockId: String,
        wPx: Int = 720,
        hPx: Int = 340,
        useMaterialYou: Boolean = true,
        hourOverride: Int? = null,
        minOverride: Int? = null
    ): Bitmap {
        val safeW = wPx.coerceAtLeast(180)
        val safeH = hPx.coerceAtLeast(100)
        val bmp = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val idx = M3AdaptiveClocks.ALL.indexOfFirst { it.id == clockId }.coerceAtLeast(0)
        val spec = M3AdaptiveClocks.ALL[idx]

        val cal = Calendar.getInstance()
        val hh = String.format("%02d", hourOverride ?: cal.get(Calendar.HOUR_OF_DAY))
        val mm = String.format("%02d", minOverride ?: cal.get(Calendar.MINUTE))
        val lines = if (spec.stacked) listOf(hh, mm) else listOf("$hh:$mm")

        val (tf, sx, ls) = styleFor(spec.id)
        val (c1, c2) = resolveColors(context, spec, idx, useMaterialYou)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textScaleX = sx
            letterSpacing = ls
            textAlign = Paint.Align.CENTER
            textSize = 200f
        }

        // Measure and fit cleanly inside widget bounds
        val bounds = Rect()
        val maxLineW = lines.maxOf { line ->
            paint.getTextBounds(line, 0, line.length, bounds)
            paint.measureText(line)
        }.coerceAtLeast(1f)
        val singleH = bounds.height().coerceAtLeast(1)
        val totalH = if (lines.size == 2) singleH * 2.14f else singleH.toFloat()

        val fitW = (safeW * 0.88f) / maxLineW
        val fitH = (safeH * 0.84f) / totalH
        paint.textSize = (200f * min(fitW, fitH)).coerceIn(32f, safeH * 0.9f)

        val fm = paint.fontMetrics
        val lineH = (fm.descent - fm.ascent) * 0.84f
        val startY = if (lines.size == 2) {
            safeH / 2f - lineH * 0.5f - (fm.ascent + fm.descent) / 2f
        } else {
            safeH / 2f - (fm.ascent + fm.descent) / 2f
        }

        val cx = safeW / 2f
        val grad = LinearGradient(
            0f, safeH * 0.1f, safeW.toFloat(), safeH * 0.9f,
            intArrayOf(c1, c2), null, Shader.TileMode.CLAMP
        )

        // Optional glow / hard offset shadow per clock style
        when (spec.id) {
            "orbit", "terminal", "neon_tube", "nixie", "starfield" -> {
                val glowPaint = Paint(paint).apply {
                    shader = null
                    color = c1
                    alpha = 180
                    setShadowLayer(safeH * 0.08f, 0f, 0f, c1)
                }
                lines.forEachIndexed { i, line ->
                    canvas.drawText(line, cx, startY + i * lineH, glowPaint)
                }
            }
            "synthwave", "arcade" -> {
                val shadowPaint = Paint(paint).apply {
                    shader = null
                    color = if (spec.id == "synthwave") Color.parseColor("#00B8D9") else Color.parseColor("#1D3557")
                }
                val off = (safeH * 0.025f).coerceAtLeast(4f)
                lines.forEachIndexed { i, line ->
                    canvas.drawText(line, cx + off, startY + i * lineH + off, shadowPaint)
                }
            }
        }

        paint.shader = grad
        lines.forEachIndexed { i, line ->
            canvas.drawText(line, cx, startY + i * lineH, paint)
        }

        return bmp
    }
}
