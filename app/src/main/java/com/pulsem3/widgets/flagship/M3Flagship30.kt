package com.pulsem3.widgets.flagship

import android.app.ActivityManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.media.AudioManager
import android.provider.AlarmClock
import android.view.KeyEvent
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.pulsem3.widgets.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

data class M3Palette(
    val surf: Int,
    val surf2: Int,
    val acc1: Int,
    val acc2: Int,
    val acc3: Int,
    val acc4: Int,
    val txt: Int,
    val dark: Int
)

object M3FlagshipRenderer {
    fun palette(context: Context): M3Palette {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            M3Palette(
                surf = ContextCompat.getColor(context, android.R.color.system_neutral1_800),
                surf2 = ContextCompat.getColor(context, android.R.color.system_neutral1_700),
                acc1 = ContextCompat.getColor(context, android.R.color.system_accent1_200),
                acc2 = ContextCompat.getColor(context, android.R.color.system_accent3_200),
                acc3 = ContextCompat.getColor(context, android.R.color.system_accent1_500),
                acc4 = ContextCompat.getColor(context, android.R.color.system_accent3_300),
                txt = ContextCompat.getColor(context, android.R.color.system_neutral1_100),
                dark = ContextCompat.getColor(context, android.R.color.system_neutral1_900)
            )
        } else {
            M3Palette(
                surf = Color.parseColor("#25263C"),
                surf2 = Color.parseColor("#343654"),
                acc1 = Color.parseColor("#A8C7FA"),
                acc2 = Color.parseColor("#D0BCFF"),
                acc3 = Color.parseColor("#0B57D0"),
                acc4 = Color.parseColor("#FF8A65"),
                txt = Color.parseColor("#E8EAF6"),
                dark = Color.parseColor("#1A1B2E")
            )
        }
    }

    private fun scallopPath(cx: Float, cy: Float, rBase: Float, amp: Float, lobes: Int): Path {
        val p = Path()
        val steps = 160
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

    private fun hexPath(cx: Float, cy: Float, r: Float): Path {
        val p = Path()
        for (i in 0 until 6) {
            val a = PI / 6.0 + i * PI / 3.0
            val x = cx + r * cos(a).toFloat()
            val y = cy + r * sin(a).toFloat()
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        return p
    }

    private fun diamondPath(cx: Float, cy: Float, r: Float): Path = Path().apply {
        moveTo(cx, cy - r); lineTo(cx + r, cy); lineTo(cx, cy + r); lineTo(cx - r, cy); close()
    }

    private fun drawIcon(c: Canvas, name: String, cx: Float, cy: Float, r: Float, color: Int, strokeScale: Float = 0.22f) {
        val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = (r * strokeScale).coerceAtLeast(3f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val fp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.FILL
        }
        when (name) {
            "calc" -> {
                val o = r * 0.42f; val d = r * 0.24f
                // +
                c.drawLine(cx - o - d, cy - o, cx - o + d, cy - o, sp)
                c.drawLine(cx - o, cy - o - d, cx - o, cy - o + d, sp)
                // -
                c.drawLine(cx + o - d, cy - o, cx + o + d, cy - o, sp)
                // x
                c.drawLine(cx - o - d * 0.8f, cy + o - d * 0.8f, cx - o + d * 0.8f, cy + o + d * 0.8f, sp)
                c.drawLine(cx - o + d * 0.8f, cy + o - d * 0.8f, cx - o - d * 0.8f, cy + o + d * 0.8f, sp)
                // =
                c.drawLine(cx + o - d, cy + o - d * 0.42f, cx + o + d, cy + o - d * 0.42f, sp)
                c.drawLine(cx + o - d, cy + o + d * 0.42f, cx + o + d, cy + o + d * 0.42f, sp)
            }
            "camera" -> {
                c.drawRoundRect(RectF(cx - r * 0.82f, cy - r * 0.48f, cx + r * 0.82f, cy + r * 0.60f), r * 0.22f, r * 0.22f, fp)
                c.drawRoundRect(RectF(cx - r * 0.34f, cy - r * 0.72f, cx + r * 0.34f, cy - r * 0.34f), r * 0.14f, r * 0.14f, fp)
                c.drawCircle(cx, cy + r * 0.06f, r * 0.30f, sp.apply { this.color = Color.argb(0, 0, 0, 0) })
            }
            "play" -> {
                val p = Path().apply {
                    moveTo(cx - r * 0.34f, cy - r * 0.50f)
                    lineTo(cx - r * 0.34f, cy + r * 0.50f)
                    lineTo(cx + r * 0.52f, cy)
                    close()
                }
                c.drawPath(p, fp)
            }
            "pause" -> {
                c.drawRoundRect(RectF(cx - r * 0.42f, cy - r * 0.48f, cx - r * 0.14f, cy + r * 0.48f), r * 0.10f, r * 0.10f, fp)
                c.drawRoundRect(RectF(cx + r * 0.14f, cy - r * 0.48f, cx + r * 0.42f, cy + r * 0.48f), r * 0.10f, r * 0.10f, fp)
            }
            "prev" -> {
                c.drawRoundRect(RectF(cx - r * 0.52f, cy - r * 0.46f, cx - r * 0.32f, cy + r * 0.46f), r * 0.08f, r * 0.08f, fp)
                val p = Path().apply {
                    moveTo(cx + r * 0.46f, cy - r * 0.46f)
                    lineTo(cx + r * 0.46f, cy + r * 0.46f)
                    lineTo(cx - r * 0.24f, cy)
                    close()
                }
                c.drawPath(p, fp)
            }
            "next" -> {
                c.drawRoundRect(RectF(cx + r * 0.32f, cy - r * 0.46f, cx + r * 0.52f, cy + r * 0.46f), r * 0.08f, r * 0.08f, fp)
                val p = Path().apply {
                    moveTo(cx - r * 0.46f, cy - r * 0.46f)
                    lineTo(cx - r * 0.46f, cy + r * 0.46f)
                    lineTo(cx + r * 0.24f, cy)
                    close()
                }
                c.drawPath(p, fp)
            }
            "wifi" -> {
                val baseY = cy + r * 0.48f
                c.drawCircle(cx, baseY, r * 0.13f, fp)
                c.drawArc(RectF(cx - r * 0.38f, baseY - r * 0.42f, cx + r * 0.38f, baseY + r * 0.34f), 220f, 100f, false, sp)
                c.drawArc(RectF(cx - r * 0.72f, baseY - r * 0.78f, cx + r * 0.72f, baseY + r * 0.66f), 220f, 100f, false, sp)
                c.drawArc(RectF(cx - r * 1.04f, baseY - r * 1.12f, cx + r * 1.04f, baseY + r * 0.98f), 220f, 100f, false, sp)
            }
            "bt" -> {
                val p = Path().apply {
                    moveTo(cx - r * 0.36f, cy - r * 0.30f)
                    lineTo(cx + r * 0.36f, cy + r * 0.34f)
                    lineTo(cx, cy + r * 0.68f)
                    lineTo(cx, cy - r * 0.68f)
                    lineTo(cx + r * 0.36f, cy - r * 0.34f)
                    lineTo(cx - r * 0.36f, cy + r * 0.30f)
                }
                c.drawPath(p, sp)
            }
            "sun" -> {
                c.drawCircle(cx, cy, r * 0.32f, fp)
                for (i in 0 until 8) {
                    val a = i * PI / 4.0
                    c.drawLine(
                        cx + cos(a).toFloat() * r * 0.56f, cy + sin(a).toFloat() * r * 0.56f,
                        cx + cos(a).toFloat() * r * 0.80f, cy + sin(a).toFloat() * r * 0.80f, sp
                    )
                }
            }
            "bolt" -> {
                val p = Path().apply {
                    moveTo(cx + r * 0.14f, cy - r * 0.72f)
                    lineTo(cx - r * 0.44f, cy + r * 0.08f)
                    lineTo(cx + r * 0.02f, cy + r * 0.08f)
                    lineTo(cx - r * 0.16f, cy + r * 0.72f)
                    lineTo(cx + r * 0.44f, cy - r * 0.10f)
                    lineTo(cx - r * 0.02f, cy - r * 0.10f)
                    close()
                }
                c.drawPath(p, fp)
            }
            "mic" -> {
                c.drawRoundRect(RectF(cx - r * 0.24f, cy - r * 0.64f, cx + r * 0.24f, cy + r * 0.14f), r * 0.24f, r * 0.24f, fp)
                c.drawArc(RectF(cx - r * 0.48f, cy - r * 0.28f, cx + r * 0.48f, cy + r * 0.42f), 0f, 180f, false, sp)
                c.drawLine(cx, cy + r * 0.42f, cx, cy + r * 0.72f, sp)
            }
            "search" -> {
                c.drawCircle(cx - r * 0.12f, cy - r * 0.12f, r * 0.46f, sp)
                c.drawLine(cx + r * 0.22f, cy + r * 0.22f, cx + r * 0.62f, cy + r * 0.62f, sp)
            }
            "clock" -> {
                c.drawCircle(cx, cy, r * 0.62f, sp)
                c.drawLine(cx, cy, cx, cy - r * 0.34f, sp)
                c.drawLine(cx, cy, cx + r * 0.28f, cy + r * 0.12f, sp)
            }
            "music" -> {
                c.drawCircle(cx - r * 0.26f, cy + r * 0.34f, r * 0.22f, fp)
                c.drawCircle(cx + r * 0.32f, cy + r * 0.20f, r * 0.22f, fp)
                c.drawLine(cx - r * 0.08f, cy + r * 0.32f, cx - r * 0.08f, cy - r * 0.44f, sp)
                c.drawLine(cx + r * 0.50f, cy + r * 0.18f, cx + r * 0.50f, cy - r * 0.58f, sp)
                c.drawLine(cx - r * 0.08f, cy - r * 0.44f, cx + r * 0.50f, cy - r * 0.58f, sp)
            }
            "sliders" -> {
                listOf(-0.42f to 0.20f, 0f to -0.25f, 0.42f to 0.15f).forEach { (dy, kx) ->
                    val y = cy + r * dy
                    c.drawLine(cx - r * 0.62f, y, cx + r * 0.62f, y, sp)
                    c.drawCircle(cx + r * kx, y, r * 0.18f, fp)
                }
            }
        }
    }

    private fun drawCameraLens(c: Canvas, cx: Float, cy: Float, r: Float, bodyCol: Int, holeCol: Int) {
        val fp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bodyCol; style = Paint.Style.FILL }
        c.drawRoundRect(RectF(cx - r * 0.84f, cy - r * 0.46f, cx + r * 0.84f, cy + r * 0.62f), r * 0.22f, r * 0.22f, fp)
        c.drawRoundRect(RectF(cx - r * 0.32f, cy - r * 0.70f, cx + r * 0.32f, cy - r * 0.34f), r * 0.14f, r * 0.14f, fp)
        fp.color = holeCol
        c.drawCircle(cx, cy + r * 0.08f, r * 0.29f, fp)
    }


    private fun batteryPct(context: Context): Int {
        val bi = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val l = bi?.getIntExtra(BatteryManager.EXTRA_LEVEL, 88) ?: 88
        val s = bi?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        return (l * 100) / s.coerceAtLeast(1)
    }

    private fun freeStorageGb(): String {
        val st = StatFs(Environment.getDataDirectory().path)
        return String.format(Locale.US, "%.0f GB", st.availableBytes / (1024.0 * 1024.0 * 1024.0))
    }

    private fun freeRamGb(context: Context): String {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        return String.format(Locale.US, "%.1f", mi.availMem / (1024.0 * 1024.0 * 1024.0))
    }

    private fun counter(context: Context, key: String, def: Int): Int =
        context.getSharedPreferences("m3_flagship_prefs", Context.MODE_PRIVATE).getInt(key, def)

    fun bump(context: Context, key: String, maxV: Int = 12): Int {
        val sp = context.getSharedPreferences("m3_flagship_prefs", Context.MODE_PRIVATE)
        val n = (sp.getInt(key, 0) + 1) % (maxV + 1)
        sp.edit().putInt(key, n).apply()
        return n
    }

    fun render(context: Context, wid: Int, wPx: Int, hPx: Int): Bitmap {
        val bmp = Bitmap.createBitmap(wPx, hPx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val w = wPx.toFloat(); val h = hPx.toFloat()
        val pal = palette(context)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val t = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cal = Calendar.getInstance()
        val now = Date()
        val hh = SimpleDateFormat("hh", Locale.getDefault()).format(now)
        val mm = SimpleDateFormat("mm", Locale.getDefault()).format(now)
        val ampm = SimpleDateFormat("a", Locale.getDefault()).format(now).uppercase(Locale.getDefault())
        val dayNum = SimpleDateFormat("dd", Locale.getDefault()).format(now)
        val dow = SimpleDateFormat("EEE", Locale.getDefault()).format(now)
        val dateLong = SimpleDateFormat("EEE, MMM dd", Locale.getDefault()).format(now)
        val monthYr = SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(now).uppercase(Locale.getDefault())

        when (wid) {
            1 -> { // Split-Shape Geometric Clock (NO box!)
                t.color = pal.txt; t.textSize = h * 0.10f
                c.drawText(dateLong, w * 0.5f, h * 0.18f, t)
                val digits = (hh + mm).padEnd(4, '0')
                val cols = listOf(pal.acc1, pal.acc2, pal.acc1, pal.txt)
                val xs = listOf(0.18f, 0.39f, 0.60f, 0.81f)
                for (i in 0..3) {
                    val cx = w * xs[i]
                    p.color = if (i % 2 == 0) cols[i] else pal.surf2
                    c.drawRoundRect(RectF(cx - w * 0.085f, h * 0.28f, cx + w * 0.085f, h * 0.88f), h * 0.09f, h * 0.09f, p)
                    t.color = if (i % 2 == 0) pal.dark else cols[i]
                    t.textSize = h * 0.44f
                    c.drawText(digits[i].toString(), cx, h * 0.72f, t)
                }
            }
            2 -> { // Bento Date & Time Cluster
                val prev = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -1) }
                val next = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
                p.color = pal.surf
                c.drawRoundRect(RectF(w * 0.06f, h * 0.10f, w * 0.32f, h * 0.66f), w * 0.13f, w * 0.13f, p)
                c.drawRoundRect(RectF(w * 0.68f, h * 0.10f, w * 0.94f, h * 0.66f), w * 0.13f, w * 0.13f, p)
                p.color = pal.acc2
                c.drawCircle(w * 0.50f, h * 0.19f, w * 0.13f, p)
                p.color = pal.acc1
                c.drawRoundRect(RectF(w * 0.37f, h * 0.38f, w * 0.63f, h * 0.94f), w * 0.13f, w * 0.13f, p)
                p.color = pal.surf2
                c.drawCircle(w * 0.19f, h * 0.83f, w * 0.13f, p)
                c.drawCircle(w * 0.81f, h * 0.83f, w * 0.13f, p)

                t.color = pal.acc1; t.textSize = h * 0.13f
                c.drawText(SimpleDateFormat("dd", Locale.getDefault()).format(prev.time), w * 0.19f, h * 0.38f, t)
                c.drawText(SimpleDateFormat("dd", Locale.getDefault()).format(next.time), w * 0.81f, h * 0.38f, t)
                t.color = pal.txt; t.textSize = h * 0.07f
                c.drawText(SimpleDateFormat("EEE", Locale.getDefault()).format(prev.time), w * 0.19f, h * 0.52f, t)
                c.drawText(SimpleDateFormat("EEE", Locale.getDefault()).format(next.time), w * 0.81f, h * 0.52f, t)
                t.color = pal.dark; t.textSize = h * 0.075f
                c.drawText(ampm, w * 0.50f, h * 0.22f, t)
                t.textSize = h * 0.14f
                c.drawText(dayNum, w * 0.50f, h * 0.66f, t)
                t.textSize = h * 0.07f
                c.drawText(dow, w * 0.50f, h * 0.80f, t)
                t.color = pal.acc1; t.textSize = h * 0.095f
                c.drawText(hh, w * 0.19f, h * 0.86f, t)
                c.drawText(mm, w * 0.81f, h * 0.86f, t)
            }
            3 -> { // Stacked Duo Clock
                p.color = pal.surf; c.drawRoundRect(RectF(0f, 0f, w, h), w * 0.2f, w * 0.2f, p)
                p.color = pal.acc1; c.drawRoundRect(RectF(w * 0.12f, h * 0.12f, w * 0.88f, h * 0.47f), w * 0.12f, w * 0.12f, p)
                p.color = pal.surf2; c.drawRoundRect(RectF(w * 0.12f, h * 0.53f, w * 0.88f, h * 0.88f), w * 0.12f, w * 0.12f, p)
                t.textSize = h * 0.28f; t.color = pal.dark; c.drawText(hh, w * 0.5f, h * 0.40f, t)
                t.color = pal.acc2; c.drawText(mm, w * 0.5f, h * 0.80f, t)
            }
            4 -> { // Scallop Analog Dial
                p.color = pal.surf; c.drawPath(scallopPath(w / 2, h / 2, min(w, h) * 0.43f, min(w, h) * 0.045f, 12), p)
                for (i in 0 until 12) {
                    val a = i * PI / 6.0
                    p.color = if (i % 3 == 0) pal.acc2 else pal.surf2
                    c.drawCircle(w / 2 + cos(a).toFloat() * w * 0.32f, h / 2 + sin(a).toFloat() * h * 0.32f, if (i % 3 == 0) 9f else 5f, p)
                }
                val hAng = ((cal.get(Calendar.HOUR) + cal.get(Calendar.MINUTE) / 60f) * 30f - 90f) * PI / 180.0
                val mAng = (cal.get(Calendar.MINUTE) * 6f - 90f) * PI / 180.0
                p.style = Paint.Style.STROKE; p.strokeCap = Paint.Cap.ROUND
                p.color = pal.txt; p.strokeWidth = 22f
                c.drawLine(w / 2, h / 2, w / 2 + cos(hAng).toFloat() * w * 0.20f, h / 2 + sin(hAng).toFloat() * h * 0.20f, p)
                p.color = pal.acc1; p.strokeWidth = 14f
                c.drawLine(w / 2, h / 2, w / 2 + cos(mAng).toFloat() * w * 0.29f, h / 2 + sin(mAng).toFloat() * h * 0.29f, p)
                p.style = Paint.Style.FILL; p.color = pal.acc3; c.drawCircle(w / 2, h / 2, 18f, p)
            }
            5 -> { // Arch Window Clock
                p.color = pal.surf
                c.drawPath(Path().apply { addRoundRect(RectF(w * 0.12f, h * 0.05f, w * 0.88f, h * 0.95f), floatArrayOf(w * 0.38f, w * 0.38f, w * 0.38f, w * 0.38f, w * 0.10f, w * 0.10f, w * 0.10f, w * 0.10f), Path.Direction.CW) }, p)
                t.color = pal.acc1; t.textSize = w * 0.22f; c.drawText("$hh:$mm", w * 0.5f, h * 0.52f, t)
                p.color = pal.acc2; c.drawRoundRect(RectF(w * 0.28f, h * 0.62f, w * 0.72f, h * 0.67f), 12f, 12f, p)
                t.color = pal.txt; t.textSize = w * 0.07f; c.drawText("$dow • $monthYr", w * 0.5f, h * 0.78f, t)
            }
            6 -> { // Orbit Dual World Clock
                val utcFmt = SimpleDateFormat("HH:mm", Locale.getDefault()).apply { timeZone = TimeZone.getTimeZone("UTC") }
                val r = min(w, h) * 0.40f
                p.color = pal.surf; c.drawCircle(w * 0.26f, h / 2, r, p)
                t.color = pal.acc1; t.textSize = r * 0.20f; c.drawText("LOCAL", w * 0.26f, h * 0.34f, t)
                t.textSize = r * 0.42f; c.drawText("$hh:$mm", w * 0.26f, h * 0.60f, t)
                p.color = pal.acc1; c.drawCircle(w * 0.74f, h / 2, r, p)
                t.color = pal.dark; t.textSize = r * 0.20f; c.drawText("UTC", w * 0.74f, h * 0.34f, t)
                t.textSize = r * 0.42f; c.drawText(utcFmt.format(now), w * 0.74f, h * 0.60f, t)
            }
            7 -> { // Vertical Pill Clock
                p.color = pal.surf; c.drawRoundRect(RectF(w * 0.12f, h * 0.04f, w * 0.88f, h * 0.96f), w * 0.38f, w * 0.38f, p)
                p.color = pal.acc2; c.drawCircle(w * 0.50f, h * 0.20f, w * 0.17f, p)
                t.color = pal.dark; t.textSize = w * 0.12f; c.drawText(ampm, w * 0.50f, h * 0.23f, t)
                t.color = pal.acc1; t.textSize = w * 0.36f; c.drawText(hh, w * 0.50f, h * 0.52f, t)
                t.color = pal.txt; c.drawText(mm, w * 0.50f, h * 0.77f, t)
                t.color = pal.acc2; t.textSize = w * 0.09f; c.drawText("$dow $dayNum", w * 0.50f, h * 0.88f, t)
            }
            9 -> { // 10×10 Year Dot Matrix
                p.color = pal.surf; c.drawRoundRect(RectF(0f, 0f, w, h), w * 0.2f, w * 0.2f, p)
                val filled = ((cal.get(Calendar.DAY_OF_YEAR) * 100) / cal.getActualMaximum(Calendar.DAY_OF_YEAR)).coerceIn(1, 100)
                val pad = w * 0.11f; val step = (w - 2 * pad) / 9f; val dr = w * 0.032f
                for (i in 0 until 100) {
                    p.color = if (i < filled) pal.acc3 else pal.acc1
                    c.drawCircle(pad + (i % 10) * step, pad + (i / 10) * step, dr, p)
                }
            }
            10 -> { // Month Dot Grid
                p.color = pal.surf; c.drawRoundRect(RectF(0f, 0f, w, h), w * 0.2f, w * 0.2f, p)
                t.color = pal.acc1; t.textSize = h * 0.08f; t.textAlign = Paint.Align.LEFT
                c.drawText(monthYr, w * 0.13f, h * 0.16f, t); t.textAlign = Paint.Align.CENTER
                val maxD = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                val today = cal.get(Calendar.DAY_OF_MONTH)
                val sx = (w - w * 0.28f) / 6f; val sy = h * 0.125f
                for (i in 0 until maxD) {
                    val cx = w * 0.14f + (i % 7) * sx; val cy = h * 0.30f + (i / 7) * sy
                    if (i + 1 == today) { p.color = pal.acc1; c.drawCircle(cx, cy, w * 0.055f, p) }
                    else { p.color = if (i + 1 < today) pal.acc3 else pal.surf2; c.drawCircle(cx, cy, w * 0.028f, p) }
                }
            }
            11 -> { // Quarter Progress Rings
                p.color = pal.surf; c.drawRoundRect(RectF(0f, 0f, w, h), w * 0.2f, w * 0.2f, p)
                val dp = cal.get(Calendar.HOUR_OF_DAY) / 24f
                val wp = cal.get(Calendar.DAY_OF_WEEK) / 7f
                val mp = cal.get(Calendar.DAY_OF_MONTH) / cal.getActualMaximum(Calendar.DAY_OF_MONTH).toFloat()
                val yp = cal.get(Calendar.DAY_OF_YEAR) / cal.getActualMaximum(Calendar.DAY_OF_YEAR).toFloat()
                val items = listOf(Triple(0.29f, 0.30f, dp to pal.acc1), Triple(0.71f, 0.30f, wp to pal.acc2),
                    Triple(0.29f, 0.72f, mp to pal.acc3), Triple(0.71f, 0.72f, yp to pal.acc4))
                val labels = listOf("D", "W", "M", "Y")
                val rr = w * 0.15f
                items.forEachIndexed { idx, (fx, fy, pair) ->
                    val cx = w * fx; val cy = h * fy
                    p.style = Paint.Style.STROKE; p.strokeWidth = 20f; p.strokeCap = Paint.Cap.ROUND
                    p.color = pal.surf2; c.drawCircle(cx, cy, rr, p)
                    p.color = pair.second; c.drawArc(RectF(cx - rr, cy - rr, cx + rr, cy + rr), -90f, 360f * pair.first.coerceAtLeast(0.05f), false, p)
                    p.style = Paint.Style.FILL; t.color = pal.txt; t.textSize = w * 0.085f
                    c.drawText(labels[idx], cx, cy + w * 0.03f, t)
                }
            }
            12 -> { // Daylight Arc Gauge
                p.color = pal.surf; c.drawRoundRect(RectF(0f, 0f, w, h), h * 0.24f, h * 0.24f, p)
                val box = RectF(w * 0.16f, h * 0.22f, w * 0.84f, h * 1.38f)
                val prog = ((cal.get(Calendar.HOUR_OF_DAY) - 6).coerceIn(0, 12)) / 12f
                p.style = Paint.Style.STROKE; p.strokeWidth = 24f; p.strokeCap = Paint.Cap.ROUND
                p.color = pal.surf2; c.drawArc(box, 180f, 180f, false, p)
                p.color = pal.acc1; c.drawArc(box, 180f, 180f * prog.coerceAtLeast(0.08f), false, p)
                p.style = Paint.Style.FILL
                val ang = PI + PI * prog
                c.drawCircle(box.centerX() + cos(ang).toFloat() * box.width() / 2f, box.centerY() + sin(ang).toFloat() * box.height() / 2f, 22f, Paint(p).apply { color = pal.acc4 })
                t.color = pal.txt; t.textSize = h * 0.105f; c.drawText("DAYLIGHT  •  $hh:$mm $ampm", w * 0.5f, h * 0.82f, t)
            }
            13 -> { // Hex Year Countdown
                p.color = pal.surf; c.drawPath(hexPath(w / 2, h / 2, min(w, h) * 0.45f), p)
                val left = (cal.getActualMaximum(Calendar.DAY_OF_YEAR) - cal.get(Calendar.DAY_OF_YEAR)).coerceAtLeast(0)
                t.color = pal.acc1; t.textSize = w * 0.27f; c.drawText("$left", w / 2, h * 0.52f, t)
                t.color = pal.acc2; t.textSize = w * 0.075f; c.drawText("DAYS LEFT", w / 2, h * 0.69f, t)
            }
            14 -> { // Capsule Date Pill
                p.color = pal.acc1; c.drawRoundRect(RectF(w * 0.04f, h * 0.10f, w * 0.96f, h * 0.90f), h * 0.40f, h * 0.40f, p)
                t.color = pal.dark; t.textSize = h * 0.46f; c.drawText(dayNum, w * 0.30f, h * 0.66f, t)
                t.textSize = h * 0.24f; c.drawText(dow.uppercase(Locale.getDefault()), w * 0.68f, h * 0.58f, t)
            }
            15 -> { // 8-Lobe Scallop App Wheel
                p.color = pal.surf; c.drawPath(scallopPath(w / 2, h / 2, min(w, h) * 0.43f, min(w, h) * 0.055f, 8), p)
                val wheelIcons = listOf("calc", "camera", "clock", "sliders", "search", "music")
                for (i in 0 until 6) {
                    val a = i * PI / 3.0 - PI / 2.0
                    val cx = w / 2 + cos(a).toFloat() * w * 0.275f; val cy = h / 2 + sin(a).toFloat() * h * 0.275f
                    p.color = pal.surf2; c.drawCircle(cx, cy, w * 0.085f, p)
                    if (wheelIcons[i] == "camera") {
                        drawCameraLens(c, cx, cy, w * 0.048f, pal.acc1, pal.surf2)
                    } else {
                        drawIcon(c, wheelIcons[i], cx, cy, w * 0.048f, if (i % 2 == 0) pal.acc1 else pal.acc2)
                    }
                }
                p.color = pal.acc3
                for ((dx, dy) in listOf(-14f to -14f, 14f to -14f, -14f to 14f, 14f to 14f)) {
                    c.drawCircle(w / 2 + dx, h / 2 + dy, 8.5f, p)
                }
            }
            16 -> { // 4-Shape Quick-Launch Row
                p.color = pal.surf; c.drawPath(diamondPath(w * 0.14f, h * 0.5f, h * 0.41f), p)
                c.drawPath(hexPath(w * 0.38f, h * 0.5f, h * 0.41f), p)
                p.color = pal.acc1; c.drawRoundRect(RectF(w * 0.51f, h * 0.12f, w * 0.73f, h * 0.88f), h * 0.36f, h * 0.36f, p)
                p.color = pal.surf; c.drawPath(scallopPath(w * 0.86f, h * 0.5f, h * 0.36f, h * 0.065f, 4), p)
                drawIcon(c, "calc", w * 0.14f, h * 0.50f, h * 0.19f, pal.acc1, 0.24f)
                t.color = pal.acc2; t.textSize = h * 0.34f; c.drawText(dayNum, w * 0.38f, h * 0.62f, t)
                drawCameraLens(c, w * 0.62f, h * 0.50f, h * 0.20f, pal.dark, pal.acc1)
                drawIcon(c, "sun", w * 0.86f, h * 0.50f, h * 0.19f, pal.acc1, 0.22f)
            }
            17 -> { // Clover 4-Tile Hub
                p.color = pal.surf; c.drawPath(scallopPath(w / 2, h / 2, min(w, h) * 0.41f, min(w, h) * 0.08f, 4), p)
                val cs = listOf(
                    Triple(0.35f, 0.35f, "wifi" to pal.acc1),
                    Triple(0.65f, 0.35f, "bt" to pal.acc2),
                    Triple(0.35f, 0.65f, "sun" to pal.acc2),
                    Triple(0.65f, 0.65f, "bolt" to pal.acc1)
                )
                cs.forEach { (fx, fy, pair) ->
                    p.color = pair.second; c.drawCircle(w * fx, h * fy, w * 0.125f, p)
                    drawIcon(c, pair.first, w * fx, h * fy, w * 0.068f, pal.dark, 0.24f)
                }
            }
            18 -> { // Bento Search Pill
                p.color = pal.surf; c.drawRoundRect(RectF(w * 0.02f, h * 0.12f, w * 0.98f, h * 0.88f), h * 0.38f, h * 0.38f, p)
                p.style = Paint.Style.STROKE; p.color = pal.acc3; p.strokeWidth = 6f
                c.drawRoundRect(RectF(w * 0.02f, h * 0.12f, w * 0.98f, h * 0.88f), h * 0.38f, h * 0.38f, p)
                p.style = Paint.Style.FILL; p.color = pal.acc1; c.drawCircle(w * 0.11f, h * 0.5f, h * 0.27f, p)
                drawIcon(c, "search", w * 0.11f, h * 0.5f, h * 0.15f, pal.dark, 0.24f)
                t.color = pal.txt; t.textSize = h * 0.24f; t.textAlign = Paint.Align.LEFT
                c.drawText("Search", w * 0.21f, h * 0.58f, t); t.textAlign = Paint.Align.CENTER
                p.color = pal.surf2; c.drawCircle(w * 0.89f, h * 0.5f, h * 0.24f, p)
                drawIcon(c, "mic", w * 0.89f, h * 0.5f, h * 0.15f, pal.acc2, 0.24f)
            }
            19 -> { // Wordmark Launch Tile
                p.color = pal.surf; c.drawRoundRect(RectF(0f, 0f, w, h), w * 0.2f, w * 0.2f, p)
                t.textSize = w * 0.36f
                t.color = pal.acc1; c.drawText("M", w * 0.26f, h * 0.63f, t)
                t.color = pal.acc2; c.drawText("3", w * 0.56f, h * 0.63f, t)
                t.color = pal.acc4; c.drawText("!", w * 0.80f, h * 0.63f, t)
            }
            20 -> { // Battery Radial Donut
                val pct = batteryPct(context)
                p.color = pal.surf; c.drawRoundRect(RectF(0f, 0f, w, h), w * 0.2f, w * 0.2f, p)
                val rr = w * 0.32f
                p.style = Paint.Style.STROKE; p.strokeWidth = 42f; p.strokeCap = Paint.Cap.ROUND
                p.color = pal.surf2; c.drawCircle(w / 2, h / 2, rr, p)
                p.color = pal.acc1; c.drawArc(RectF(w / 2 - rr, h / 2 - rr, w / 2 + rr, h / 2 + rr), -90f, 360f * pct / 100f, false, p)
                p.style = Paint.Style.FILL; t.color = pal.txt; t.textSize = w * 0.21f; c.drawText("$pct%", w / 2, h * 0.54f, t)
                t.color = pal.acc2; t.textSize = w * 0.075f; c.drawText("BATTERY", w / 2, h * 0.68f, t)
            }
            21 -> { // Battery Block Strip
                val pct = batteryPct(context)
                p.color = pal.surf; c.drawRoundRect(RectF(w * 0.02f, h * 0.16f, w * 0.98f, h * 0.84f), h * 0.34f, h * 0.34f, p)
                val filled = (pct / 10).coerceIn(1, 10)
                for (i in 0 until 10) {
                    val bx = w * 0.06f + i * w * 0.088f
                    p.color = if (i < filled) pal.acc1 else pal.surf2
                    c.drawRoundRect(RectF(bx, h * 0.32f, bx + w * 0.068f, h * 0.68f), 14f, 14f, p)
                }
            }
            22 -> { // Twin Storage & RAM
                p.color = pal.surf; c.drawRoundRect(RectF(0f, 0f, w * 0.48f, h), h * 0.22f, h * 0.22f, p)
                p.color = pal.acc1; c.drawRoundRect(RectF(w * 0.52f, 0f, w, h), h * 0.22f, h * 0.22f, p)
                t.color = pal.acc1; t.textSize = h * 0.11f; c.drawText("STORAGE", w * 0.24f, h * 0.36f, t)
                t.color = pal.txt; t.textSize = h * 0.20f; c.drawText(freeStorageGb(), w * 0.24f, h * 0.62f, t)
                t.color = pal.dark; t.textSize = h * 0.11f; c.drawText("RAM FREE", w * 0.76f, h * 0.36f, t)
                t.textSize = h * 0.20f; c.drawText("${freeRamGb(context)} GB", w * 0.76f, h * 0.62f, t)
            }
            23 -> { // Diamond Charge Tile
                val pct = batteryPct(context)
                p.color = pal.surf; c.drawPath(diamondPath(w / 2, h / 2, min(w, h) * 0.47f), p)
                t.color = pal.acc1; t.textSize = w * 0.24f; c.drawText("$pct%", w / 2, h * 0.52f, t)
                t.color = pal.txt; t.textSize = w * 0.075f; c.drawText("CHARGE", w / 2, h * 0.66f, t)
            }
            24 -> { // Hexagon RAM Badge
                p.color = pal.acc1; c.drawPath(hexPath(w / 2, h / 2, min(w, h) * 0.45f), p)
                t.color = pal.dark; t.textSize = w * 0.27f; c.drawText(freeRamGb(context), w / 2, h * 0.52f, t)
                t.textSize = w * 0.075f; c.drawText("GB RAM", w / 2, h * 0.68f, t)
            }
            25 -> { // Expressive Control Bar
                p.color = pal.surf; c.drawRoundRect(RectF(w * 0.02f, h * 0.12f, w * 0.98f, h * 0.88f), h * 0.38f, h * 0.38f, p)
                val barItems = listOf(0.16f to "wifi", 0.34f to "prev", 0.66f to "next", 0.84f to "bt")
                barItems.forEach { (fx, icon) ->
                    p.color = pal.surf2; c.drawCircle(w * fx, h * 0.5f, h * 0.22f, p)
                    drawIcon(c, icon, w * fx, h * 0.5f, h * 0.12f, pal.acc2, 0.24f)
                }
                p.color = pal.acc1; c.drawPath(scallopPath(w * 0.5f, h * 0.5f, h * 0.36f, h * 0.05f, 8), p)
                val isPlaying = counter(context, "fl_media_playing", 0) == 1
                drawIcon(c, if (isPlaying) "pause" else "play", w * 0.5f, h * 0.5f, h * 0.16f, pal.dark, 0.24f)
            }
            26 -> { // Scallop Moon Phase
                p.color = pal.surf; c.drawPath(scallopPath(w / 2, h / 2, min(w, h) * 0.43f, min(w, h) * 0.04f, 10), p)
                val age = ((System.currentTimeMillis() / 86400000.0 - 10957.0) % 29.53058867 + 29.53058867) % 29.53058867
                p.color = pal.acc1; c.drawCircle(w * 0.5f, h * 0.42f, w * 0.22f, p)
                val shift = ((age / 29.53) - 0.5).toFloat() * w * 0.28f
                p.color = pal.surf; c.drawCircle(w * 0.5f + shift, h * 0.42f, w * 0.21f, p)
                t.color = pal.txt; t.textSize = w * 0.08f; c.drawText(if (age < 14.8) "WAXING" else "WANING", w / 2, h * 0.80f, t)
            }
            27 -> { // Scallop Media Pill
                val isPlaying = counter(context, "fl_media_playing", 0) == 1
                p.color = pal.surf; c.drawRoundRect(RectF(w * 0.02f, h * 0.10f, w * 0.98f, h * 0.90f), h * 0.40f, h * 0.40f, p)
                p.color = pal.acc2; c.drawCircle(w * 0.12f, h * 0.5f, h * 0.31f, p)
                drawIcon(c, "music", w * 0.12f, h * 0.5f, h * 0.16f, pal.dark, 0.22f)
                t.textAlign = Paint.Align.LEFT
                t.color = pal.txt; t.textSize = h * 0.19f; c.drawText(if (isPlaying) "Playing" else "Tap to play", w * 0.22f, h * 0.48f, t)
                t.color = pal.acc2; t.textSize = h * 0.13f; c.drawText("Media control", w * 0.22f, h * 0.67f, t)
                t.textAlign = Paint.Align.CENTER
                p.color = pal.acc2; c.drawRoundRect(RectF(w * 0.64f, h * 0.22f, w * 0.95f, h * 0.78f), h * 0.28f, h * 0.28f, p)
                drawIcon(c, "prev", w * 0.695f, h * 0.50f, h * 0.11f, pal.dark)
                drawIcon(c, "next", w * 0.905f, h * 0.50f, h * 0.11f, pal.dark)
                p.color = pal.acc1; c.drawPath(scallopPath(w * 0.80f, h * 0.50f, h * 0.30f, h * 0.042f, 8), p)
                drawIcon(c, if (isPlaying) "pause" else "play", w * 0.80f, h * 0.50f, h * 0.14f, pal.dark)
            }
            28 -> { // Chai Cup Tally
                val cnt = counter(context, "fl_chai", 2)
                p.color = pal.surf; c.drawRoundRect(RectF(0f, 0f, w, h), w * 0.2f, w * 0.2f, p)
                t.color = pal.acc4; t.textSize = w * 0.40f; c.drawText("$cnt", w / 2, h * 0.52f, t)
                t.color = pal.txt; t.textSize = w * 0.08f; c.drawText("CHAI CUPS", w / 2, h * 0.69f, t)
                for (i in 0 until 5) {
                    p.color = if (i < cnt) pal.acc4 else pal.surf2
                    c.drawCircle(w * 0.24f + i * w * 0.13f, h * 0.83f, w * 0.028f, p)
                }
            }
            29 -> { // Hydration Level Card
                val cnt = counter(context, "fl_water", 4)
                val fillTop = h * (0.90f - 0.72f * (cnt.coerceIn(0, 8) / 8f))
                p.color = pal.surf; c.drawRoundRect(RectF(0f, 0f, w, h), w * 0.2f, w * 0.2f, p)
                p.color = pal.acc1; c.drawRoundRect(RectF(w * 0.08f, fillTop, w * 0.92f, h * 0.92f), w * 0.12f, w * 0.12f, p)
                t.color = pal.acc1; t.textSize = w * 0.22f; c.drawText("$cnt/8", w / 2, h * 0.34f, t)
                t.color = pal.dark; t.textSize = w * 0.08f; c.drawText("GLASSES", w / 2, h * 0.80f, t)
            }
            30 -> { // Focus Capsule Timer
                val active = counter(context, "fl_focus_on", 0) == 1
                p.color = pal.surf; c.drawRoundRect(RectF(0f, 0f, w, h), h * 0.24f, h * 0.24f, p)
                t.color = if (active) pal.acc2 else pal.acc1; t.textSize = h * 0.34f; c.drawText("25:00", w * 0.30f, h * 0.54f, t)
                t.color = pal.acc2; t.textSize = h * 0.10f; c.drawText(if (active) "FOCUS ACTIVE" else "TAP TO START", w * 0.30f, h * 0.76f, t)
                p.color = if (active) pal.acc2 else pal.acc1; c.drawPath(scallopPath(w * 0.78f, h * 0.50f, h * 0.32f, h * 0.04f, 8), p)
                drawIcon(c, if (active) "pause" else "play", w * 0.78f, h * 0.50f, h * 0.16f, pal.dark)
            }
            else -> { // 8 Dot-Matrix Digital Clock
                p.color = pal.surf; c.drawRoundRect(RectF(0f, 0f, w, h), h * 0.24f, h * 0.24f, p)
                t.color = pal.acc1; t.textSize = h * 0.42f; c.drawText("$hh:$mm", w * 0.5f, h * 0.58f, t)
                t.color = pal.acc2; t.textSize = h * 0.11f; c.drawText(dateLong.uppercase(Locale.getDefault()), w * 0.5f, h * 0.82f, t)
            }
        }
        return bmp
    }
}

open class BaseFlagshipWidget(
    private val wid: Int,
    private val renderW: Int,
    private val renderH: Int
) : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { draw(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_FL_TAP) {
            when (wid) {
                1, 2, 3, 4, 5, 6, 7, 8 -> runCatching {
                    context.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
                18 -> runCatching {
                    context.startActivity(Intent(Intent.ACTION_WEB_SEARCH).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
                25, 27 -> {
                    M3FlagshipRenderer.bump(context, "fl_media_playing", 1)
                    runCatching {
                        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
                        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
                    }
                }
                28 -> M3FlagshipRenderer.bump(context, "fl_chai", 6)
                29 -> M3FlagshipRenderer.bump(context, "fl_water", 8)
                30 -> M3FlagshipRenderer.bump(context, "fl_focus_on", 1)
            }
            val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                draw(context, AppWidgetManager.getInstance(context), id)
            }
        }
    }

    private fun draw(context: Context, manager: AppWidgetManager, id: Int) {
        val rv = RemoteViews(context.packageName, R.layout.widget_flagship_base)
        rv.setImageViewBitmap(R.id.fl_image, M3FlagshipRenderer.render(context, wid, renderW, renderH))
        val tap = Intent(context, this::class.java).apply {
            action = ACTION_FL_TAP
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
        }
        val pi = PendingIntent.getBroadcast(context, id + wid * 1000, tap, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        rv.setOnClickPendingIntent(R.id.fl_image, pi)
        manager.updateAppWidget(id, rv)
    }

    companion object {
        const val ACTION_FL_TAP = "com.pulsem3.widgets.FLAGSHIP_TAP"
    }
}

class FL01SplitClock : BaseFlagshipWidget(1, 960, 480)
class FL02BentoDate : BaseFlagshipWidget(2, 640, 640)
class FL03StackedDuo : BaseFlagshipWidget(3, 640, 640)
class FL04ScallopAnalog : BaseFlagshipWidget(4, 640, 640)
class FL05ArchClock : BaseFlagshipWidget(5, 640, 640)
class FL06OrbitWorld : BaseFlagshipWidget(6, 960, 480)
class FL07VerticalPill : BaseFlagshipWidget(7, 520, 780)
class FL08DotMatrixClk : BaseFlagshipWidget(8, 960, 480)
class FL09YearMatrix : BaseFlagshipWidget(9, 640, 640)
class FL10MonthHeat : BaseFlagshipWidget(10, 640, 640)
class FL11QuarterRings : BaseFlagshipWidget(11, 640, 640)
class FL12DaylightArc : BaseFlagshipWidget(12, 960, 480)
class FL13HexCountdown : BaseFlagshipWidget(13, 640, 640)
class FL14CapsuleDate : BaseFlagshipWidget(14, 720, 300)
class FL15ScallopWheel : BaseFlagshipWidget(15, 640, 640)
class FL16FourShapes : BaseFlagshipWidget(16, 960, 260)
class FL17CloverGrid : BaseFlagshipWidget(17, 640, 640)
class FL18SearchPill : BaseFlagshipWidget(18, 960, 260)
class FL19WordmarkTile : BaseFlagshipWidget(19, 640, 640)
class FL20BatteryDonut : BaseFlagshipWidget(20, 640, 640)
class FL21BatteryBlocks : BaseFlagshipWidget(21, 960, 260)
class FL22StorageRam : BaseFlagshipWidget(22, 960, 480)
class FL23DiamondBatt : BaseFlagshipWidget(23, 640, 640)
class FL24HexRam : BaseFlagshipWidget(24, 640, 640)
class FL25ControlStrip : BaseFlagshipWidget(25, 960, 260)
class FL26ScallopMoon : BaseFlagshipWidget(26, 640, 640)
class FL27MediaPill : BaseFlagshipWidget(27, 960, 260)
class FL28ChaiCounter : BaseFlagshipWidget(28, 640, 640)
class FL29WaterWave : BaseFlagshipWidget(29, 640, 640)
class FL30FocusCapsule : BaseFlagshipWidget(30, 960, 480)
