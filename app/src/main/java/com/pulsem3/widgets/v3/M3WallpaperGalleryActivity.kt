package com.pulsem3.widgets.v3

import android.app.Activity
import android.app.WallpaperManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.concurrent.Executors

/**
 * Full gallery for the bundled 80-wallpaper collection in assets/wallpapers_80/.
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
            text = "HD pack • Tap Apply to set immediately"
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
                text = w.category
                textSize = 11f
                setTextColor(Color.parseColor("#9DA5C2"))
            })

            val applyBtn = TextView(this).apply {
                text = "Apply"
                textSize = 13f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(Color.parseColor("#111318"))
                setPadding(dp(18), dp(9), dp(18), dp(9))
                background = GradientDrawable().apply {
                    cornerRadius = 999f
                    setColor(Color.parseColor("#A8C7FA"))
                }
                attachBounce(this)
                setOnClickListener {
                    Toast.makeText(this@M3WallpaperGalleryActivity, "Applying ${w.title}…", Toast.LENGTH_SHORT).show()
                    pool.execute {
                        val ok = try {
                            val wm = WallpaperManager.getInstance(this@M3WallpaperGalleryActivity)
                            assets.open(w.assetPath).use { wm.setStream(it) }
                            true
                        } catch (_: Throwable) {
                            false
                        }
                        ui.post {
                            Toast.makeText(
                                this@M3WallpaperGalleryActivity,
                                if (ok) "Wallpaper set: ${w.title}" else "Failed to set wallpaper",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }

            row.addView(meta)
            row.addView(applyBtn)
            card.addView(img)
            card.addView(row)
            host.addView(card)
        }
    }

    private fun attachBounce(view: android.view.View) {
        view.setOnTouchListener { v, e ->
            when (e.action) {
                android.view.MotionEvent.ACTION_DOWN ->
                    v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(90).start()
                android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL ->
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
