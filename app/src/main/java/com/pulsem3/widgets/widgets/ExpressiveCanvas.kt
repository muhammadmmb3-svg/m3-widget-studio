package com.pulsem3.widgets.widgets

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure Android Canvas renderers for Material 3 Expressive widget visuals
 * (scalloped analog clock, battery progress ring, dot-matrix date card).
 */
object ExpressiveCanvas {

    /** 12-lobe organic scalloped cookie/flower analog clock (Google Clock Expressive style). */
    fun drawScallopClock(
        bgColor: Int,
        hourHandColor: Int,
        minuteHandColor: Int,
        accentDotColor: Int,
        textColor: Int,
        sizePx: Int = 512
    ): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val baseR = sizePx * 0.42f
        val amp = sizePx * 0.042f
        val lobes = 12

        val path = Path()
        val steps = 240
        for (i in 0..steps) {
            val angle = (2.0 * PI * i) / steps
            val r = baseR + amp * cos(lobes * angle).toFloat()
            val x = cx + r * cos(angle).toFloat()
            val y = cy + r * sin(angle).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = bgColor
        paint.style = Paint.Style.FILL
        canvas.drawPath(path, paint)

        // Subtle curved/side date label ("Thu 31")
        val dateText = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE d", Locale.getDefault()))
        paint.color = textColor
        paint.alpha = 210
        paint.textSize = sizePx * 0.078f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        canvas.save()
        canvas.rotate(-90f, cx, cy)
        canvas.drawText(dateText, cx, cy - baseR * 0.68f, paint)
        canvas.restore()

        val now = LocalTime.now()
        val hourAngle = ((now.hour % 12) + now.minute / 60f) * 30f - 90f
        val minAngle = (now.minute + now.second / 60f) * 6f - 90f
        val secAngle = now.second * 6f - 90f

        paint.alpha = 255
        paint.strokeCap = Paint.Cap.ROUND
        paint.style = Paint.Style.STROKE

        // Hour hand
        val hrLen = baseR * 0.46f
        paint.color = hourHandColor
        paint.strokeWidth = sizePx * 0.075f
        val hrRad = Math.toRadians(hourAngle.toDouble())
        canvas.drawLine(
            cx, cy,
            cx + (hrLen * cos(hrRad)).toFloat(),
            cy + (hrLen * sin(hrRad)).toFloat(),
            paint
        )

        // Minute hand
        val minLen = baseR * 0.66f
        paint.color = minuteHandColor
        paint.strokeWidth = sizePx * 0.056f
        val minRad = Math.toRadians(minAngle.toDouble())
        canvas.drawLine(
            cx, cy,
            cx + (minLen * cos(minRad)).toFloat(),
            cy + (minLen * sin(minRad)).toFloat(),
            paint
        )

        // Accent dot near second hand position
        val dotR = baseR * 0.72f
        val secRad = Math.toRadians(secAngle.toDouble())
        paint.style = Paint.Style.FILL
        paint.color = accentDotColor
        canvas.drawCircle(
            cx + (dotR * cos(secRad)).toFloat(),
            cy + (dotR * sin(secRad)).toFloat(),
            sizePx * 0.044f,
            paint
        )

        return bmp
    }

    /** Thick circular Material 3 Expressive battery ring with inner dark core & optional charging bolt. */
    fun drawBatteryRing(
        percent: Int,
        isCharging: Boolean,
        ringColor: Int,
        trackColor: Int,
        coreColor: Int,
        textColor: Int,
        sizePx: Int = 512
    ): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val clamped = percent.coerceIn(0, 100)
        val stroke = sizePx * 0.145f
        val radius = sizePx * 0.39f
        val rect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Inner solid core
        paint.style = Paint.Style.FILL
        paint.color = coreColor
        canvas.drawCircle(cx, cy, radius - stroke * 0.45f, paint)

        // Track ring
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = stroke
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = trackColor
        canvas.drawArc(rect, 0f, 360f, false, paint)

        // Active sweep ring
        val sweep = (clamped / 100f) * 360f
        if (sweep > 0f) {
            paint.color = ringColor
            canvas.drawArc(rect, -90f, sweep, false, paint)
        }

        // Percentage label
        paint.style = Paint.Style.FILL
        paint.color = textColor
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = sizePx * 0.175f
        val labelY = if (isCharging) cy + sizePx * 0.12f else cy + sizePx * 0.065f
        canvas.drawText("$clamped%", cx, labelY, paint)

        // Charging bolt above text
        if (isCharging) {
            paint.color = ringColor
            val bx = cx
            val by = cy - sizePx * 0.12f
            val s = sizePx * 0.065f
            val bolt = Path().apply {
                moveTo(bx + s * 0.2f, by - s * 1.15f)
                lineTo(bx - s * 0.65f, by + s * 0.1f)
                lineTo(bx + s * 0.05f, by + s * 0.1f)
                lineTo(bx - s * 0.2f, by + s * 1.15f)
                lineTo(bx + s * 0.65f, by - s * 0.1f)
                lineTo(bx - s * 0.05f, by - s * 0.1f)
                close()
            }
            canvas.drawPath(bolt, paint)
        }

        return bmp
    }

    /** Crisp dot-matrix rounded-square calendar card (inspired by Nothing / M3 Expressive). */
    fun drawDotMatrixDate(
        bgColor: Int,
        dotColor: Int,
        labelColor: Int,
        sizePx: Int = 512
    ): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val pad = sizePx * 0.03f
        val corner = sizePx * 0.20f

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.style = Paint.Style.FILL
        paint.color = bgColor
        canvas.drawRoundRect(RectF(pad, pad, sizePx - pad, sizePx - pad), corner, corner, paint)

        val today = LocalDate.now()
        val month = today.format(DateTimeFormatter.ofPattern("MMMM", Locale.getDefault())).uppercase(Locale.getDefault())
        val dayStr = today.dayOfMonth.toString().padStart(2, '0')
        val weekday = today.format(DateTimeFormatter.ofPattern("EEEE", Locale.getDefault())).uppercase(Locale.getDefault())

        paint.color = labelColor
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = sizePx * 0.095f
        canvas.drawText(month, sizePx / 2f, sizePx * 0.24f, paint)
        canvas.drawText(weekday, sizePx / 2f, sizePx * 0.84f, paint)

        // Draw 5x7 dot-matrix digits centered
        val glyphs = mapOf(
            '0' to arrayOf("01110", "10001", "10011", "10101", "11001", "10001", "01110"),
            '1' to arrayOf("00100", "01100", "00100", "00100", "00100", "00100", "01110"),
            '2' to arrayOf("01110", "10001", "00001", "00110", "01000", "10000", "11111"),
            '3' to arrayOf("11110", "00001", "00001", "01110", "00001", "00001", "11110"),
            '4' to arrayOf("00010", "00110", "01010", "10010", "11111", "00010", "00010"),
            '5' to arrayOf("11111", "10000", "11110", "00001", "00001", "10001", "01110"),
            '6' to arrayOf("01110", "10000", "10000", "11110", "10001", "10001", "01110"),
            '7' to arrayOf("11111", "00001", "00010", "00100", "01000", "01000", "01000"),
            '8' to arrayOf("01110", "10001", "10001", "01110", "10001", "10001", "01110"),
            '9' to arrayOf("01110", "10001", "10001", "01111", "00001", "00010", "01100")
        )

        val dotStep = sizePx * 0.048f
        val dotR = dotStep * 0.36f
        val digitW = 5 * dotStep
        val gap = dotStep * 1.1f
        val totalW = digitW * 2 + gap
        val startX = (sizePx - totalW) / 2f + dotStep / 2f
        val startY = sizePx * 0.355f

        paint.color = dotColor
        dayStr.forEachIndexed { idx, ch ->
            val grid = glyphs[ch] ?: return@forEachIndexed
            val ox = startX + idx * (digitW + gap)
            grid.forEachIndexed { r, row ->
                row.forEachIndexed { c, bit ->
                    if (bit == '1') {
                        canvas.drawCircle(ox + c * dotStep, startY + r * dotStep, dotR, paint)
                    } else {
                        paint.alpha = 32
                        canvas.drawCircle(ox + c * dotStep, startY + r * dotStep, dotR * 0.72f, paint)
                        paint.alpha = 255
                    }
                }
            }
        }

        return bmp
    }

    /** Crisp weather sun+cloud icon for Weather widgets. */
    fun drawWeatherPillIcon(
        sunColor: Int = Color.parseColor("#FBC02D"),
        cloudColor: Int = Color.parseColor("#FFFFFF"),
        sizePx: Int = 256
    ): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.style = Paint.Style.FILL

        // Sun circle with scalloped feel
        paint.color = sunColor
        canvas.drawCircle(sizePx * 0.42f, sizePx * 0.40f, sizePx * 0.25f, paint)

        // Soft cloud pill overlapping bottom-right
        paint.color = cloudColor
        val cloudRect = RectF(sizePx * 0.30f, sizePx * 0.50f, sizePx * 0.88f, sizePx * 0.78f)
        canvas.drawRoundRect(cloudRect, sizePx * 0.14f, sizePx * 0.14f, paint)
        canvas.drawCircle(sizePx * 0.52f, sizePx * 0.50f, sizePx * 0.14f, paint)
        canvas.drawCircle(sizePx * 0.70f, sizePx * 0.53f, sizePx * 0.12f, paint)

        return bmp
    }
}
