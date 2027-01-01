package com.pulsem3.widgets.studio300

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object M3WidgetRenderer300 {

    fun render(spec: M3WidgetSpec, data: LiveReading, widthPx: Int, heightPx: Int): Bitmap {
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val bg = Color.parseColor(spec.bgHex)
        val blob = Color.parseColor(spec.blobHex)
        val fg = Color.parseColor(spec.fgHex)
        val dim = Color.parseColor(spec.dimHex)
        val accent = Color.parseColor(spec.accentHex)

        val clipPath = buildShapePath(spec.shape, widthPx.toFloat(), heightPx.toFloat())
        c.save()
        c.clipPath(clipPath)

        // Pure flat 2D base + soft flat tonal circles (zero blur / zero shadows / zero 3D)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = bg }
        c.drawRect(0f, 0f, widthPx.toFloat(), heightPx.toFloat(), p)

        p.color = blob
        c.drawCircle(widthPx * 0.82f, heightPx * 0.16f, min(widthPx, heightPx) * 0.34f, p)
        c.drawCircle(widthPx * 0.18f, heightPx * 0.90f, min(widthPx, heightPx) * 0.28f, p)

        val pad = min(widthPx, heightPx) * 0.10f

        // Top badge circle
        val badgeR = min(widthPx, heightPx) * 0.085f
        val bx = pad + badgeR
        val by = pad + badgeR
        p.color = accent
        c.drawCircle(bx, by, badgeR, p)

        // Simple crisp geometric glyph inside badge
        p.color = if (spec.isDark) bg else Color.WHITE
        val innerR = badgeR * 0.42f
        c.drawCircle(bx, by, innerR, p)

        // Title + subtitle tag
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fg
            textSize = min(widthPx, heightPx) * 0.052f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            alpha = 220
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dim
            textSize = min(widthPx, heightPx) * 0.044f
        }
        c.drawText(data.title.take(14), bx + badgeR + pad * 0.45f, by - 2f, titlePaint)
        c.drawText("Material 3", bx + badgeR + pad * 0.45f, by + titlePaint.textSize * 0.95f, subPaint)

        // Hero live reading
        val heroPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fg
            textSize = min(widthPx, heightPx) * (if (spec.aspect == "wide") 0.22f else 0.17f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val heroY = if (spec.aspect == "tall") heightPx * 0.42f else heightPx * 0.56f
        c.drawText(data.primary.take(12), pad, heroY, heroPaint)

        val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dim
            textSize = min(widthPx, heightPx) * 0.058f
        }
        c.drawText(data.secondary.take(24), pad, heroY + secPaint.textSize * 1.45f, secPaint)

        // Bottom flat 2D indicator matching the exact variant style
        when (spec.indicator) {
            "gauge" -> {
                val cx = widthPx / 2f
                val cy = heightPx * 0.72f
                val gr = min(widthPx, heightPx) * 0.15f
                val sw = gr * 0.22f
                val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = sw
                    strokeCap = Paint.Cap.ROUND
                    color = Color.argb(60, Color.red(accent), Color.green(accent), Color.blue(accent))
                }
                val oval = RectF(cx - gr, cy - gr, cx + gr, cy + gr)
                c.drawOval(oval, arcPaint)
                arcPaint.color = accent
                c.drawArc(oval, -90f, 360f * data.progress.coerceIn(0.05f, 1f), false, arcPaint)
                val pctPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = fg
                    textAlign = Paint.Align.CENTER
                    textSize = gr * 0.55f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                c.drawText("${(data.progress * 100).toInt()}%", cx, cy + pctPaint.textSize * 0.35f, pctPaint)
            }
            "dots" -> {
                val y = heightPx - pad * 1.15f
                val count = 6
                val step = (widthPx - pad * 2f) / (count - 1)
                for (i in 0 until count) {
                    val active = i <= (data.progress * count).toInt()
                    p.color = if (active) accent else Color.argb(70, Color.red(accent), Color.green(accent), Color.blue(accent))
                    c.drawCircle(pad + i * step, y, min(widthPx, heightPx) * 0.022f, p)
                }
            }
            "bars" -> {
                val count = 7
                val gap = widthPx * 0.03f
                val bw = ((widthPx - pad * 2f) - gap * (count - 1)) / count
                val baseY = heightPx - pad * 0.85f
                for (i in 0 until count) {
                    val bh = min(widthPx, heightPx) * (0.04f + 0.08f * ((i * 3 + 2) % 5) / 4f)
                    val active = i <= (data.progress * count).toInt()
                    p.color = if (active) accent else Color.argb(65, Color.red(accent), Color.green(accent), Color.blue(accent))
                    c.drawRoundRect(
                        RectF(pad + i * (bw + gap), baseY - bh, pad + i * (bw + gap) + bw, baseY),
                        bw * 0.35f, bw * 0.35f, p
                    )
                }
            }
            "equalizer" -> {
                val count = 16
                val span = widthPx - pad * 2f
                val step = span / count
                val midY = heightPx - pad * 1.15f
                for (i in 0 until count) {
                    val h = min(widthPx, heightPx) * (0.025f + 0.065f * absWave(i))
                    p.color = if (i < (data.progress * count).toInt()) accent else Color.argb(70, Color.red(accent), Color.green(accent), Color.blue(accent))
                    c.drawRoundRect(RectF(pad + i * step, midY - h, pad + i * step + step * 0.52f, midY + h), 8f, 8f, p)
                }
            }
            else -> {
                // "bar" or "line"
                val bh = if (spec.indicator == "line") min(widthPx, heightPx) * 0.022f else min(widthPx, heightPx) * 0.042f
                val y = heightPx - pad * 1.25f
                val track = RectF(pad, y, widthPx - pad, y + bh)
                p.color = Color.argb(65, Color.red(accent), Color.green(accent), Color.blue(accent))
                c.drawRoundRect(track, bh / 2f, bh / 2f, p)
                val fillW = (widthPx - pad * 2f) * data.progress.coerceIn(0.08f, 1f)
                p.color = accent
                c.drawRoundRect(RectF(pad, y, pad + fillW, y + bh), bh / 2f, bh / 2f, p)
            }
        }

        c.restore()
        return bmp
    }

    private fun absWave(i: Int): Float = ((sin(i * 1.15) + 1.0) / 2.0).toFloat()

    private fun buildShapePath(shape: String, w: Float, h: Float): Path {
        val path = Path()
        when (shape) {
            "pill", "minimal_pill" -> path.addRoundRect(RectF(0f, 0f, w, h), min(w, h) * 0.5f, min(w, h) * 0.5f, Path.Direction.CW)
            "arch_circle" -> path.addRoundRect(
                RectF(0f, 0f, w, h),
                floatArrayOf(w * 0.5f, w * 0.5f, w * 0.5f, w * 0.5f, w * 0.16f, w * 0.16f, w * 0.16f, w * 0.16f),
                Path.Direction.CW
            )
            "scallop" -> {
                val cx = w / 2f
                val cy = h / 2f
                val baseR = min(w, h) * 0.455f
                val amp = min(w, h) * 0.04f
                val lobes = 10
                val steps = 120
                for (i in 0..steps) {
                    val a = (2.0 * PI * i) / steps
                    val r = baseR + amp * cos(lobes * a).toFloat()
                    val x = cx + r * cos(a).toFloat()
                    val y = cy + r * sin(a).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
            }
            else -> {
                val rad = min(w, h) * 0.22f
                path.addRoundRect(RectF(0f, 0f, w, h), rad, rad, Path.Direction.CW)
            }
        }
        return path
    }
}
