package com.pulsem3.widgets.widgets

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Live, Material-You adaptive Canvas renderers for M3 FOR GALAXY v5.0.0.
 * Zero static mockups — every clock hand, number, ring, and weather stat is 100% real.
 */
object ExpressiveCanvas {

    private fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))

    private fun drawCardBackdrop(
        canvas: Canvas,
        sizePx: Int,
        cardBgColor: Int,
        glowColor: Int,
        cornerRadiusFrac: Float = 0.22f
    ) {
        val pad = sizePx * 0.015f
        val rect = RectF(pad, pad, sizePx - pad, sizePx - pad)
        val corner = sizePx * cornerRadiusFrac
        val cardPath = Path().apply { addRoundRect(rect, corner, corner, Path.Direction.CW) }

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.style = Paint.Style.FILL
        paint.color = cardBgColor
        canvas.drawPath(cardPath, paint)

        // Subtle Material You corner tonal glow
        canvas.save()
        canvas.clipPath(cardPath)
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                sizePx * 0.85f, sizePx * 0.14f, sizePx * 0.55f,
                withAlpha(glowColor, 90),
                withAlpha(glowColor, 0),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(sizePx * 0.85f, sizePx * 0.14f, sizePx * 0.55f, glow)
        canvas.restore()
    }

    /** Flagship Scallop Analog Clock matching 001-analog-clock style — 100% LIVE time & adaptive! */
    fun drawScallopClock(
        bgColor: Int,
        hourHandColor: Int,
        minuteHandColor: Int,
        accentDotColor: Int,
        textColor: Int,
        sizePx: Int = 512,
        dialColor: Int = Color.argb(40, 255, 255, 255),
        showDigitalHeader: Boolean = true,
        use24Hour: Boolean = false
    ): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val cx = sizePx / 2f
        val cy = if (showDigitalHeader) sizePx * 0.55f else sizePx * 0.50f

        drawCardBackdrop(canvas, sizePx, bgColor, accentDotColor, 0.24f)

        val now = LocalTime.now()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Live digital time header above dial (e.g. "7:41")
        if (showDigitalHeader) {
            val pattern = if (use24Hour) "HH:mm" else "h:mm"
            val liveText = now.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
            paint.color = textColor
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = sizePx * 0.105f
            canvas.drawText(liveText, cx, sizePx * 0.155f, paint)
        }

        // 12-lobe organic scalloped dial
        val baseR = if (showDigitalHeader) sizePx * 0.34f else sizePx * 0.39f
        val amp = sizePx * 0.030f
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
        paint.style = Paint.Style.FILL
        paint.color = dialColor
        canvas.drawPath(path, paint)

        // 12 hour index dots (brighter on 12, 3, 6, 9)
        for (h in 0 until 12) {
            val a = Math.toRadians((h * 30 - 90).toDouble())
            val dr = baseR * 0.80f
            val isMajor = (h % 3 == 0)
            paint.color = if (isMajor) accentDotColor else withAlpha(textColor, 145)
            canvas.drawCircle(
                cx + (dr * cos(a)).toFloat(),
                cy + (dr * sin(a)).toFloat(),
                if (isMajor) sizePx * 0.020f else sizePx * 0.011f,
                paint
            )
        }

        // Live Hour & Minute Hands
        val hourAngle = ((now.hour % 12) + now.minute / 60f) * 30f - 90f
        val minAngle = (now.minute + now.second / 60f) * 6f - 90f

        paint.strokeCap = Paint.Cap.ROUND
        paint.style = Paint.Style.STROKE

        val hrLen = baseR * 0.44f
        paint.color = hourHandColor
        paint.strokeWidth = sizePx * 0.052f
        val hrRad = Math.toRadians(hourAngle.toDouble())
        canvas.drawLine(cx, cy, cx + (hrLen * cos(hrRad)).toFloat(), cy + (hrLen * sin(hrRad)).toFloat(), paint)

        val minLen = baseR * 0.64f
        paint.color = minuteHandColor
        paint.strokeWidth = sizePx * 0.036f
        val minRad = Math.toRadians(minAngle.toDouble())
        canvas.drawLine(cx, cy, cx + (minLen * cos(minRad)).toFloat(), cy + (minLen * sin(minRad)).toFloat(), paint)

        // Crisp center pin
        paint.style = Paint.Style.FILL
        paint.color = accentDotColor
        canvas.drawCircle(cx, cy, sizePx * 0.040f, paint)

        return bmp
    }

    /** Flagship Battery Ring Card matching 006-battery style — 100% LIVE battery & adaptive! */
    fun drawBatteryRing(
        percent: Int,
        isCharging: Boolean,
        ringColor: Int,
        trackColor: Int,
        coreColor: Int,
        textColor: Int,
        sizePx: Int = 512,
        subtitle: String? = null,
        pillLeft: String = "Phone",
        pillRight: String = "Live"
    ): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val cx = sizePx / 2f
        val cy = sizePx * 0.50f
        val clamped = percent.coerceIn(0, 100)

        drawCardBackdrop(canvas, sizePx, coreColor, ringColor, 0.22f)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Header label + status dot
        paint.color = withAlpha(textColor, 185)
        paint.textAlign = Paint.Align.LEFT
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = sizePx * 0.058f
        canvas.drawText("BATTERY", sizePx * 0.085f, sizePx * 0.125f, paint)

        paint.color = if (isCharging) Color.parseColor("#6EE7B7") else ringColor
        canvas.drawCircle(sizePx * 0.885f, sizePx * 0.105f, sizePx * 0.032f, paint)

        // Thick circular progress ring
        val stroke = sizePx * 0.082f
        val radius = sizePx * 0.27f
        val rect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = stroke
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = withAlpha(trackColor, 120)
        canvas.drawArc(rect, 0f, 360f, false, paint)

        val sweep = (clamped / 100f) * 360f
        if (sweep > 0f) {
            paint.color = ringColor
            canvas.drawArc(rect, -90f, sweep, false, paint)
        }

        // Bold percentage text
        paint.style = Paint.Style.FILL
        paint.color = textColor
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = sizePx * 0.155f
        canvas.drawText("$clamped%", cx, cy + sizePx * 0.042f, paint)

        // Subtitle inside ring
        val sub = subtitle ?: if (isCharging) "Charging ⚡" else "On battery"
        paint.color = withAlpha(textColor, 175)
        paint.textSize = sizePx * 0.050f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText(sub, cx, cy + sizePx * 0.115f, paint)

        // Two sleek rounded bottom pill chips
        val pillYTop = sizePx * 0.825f
        val pillYBot = sizePx * 0.915f
        val pillBg = withAlpha(trackColor, 115)
        paint.color = pillBg
        canvas.drawRoundRect(RectF(sizePx * 0.14f, pillYTop, sizePx * 0.47f, pillYBot), sizePx * 0.05f, sizePx * 0.05f, paint)
        canvas.drawRoundRect(RectF(sizePx * 0.52f, pillYTop, sizePx * 0.86f, pillYBot), sizePx * 0.05f, sizePx * 0.05f, paint)

        paint.color = textColor
        paint.textSize = sizePx * 0.046f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(pillLeft, sizePx * 0.305f, pillYTop + (pillYBot - pillYTop) * 0.66f, paint)
        canvas.drawText(pillRight, sizePx * 0.69f, pillYTop + (pillYBot - pillYTop) * 0.66f, paint)

        return bmp
    }

    /** Crisp dot-matrix rounded-square calendar card — 100% live & adaptive! */
    fun drawDotMatrixDate(
        bgColor: Int,
        dotColor: Int,
        labelColor: Int,
        sizePx: Int = 512
    ): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawCardBackdrop(canvas, sizePx, bgColor, labelColor, 0.22f)

        val today = LocalDate.now()
        val month = today.format(DateTimeFormatter.ofPattern("MMMM", Locale.getDefault())).uppercase(Locale.getDefault())
        val dayStr = today.dayOfMonth.toString().padStart(2, '0')
        val weekday = today.format(DateTimeFormatter.ofPattern("EEEE", Locale.getDefault())).uppercase(Locale.getDefault())

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = labelColor
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = sizePx * 0.095f
        canvas.drawText(month, sizePx / 2f, sizePx * 0.23f, paint)
        canvas.drawText(weekday, sizePx / 2f, sizePx * 0.85f, paint)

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
        val dotR = dotStep * 0.37f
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

    /** Crisp Live Weather Expressive card — 100% live Open-Meteo & Material You adaptive! */
    fun drawExpressiveWeatherCard(
        city: String,
        tempText: String,
        condition: String,
        hiLo: String,
        humidity: String,
        bgColor: Int,
        accentColor: Int,
        textColor: Int,
        sizePx: Int = 512
    ): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawCardBackdrop(canvas, sizePx, bgColor, accentColor, 0.24f)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // City header
        paint.color = withAlpha(textColor, 200)
        paint.textAlign = Paint.Align.LEFT
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = sizePx * 0.068f
        canvas.drawText(city.uppercase(Locale.getDefault()), sizePx * 0.09f, sizePx * 0.145f, paint)

        // Sun + cloud badge on top right
        paint.color = Color.parseColor("#FBC02D")
        canvas.drawCircle(sizePx * 0.77f, sizePx * 0.24f, sizePx * 0.105f, paint)
        paint.color = withAlpha(Color.WHITE, 240)
        canvas.drawRoundRect(RectF(sizePx * 0.67f, sizePx * 0.28f, sizePx * 0.90f, sizePx * 0.37f), sizePx * 0.05f, sizePx * 0.05f, paint)

        // Big live temp
        paint.color = textColor
        paint.textSize = sizePx * 0.245f
        canvas.drawText(tempText, sizePx * 0.085f, sizePx * 0.56f, paint)

        // Condition text
        paint.color = accentColor
        paint.textSize = sizePx * 0.070f
        canvas.drawText(condition, sizePx * 0.09f, sizePx * 0.675f, paint)

        // Bottom pills
        paint.color = withAlpha(accentColor, 48)
        canvas.drawRoundRect(RectF(sizePx * 0.085f, sizePx * 0.77f, sizePx * 0.50f, sizePx * 0.89f), sizePx * 0.06f, sizePx * 0.06f, paint)
        canvas.drawRoundRect(RectF(sizePx * 0.535f, sizePx * 0.77f, sizePx * 0.915f, sizePx * 0.89f), sizePx * 0.06f, sizePx * 0.06f, paint)

        paint.color = textColor
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = sizePx * 0.050f
        canvas.drawText(hiLo, sizePx * 0.29f, sizePx * 0.848f, paint)
        canvas.drawText(humidity, sizePx * 0.725f, sizePx * 0.848f, paint)

        return bmp
    }
}
