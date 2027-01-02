package com.pulsem3.widgets.v3

import android.app.Activity
import android.app.Dialog
import android.app.WallpaperManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import java.util.concurrent.Executors
import kotlin.math.max

/**
 * Full gallery for the 80 bundled wallpapers with interactive Preview, Adjustments
 * (Drag-to-Pan, Zoom, Dim, Contrast, Saturation, Soften, Material You Tint) plus live
 * Lock Screen Adaptive Clock (all 28 styles) & Home Widget overlay previews.
 */
class M3WallpaperGalleryActivity : Activity() {

    private val pool = Executors.newFixedThreadPool(2)
    private val ui = Handler(Looper.getMainLooper())
    private var allWalls: List<M3WallpaperPackLoader.AssetWallpaper> = emptyList()
    private var activeCat = "All"
    private lateinit var host: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        allWalls = M3WallpaperPackLoader.listAll(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#10121B"))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(22), dp(16), dp(10))
        }
        header.addView(TextView(this).apply {
            text = "←"
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#252836"))
            }
            layoutParams = LinearLayout.LayoutParams(dp(42), dp(42))
            attachBounce(this)
            setOnClickListener { finish() }
        })
        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }
        titleCol.addView(TextView(this).apply {
            text = "Wallpaper Collection (${allWalls.size})"
            textSize = 20f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
        })
        titleCol.addView(TextView(this).apply {
            text = "Tap to adjust • Preview lock clock & widgets"
            textSize = 12f
            setTextColor(Color.parseColor("#B8C0E0"))
        })
        header.addView(titleCol)
        root.addView(header)

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        host = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(6), dp(16), dp(28))
        }
        scroll.addView(host)
        root.addView(scroll)

        setContentView(root)
        render()
    }

    private fun render() {
        host.removeAllViews()
        if (allWalls.isEmpty()) {
            host.addView(TextView(this).apply {
                text = "No images found in assets/wallpapers_80/."
                textSize = 14f
                setTextColor(Color.parseColor("#CAC4D0"))
                setPadding(dp(8), dp(24), dp(8), dp(8))
            })
            return
        }

        val cats = listOf("All") + allWalls.map { it.category }.distinct().sorted()
        val chipScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val chipRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, dp(12))
        }
        cats.forEach { cat ->
            val count = if (cat == "All") allWalls.size else allWalls.count { it.category == cat }
            val sel = cat == activeCat
            chipRow.addView(TextView(this).apply {
                text = "$cat ($count)"
                textSize = 12f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(if (sel) Color.parseColor("#111318") else Color.WHITE)
                setPadding(dp(14), dp(8), dp(14), dp(8))
                background = GradientDrawable().apply {
                    cornerRadius = 999f
                    setColor(if (sel) Color.parseColor("#D0BCFF") else Color.parseColor("#222536"))
                }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = dp(8) }
                attachBounce(this)
                setOnClickListener { activeCat = cat; render() }
            })
        }
        chipScroll.addView(chipRow)
        host.addView(chipScroll)

        val shown = if (activeCat == "All") allWalls else allWalls.filter { it.category == activeCat }
        shown.forEach { w ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), dp(12), dp(12), dp(12))
                background = GradientDrawable().apply {
                    cornerRadius = dp(24).toFloat()
                    setColor(Color.parseColor("#191C2A"))
                }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(12) }
            }
            attachBounce(card)
            card.setOnClickListener { showPreviewCustomizer(w) }

            val img = ImageView(this).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(220))
                setBackgroundColor(Color.parseColor("#252836"))
            }
            val expectedPath = w.assetPath
            img.tag = expectedPath
            pool.execute {
                val bmp = M3WallpaperPackLoader.loadBitmap(this, expectedPath, maxDim = 720)
                if (bmp != null) {
                    ui.post {
                        if (img.tag == expectedPath) img.setImageBitmap(bmp)
                    }
                }
            }

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(4), dp(10), dp(2), 0)
            }
            val meta = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            meta.addView(TextView(this).apply {
                text = w.title
                textSize = 15f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(Color.WHITE)
            })
            meta.addView(TextView(this).apply {
                text = "${w.category} • Tap to adjust & preview"
                textSize = 11f
                setTextColor(Color.parseColor("#9DA5C2"))
            })

            val previewBtn = pillButton("Adjust", "#2A2E42", Color.WHITE) { showPreviewCustomizer(w) }.apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = dp(8) }
            }
            val applyBtn = pillButton("Apply", "#A8C7FA", Color.parseColor("#111318")) {
                applyQuick(w, targetFlags = 0)
            }

            row.addView(meta)
            row.addView(previewBtn)
            row.addView(applyBtn)
            card.addView(img)
            card.addView(row)
            host.addView(card)
        }
    }

    private fun showPreviewCustomizer(w: M3WallpaperPackLoader.AssetWallpaper) {
        val dialog = Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        var zoom = 1f
        var panX = 0f
        var panY = 0f
        var dim = 0f
        var contrast = 1f
        var sat = 1f
        var soften = false
        var tintColor = 0
        var overlayMode = 1 // 0 = None, 1 = Lock Clock, 2 = Home Widget
        var clockIdx = 0

        val tintOptions = listOf(
            "None" to 0,
            "M3 You" to resolveM3Tint(),
            "AMOLED" to Color.parseColor("#000000"),
            "Warm" to Color.parseColor("#FF8A3D"),
            "Cool" to Color.parseColor("#4C6EF5")
        )

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0D0F16"))
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(16), dp(14), dp(8))
        }
        val closeBtn = pillButton("← Close", "#252836", Color.WHITE) { dialog.dismiss() }
        val titleTxt = TextView(this).apply {
            text = w.title
            textSize = 15f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val resetBtn = pillButton("Reset", "#252836", Color.parseColor("#D0BCFF")) {}
        topBar.addView(closeBtn)
        topBar.addView(titleTxt)
        topBar.addView(resetBtn)
        root.addView(topBar)

        val previewFrame = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f).apply {
                leftMargin = dp(14); rightMargin = dp(14); bottomMargin = dp(8)
            }
            background = GradientDrawable().apply {
                cornerRadius = dp(24).toFloat()
                setColor(Color.parseColor("#191C2A"))
            }
            clipToOutline = true
        }

        val preview = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Real Lock Screen Adaptive Clock Overlay (cycles all 28 styles!)
        val clockOverlayWrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(42), dp(20), dp(20))
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        val clockPreviewImg = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(136))
        }
        val clockCaption = TextView(this).apply {
            textSize = 11f
            setTextColor(Color.argb(200, 255, 255, 255))
            setShadowLayer(8f, 0f, 2f, Color.BLACK)
            setPadding(0, dp(4), 0, 0)
        }
        clockOverlayWrap.addView(clockPreviewImg)
        clockOverlayWrap.addView(clockCaption)

        // Home Widget + App Icon Row Overlay preview
        val widgetOverlayWrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(44), dp(20), dp(24))
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        val mockWidgetCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = GradientDrawable().apply {
                cornerRadius = dp(26).toFloat()
                setColor(Color.argb(185, 25, 28, 42))
            }
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(126))
        }
        val mockWidgetClock = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(86))
        }
        mockWidgetCard.addView(mockWidgetClock)
        widgetOverlayWrap.addView(mockWidgetCard)

        val spacer = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(1, 0, 1f)
        }
        widgetOverlayWrap.addView(spacer)

        val iconDock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        repeat(4) {
            iconDock.addView(View(this).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.argb(175, 208, 188, 255))
                }
                layoutParams = LinearLayout.LayoutParams(dp(42), dp(42)).apply {
                    leftMargin = dp(10); rightMargin = dp(10)
                }
            })
        }
        widgetOverlayWrap.addView(iconDock)

        previewFrame.addView(preview)
        previewFrame.addView(clockOverlayWrap)
        previewFrame.addView(widgetOverlayWrap)
        root.addView(previewFrame)

        var sourceBmp: Bitmap? = null
        fun refreshOverlay() {
            val spec = M3AdaptiveClocks.ALL[clockIdx % M3AdaptiveClocks.ALL.size]
            clockOverlayWrap.visibility = if (overlayMode == 1) View.VISIBLE else View.GONE
            widgetOverlayWrap.visibility = if (overlayMode == 2) View.VISIBLE else View.GONE
            if (overlayMode == 1) {
                clockPreviewImg.setImageBitmap(
                    M3AdaptiveClockRenderer.render(this, spec.id, 720, 300, useMaterialYou = true)
                )
                clockCaption.text = "Lock Clock: ${spec.name} • Tap 'Next Clock' to switch"
            } else if (overlayMode == 2) {
                mockWidgetClock.setImageBitmap(
                    M3AdaptiveClockRenderer.render(this, spec.id, 680, 240, useMaterialYou = true)
                )
            }
        }
        fun refreshPreview() {
            val base = sourceBmp ?: return
            val pw = previewFrame.width.takeIf { it > 0 } ?: 720
            val ph = previewFrame.height.takeIf { it > 0 } ?: 1280
            preview.setImageBitmap(renderAdjusted(base, pw, ph, zoom, panX, panY, dim, contrast, sat, soften, tintColor))
            refreshOverlay()
        }

        // Drag-to-pan directly on the preview
        var lastX = 0f
        var lastY = 0f
        previewFrame.setOnTouchListener { v, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { lastX = e.x; lastY = e.y; true }
                MotionEvent.ACTION_MOVE -> {
                    val dx = e.x - lastX
                    val dy = e.y - lastY
                    lastX = e.x; lastY = e.y
                    val wRef = v.width.coerceAtLeast(1).toFloat()
                    val hRef = v.height.coerceAtLeast(1).toFloat()
                    panX = (panX + dx / (wRef * zoom)).coerceIn(-0.45f, 0.45f)
                    panY = (panY + dy / (hRef * zoom)).coerceIn(-0.45f, 0.45f)
                    refreshPreview()
                    true
                }
                else -> false
            }
        }

        pool.execute {
            val loaded = M3WallpaperPackLoader.loadBitmap(this, w.assetPath, maxDim = 1080)
            if (loaded != null) {
                sourceBmp = loaded
                ui.post { refreshPreview() }
            }
        }

        // Scrollable controls panel
        val panelWrap = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(310))
            background = GradientDrawable().apply {
                cornerRadii = floatArrayOf(
                    dp(28).toFloat(), dp(28).toFloat(),
                    dp(28).toFloat(), dp(28).toFloat(),
                    0f, 0f, 0f, 0f
                )
                setColor(Color.parseColor("#191C2A"))
            }
        }
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(18))
        }
        panelWrap.addView(panel)

        // Overlay selector bar: Off | Lock Clock | Widget | Next Clock
        val ovScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val ovRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, dp(8))
        }
        val ovButtons = mutableListOf<Pair<Int, TextView>>()
        fun styleOv() {
            ovButtons.forEach { (m, tv) ->
                val sel = m == overlayMode
                tv.setTextColor(if (sel) Color.parseColor("#111318") else Color.WHITE)
                (tv.background as GradientDrawable).setColor(
                    if (sel) Color.parseColor("#A8C7FA") else Color.parseColor("#252836")
                )
            }
        }
        listOf(0 to "Clean", 1 to "Lock Clock", 2 to "Widget Mock").forEach { (mode, lbl) ->
            val tv = pillButton(lbl, "#252836", Color.WHITE) {
                overlayMode = mode
                styleOv()
                refreshOverlay()
            }.apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = dp(8) }
            }
            ovButtons.add(mode to tv)
            ovRow.addView(tv)
        }
        ovRow.addView(pillButton("Next Clock →", "#2A2E42", Color.parseColor("#D0BCFF")) {
            clockIdx = (clockIdx + 1) % M3AdaptiveClocks.ALL.size
            if (overlayMode == 0) { overlayMode = 1; styleOv() }
            refreshOverlay()
        })
        ovScroll.addView(ovRow)
        styleOv()

        val zoomLabel = label("Zoom / Crop: 100%")
        val zoomSeek = seek(150, 0) { p ->
            zoom = 1f + p / 100f
            zoomLabel.text = "Zoom / Crop: ${(zoom * 100).toInt()}%"
            refreshPreview()
        }

        val dimLabel = label("Dim / Darkness: 0%")
        val dimSeek = seek(75, 0) { p ->
            dim = p / 100f
            dimLabel.text = "Dim / Darkness: $p%"
            refreshPreview()
        }

        val conLabel = label("Contrast: 100%")
        val conSeek = seek(100, 50) { p ->
            contrast = 0.5f + p / 100f
            conLabel.text = "Contrast: ${(contrast * 100).toInt()}%"
            refreshPreview()
        }

        val satLabel = label("Saturation: 100%")
        val satSeek = seek(180, 100) { p ->
            sat = p / 100f
            satLabel.text = "Saturation: $p%"
            refreshPreview()
        }

        // Tint + Soften chips
        val chipScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val chipRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(8), 0, dp(10))
        }
        val tintViews = mutableListOf<Pair<Int, TextView>>()
        fun styleTintChips() {
            tintViews.forEach { (col, tv) ->
                val sel = col == tintColor
                tv.setTextColor(if (sel) Color.parseColor("#111318") else Color.WHITE)
                (tv.background as GradientDrawable).setColor(
                    if (sel) Color.parseColor("#D0BCFF") else Color.parseColor("#252836")
                )
            }
        }
        tintOptions.forEach { (name, col) ->
            val tv = pillButton(name, "#252836", Color.WHITE) {
                tintColor = col
                styleTintChips()
                refreshPreview()
            }.apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = dp(8) }
            }
            tintViews.add(col to tv)
            chipRow.addView(tv)
        }
        val blurBtn = pillButton("Soften: Off", "#252836", Color.WHITE) {}
        blurBtn.setOnClickListener {
            soften = !soften
            blurBtn.text = if (soften) "Soften: On" else "Soften: Off"
            blurBtn.setTextColor(if (soften) Color.parseColor("#111318") else Color.WHITE)
            (blurBtn.background as GradientDrawable).setColor(
                if (soften) Color.parseColor("#A8C7FA") else Color.parseColor("#252836")
            )
            refreshPreview()
        }
        chipRow.addView(blurBtn)
        chipScroll.addView(chipRow)
        styleTintChips()

        resetBtn.setOnClickListener {
            zoom = 1f; panX = 0f; panY = 0f; dim = 0f; contrast = 1f; sat = 1f; soften = false; tintColor = 0
            zoomSeek.progress = 0; dimSeek.progress = 0; conSeek.progress = 50; satSeek.progress = 100
            blurBtn.text = "Soften: Off"
            blurBtn.setTextColor(Color.WHITE)
            (blurBtn.background as GradientDrawable).setColor(Color.parseColor("#252836"))
            styleTintChips()
            refreshPreview()
        }

        // Apply row: Home / Lock / Both
        val applyRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, 0)
        }
        fun applyCustom(targetLabel: String, flag: Int) {
            Toast.makeText(this, "Applying to $targetLabel…", Toast.LENGTH_SHORT).show()
            val dm = resources.displayMetrics
            pool.execute {
                val ok = try {
                    val full = M3WallpaperPackLoader.loadBitmap(this, w.assetPath, maxDim = 1440) ?: return@execute
                    val out = renderAdjusted(
                        full, dm.widthPixels, dm.heightPixels,
                        zoom, panX, panY, dim, contrast, sat, soften, tintColor
                    )
                    val wm = WallpaperManager.getInstance(this)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && flag != 0) {
                        wm.setBitmap(out, null, true, flag)
                    } else {
                        wm.setBitmap(out)
                    }
                    true
                } catch (_: Throwable) {
                    false
                }
                ui.post {
                    Toast.makeText(
                        this,
                        if (ok) "Set on $targetLabel: ${w.title}" else "Failed to set wallpaper",
                        Toast.LENGTH_SHORT
                    ).show()
                    if (ok) dialog.dismiss()
                }
            }
        }
        val bHome = pillButton("Home", "#2A2E42", Color.WHITE) {
            applyCustom("Home", if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) WallpaperManager.FLAG_SYSTEM else 0)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { rightMargin = dp(6) }
            gravity = Gravity.CENTER
        }
        val bLock = pillButton("Lock", "#2A2E42", Color.WHITE) {
            applyCustom("Lock", if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) WallpaperManager.FLAG_LOCK else 0)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { rightMargin = dp(6) }
            gravity = Gravity.CENTER
        }
        val bBoth = pillButton("Both", "#A8C7FA", Color.parseColor("#111318")) {
            applyCustom("Home & Lock", 0)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            gravity = Gravity.CENTER
        }
        applyRow.addView(bHome)
        applyRow.addView(bLock)
        applyRow.addView(bBoth)

        panel.addView(ovScroll)
        panel.addView(zoomLabel)
        panel.addView(zoomSeek)
        panel.addView(dimLabel)
        panel.addView(dimSeek)
        panel.addView(conLabel)
        panel.addView(conSeek)
        panel.addView(satLabel)
        panel.addView(satSeek)
        panel.addView(chipScroll)
        panel.addView(applyRow)
        root.addView(panelWrap)

        dialog.setContentView(root)
        dialog.show()
    }

    private fun renderAdjusted(
        src: Bitmap,
        outW: Int,
        outH: Int,
        zoom: Float,
        panX: Float,
        panY: Float,
        dim: Float,
        contrast: Float,
        sat: Float,
        soften: Boolean,
        tintColor: Int
    ): Bitmap {
        val working = if (soften) {
            val sw = (src.width / 10).coerceAtLeast(36)
            val sh = (src.height / 10).coerceAtLeast(64)
            val small = Bitmap.createScaledBitmap(src, sw, sh, true)
            Bitmap.createScaledBitmap(small, src.width, src.height, true)
        } else src

        val out = Bitmap.createBitmap(outW.coerceAtLeast(240), outH.coerceAtLeast(320), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.BLACK)

        val baseScale = max(out.width.toFloat() / working.width, out.height.toFloat() / working.height)
        val scale = baseScale * zoom
        val m = Matrix().apply {
            postScale(scale, scale)
            val tx = (out.width - working.width * scale) / 2f + panX * out.width * zoom
            val ty = (out.height - working.height * scale) / 2f + panY * out.height * zoom
            postTranslate(tx, ty)
        }

        val satMatrix = ColorMatrix().apply { setSaturation(sat) }
        val translate = (-0.5f * contrast + 0.5f) * 255f
        val conMatrix = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, translate,
                0f, contrast, 0f, 0f, translate,
                0f, 0f, contrast, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
        satMatrix.postConcat(conMatrix)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(satMatrix)
        }
        canvas.drawBitmap(working, m, paint)

        if (tintColor != 0) {
            canvas.drawColor(Color.argb(68, Color.red(tintColor), Color.green(tintColor), Color.blue(tintColor)))
        }
        if (dim > 0.01f) {
            canvas.drawColor(Color.argb((dim.coerceIn(0f, 0.85f) * 255).toInt(), 0, 0, 0))
        }
        return out
    }

    private fun applyQuick(w: M3WallpaperPackLoader.AssetWallpaper, targetFlags: Int) {
        Toast.makeText(this, "Applying ${w.title}…", Toast.LENGTH_SHORT).show()
        pool.execute {
            val ok = try {
                val wm = WallpaperManager.getInstance(this)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && targetFlags != 0) {
                    val bmp = M3WallpaperPackLoader.loadBitmap(this, w.assetPath, maxDim = 1440) ?: return@execute
                    wm.setBitmap(bmp, null, true, targetFlags)
                } else {
                    assets.open(w.assetPath).use { wm.setStream(it) }
                }
                true
            } catch (_: Throwable) {
                false
            }
            ui.post {
                Toast.makeText(
                    this,
                    if (ok) "Wallpaper set: ${w.title}" else "Failed to set wallpaper",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun resolveM3Tint(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try { getColor(android.R.color.system_accent1_400) } catch (_: Throwable) { Color.parseColor("#6750A4") }
        } else {
            Color.parseColor("#6750A4")
        }
    }

    private fun seek(maxVal: Int, initVal: Int, onChange: (Int) -> Unit): SeekBar =
        SeekBar(this).apply {
            max = maxVal
            progress = initVal
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, f: Boolean) { onChange(p) }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

    private fun label(txt: String): TextView = TextView(this).apply {
        text = txt
        textSize = 12f
        setTextColor(Color.parseColor("#CAC4D0"))
        setPadding(dp(2), dp(4), dp(2), dp(2))
    }

    private fun pillButton(txt: String, bgHex: String, fgColor: Int, onClick: () -> Unit): TextView =
        TextView(this).apply {
            text = txt
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(fgColor)
            setPadding(dp(14), dp(9), dp(14), dp(9))
            background = GradientDrawable().apply {
                cornerRadius = 999f
                setColor(Color.parseColor(bgHex))
            }
            attachBounce(this)
            setOnClickListener { onClick() }
        }

    private fun attachBounce(view: View) {
        view.setOnTouchListener { v, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN ->
                    v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(90).start()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                    v.animate().scaleX(1f).scaleY(1f).setDuration(260)
                        .setInterpolator(OvershootInterpolator(2.2f)).start()
            }
            false
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        pool.shutdownNow()
        super.onDestroy()
    }
}
