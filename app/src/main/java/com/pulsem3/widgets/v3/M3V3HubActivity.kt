package com.pulsem3.widgets.v3

import android.app.Activity
import android.app.WallpaperManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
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
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.pulsem3.widgets.flagship.FL01SplitClock
import com.pulsem3.widgets.flagship.FL02BentoDate
import com.pulsem3.widgets.flagship.FL03StackedDuo
import com.pulsem3.widgets.flagship.FL04ScallopAnalog
import com.pulsem3.widgets.flagship.FL05ArchClock
import com.pulsem3.widgets.flagship.FL06OrbitWorld
import com.pulsem3.widgets.flagship.FL07VerticalPill
import com.pulsem3.widgets.flagship.FL08DotMatrixClk
import com.pulsem3.widgets.flagship.FL09YearMatrix
import com.pulsem3.widgets.flagship.FL10MonthHeat
import com.pulsem3.widgets.flagship.FL11QuarterRings
import com.pulsem3.widgets.flagship.FL12DaylightArc
import com.pulsem3.widgets.flagship.FL13HexCountdown
import com.pulsem3.widgets.flagship.FL14CapsuleDate
import com.pulsem3.widgets.flagship.FL15ScallopWheel
import com.pulsem3.widgets.flagship.FL16FourShapes
import com.pulsem3.widgets.flagship.FL17CloverGrid
import com.pulsem3.widgets.flagship.FL18SearchPill
import com.pulsem3.widgets.flagship.FL19WordmarkTile
import com.pulsem3.widgets.flagship.FL20BatteryDonut
import com.pulsem3.widgets.flagship.FL21BatteryBlocks
import com.pulsem3.widgets.flagship.FL22StorageRam
import com.pulsem3.widgets.flagship.FL23DiamondBatt
import com.pulsem3.widgets.flagship.FL24HexRam
import com.pulsem3.widgets.flagship.FL25ControlStrip
import com.pulsem3.widgets.flagship.FL26ScallopMoon
import com.pulsem3.widgets.flagship.FL27MediaPill
import com.pulsem3.widgets.flagship.FL28ChaiCounter
import com.pulsem3.widgets.flagship.FL29WaterWave
import com.pulsem3.widgets.flagship.FL30FocusCapsule
import com.pulsem3.widgets.flagship.M3FlagshipRenderer
import java.util.concurrent.Executors

data class FlagshipItem(
    val wid: Int,
    val name: String,
    val size: String,
    val cat: String,
    val wPx: Int,
    val hPx: Int,
    val cls: Class<*>
)

/**
 * M3 FOR GALAXY v3.0 — Bouncy Material 3 Expressive Studio
 * Real live widget previews • 1-tap Add to Home Screen • 40 HD Wallpaper Studio
 */
class M3V3HubActivity : Activity() {

    private val worker = Executors.newFixedThreadPool(2)
    private val ui = Handler(Looper.getMainLooper())
    private lateinit var contentHost: LinearLayout
    private var activeTab = 0 // 0 = Widgets, 1 = Wallpapers
    private var activeCat = "All"
    private var activeWallCat: WallCategory? = null

    private val items = listOf(
        FlagshipItem(1, "Split-Shape Clock", "4×2", "Clocks", 640, 320, FL01SplitClock::class.java),
        FlagshipItem(2, "Bento Date & Time", "2×2", "Planning", 420, 420, FL02BentoDate::class.java),
        FlagshipItem(3, "Stacked Duo Clock", "2×2", "Clocks", 420, 420, FL03StackedDuo::class.java),
        FlagshipItem(4, "Scallop Analog Dial", "2×2", "Clocks", 420, 420, FL04ScallopAnalog::class.java),
        FlagshipItem(5, "Arch Window Clock", "2×2", "Clocks", 420, 420, FL05ArchClock::class.java),
        FlagshipItem(6, "Orbit World Clock", "4×2", "Clocks", 640, 320, FL06OrbitWorld::class.java),
        FlagshipItem(7, "Vertical Pill Clock", "2×3", "Clocks", 340, 500, FL07VerticalPill::class.java),
        FlagshipItem(8, "Dot-Matrix Clock", "4×2", "Clocks", 640, 320, FL08DotMatrixClk::class.java),
        FlagshipItem(9, "10×10 Year Matrix", "2×2", "Planning", 420, 420, FL09YearMatrix::class.java),
        FlagshipItem(10, "Month Dot Grid", "2×2", "Planning", 420, 420, FL10MonthHeat::class.java),
        FlagshipItem(11, "Quarter Rings", "2×2", "Planning", 420, 420, FL11QuarterRings::class.java),
        FlagshipItem(12, "Daylight Arc", "4×2", "System", 640, 320, FL12DaylightArc::class.java),
        FlagshipItem(13, "Hex Countdown", "2×2", "Planning", 420, 420, FL13HexCountdown::class.java),
        FlagshipItem(14, "Capsule Date Pill", "3×1", "Planning", 560, 220, FL14CapsuleDate::class.java),
        FlagshipItem(15, "Scallop App Wheel", "2×2", "Controls", 420, 420, FL15ScallopWheel::class.java),
        FlagshipItem(16, "4-Shape Launch Row", "4×1", "Controls", 680, 190, FL16FourShapes::class.java),
        FlagshipItem(17, "Clover 4-Tile Hub", "2×2", "Controls", 420, 420, FL17CloverGrid::class.java),
        FlagshipItem(18, "Bento Search Pill", "4×1", "Controls", 680, 190, FL18SearchPill::class.java),
        FlagshipItem(19, "Wordmark Tile", "2×2", "Controls", 420, 420, FL19WordmarkTile::class.java),
        FlagshipItem(20, "Battery Donut", "2×2", "System", 420, 420, FL20BatteryDonut::class.java),
        FlagshipItem(21, "Battery Block Strip", "4×1", "System", 680, 190, FL21BatteryBlocks::class.java),
        FlagshipItem(22, "Storage & RAM", "4×2", "System", 640, 320, FL22StorageRam::class.java),
        FlagshipItem(23, "Diamond Charge", "2×2", "System", 420, 420, FL23DiamondBatt::class.java),
        FlagshipItem(24, "Hexagon RAM", "2×2", "System", 420, 420, FL24HexRam::class.java),
        FlagshipItem(25, "Expressive Bar", "4×1", "Controls", 680, 190, FL25ControlStrip::class.java),
        FlagshipItem(26, "Scallop Moon Phase", "2×2", "System", 420, 420, FL26ScallopMoon::class.java),
        FlagshipItem(27, "Scallop Media Pill", "4×1", "Controls", 680, 190, FL27MediaPill::class.java),
        FlagshipItem(28, "Chai Cup Tally", "2×2", "Wellness", 420, 420, FL28ChaiCounter::class.java),
        FlagshipItem(29, "Hydration Card", "2×2", "Wellness", 420, 420, FL29WaterWave::class.java),
        FlagshipItem(30, "Focus Capsule", "4×2", "Wellness", 640, 320, FL30FocusCapsule::class.java)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0E1018"))
        }

        // Top Expressive Header
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 64, 40, 20)
        }
        header.addView(TextView(this).apply {
            text = "M3 FOR GALAXY"
            textSize = 27f
            setTextColor(Color.parseColor("#A8C7FA"))
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        })
        header.addView(TextView(this).apply {
            text = "v3.3 Studio • 60 Widgets • 28 Clocks • 120 Walls • Maker"
            textSize = 13f
            setTextColor(Color.parseColor("#C5CAE9"))
            setPadding(0, 4, 0, 0)
        })
        root.addView(header)

        // Scrollable Body
        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        contentHost = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 8, 32, 48)
        }
        scroll.addView(contentHost)
        root.addView(scroll)

        // Bouncy Bottom Nav Pill Bar
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#181B26"))
            setPadding(28, 18, 28, 26)
        }
        val tabW = tabButton("Widgets", true) {
            activeTab = 0
            renderScreen()
        }
        val tabWall = tabButton("Walls", false) {
            activeTab = 1
            renderScreen()
        }
        val tabClocks = tabButton("Clocks", false) {
            startActivity(Intent(this, M3ClockStudioActivity::class.java))
        }
        val tabMaker = tabButton("Maker", false) {
            startActivity(Intent(this, M3MakerActivity::class.java))
        }
        nav.addView(tabW)
        nav.addView(tabWall)
        nav.addView(tabClocks)
        nav.addView(tabMaker)
        val tabThemes = tabButton("Themes", false) {
            startActivity(Intent(this, M3ThemesActivity::class.java))
        }
        nav.addView(tabThemes)
        root.addView(nav)

        setContentView(root)
        M3AutoUpdater.check(this)
        renderScreen()
    }

    private fun tabButton(label: String, selected: Boolean, onClick: () -> Unit): TextView =
        TextView(this).apply {
            text = label
            textSize = 14f
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(if (selected) Color.parseColor("#111318") else Color.parseColor("#E8EAF6"))
            setPadding(44, 24, 44, 24)
            background = GradientDrawable().apply {
                cornerRadius = 999f
                setColor(if (selected) Color.parseColor("#A8C7FA") else Color.parseColor("#252836"))
            }
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                leftMargin = 10; rightMargin = 10
            }
            attachBounce(this)
            setOnClickListener { onClick() }
        }

    private fun renderScreen() {
        contentHost.removeAllViews()
        if (activeTab == 0) renderWidgetsTab() else renderWallpapersTab()
    }

    private fun renderWidgetsTab() {
        // Bouncy category chips
        val cats = listOf("All", "Clocks", "Planning", "Controls", "System", "Wellness")
        val chipScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val chipRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 6, 0, 22)
        }
        cats.forEach { cat ->
            val cnt = if (cat == "All") items.size else items.count { it.cat == cat }
            val sel = cat == activeCat
            val chip = TextView(this).apply {
                text = "$cat ($cnt)"
                textSize = 13f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(if (sel) Color.parseColor("#111318") else Color.WHITE)
                setPadding(30, 18, 30, 18)
                background = GradientDrawable().apply {
                    cornerRadius = 999f
                    setColor(if (sel) Color.parseColor("#D0BCFF") else Color.parseColor("#222536"))
                }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = 14 }
                attachBounce(this)
                setOnClickListener {
                    activeCat = cat
                    renderScreen()
                }
            }
            chipRow.addView(chip)
        }
        chipScroll.addView(chipRow)
        contentHost.addView(chipScroll)

        // Filtered live preview cards (actual M3FlagshipRenderer bitmaps!)
        val filtered = if (activeCat == "All") items else items.filter { it.cat == activeCat }
        filtered.forEach { item ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(28, 28, 28, 24)
                background = GradientDrawable().apply {
                    cornerRadius = 52f
                    setColor(Color.parseColor("#191C2A"))
                }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 22 }
            }
            attachBounce(card)

            // Real live preview image
            val img = ImageView(this).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, if (item.wPx > item.hPx * 1.6f) 240 else 360
                ).apply { bottomMargin = 20 }
            }
            card.addView(img)

            // Async live render so scrolling stays silky 120fps
            worker.execute {
                val bmp = M3FlagshipRenderer.render(this, item.wid, item.wPx, item.hPx)
                ui.post {
                    if (!isFinishing && !isDestroyed) img.setImageBitmap(bmp)
                }
            }

            // Title + size + 1-tap Add to Home Screen button
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val meta = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            meta.addView(TextView(this).apply {
                text = item.name
                textSize = 17f
                setTextColor(Color.WHITE)
                typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            })
            meta.addView(TextView(this).apply {
                text = "${item.cat} • ${item.size} • Live Material You"
                textSize = 12f
                setTextColor(Color.parseColor("#A8C7FA"))
            })
            row.addView(meta)

            val addBtn = Button(this).apply {
                text = "+ Add"
                isAllCaps = false
                textSize = 13f
                setTextColor(Color.parseColor("#111318"))
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setPadding(36, 12, 36, 12)
                background = GradientDrawable().apply {
                    cornerRadius = 999f
                    setColor(Color.parseColor("#A8C7FA"))
                }
                setOnClickListener { pinWidget(item) }
            }
            attachBounce(addBtn)
            row.addView(addBtn)
            card.addView(row)
            contentHost.addView(card)
        }
    }

    private fun renderWallpapersTab() {
        // 4 Full Expressive Category Hero Cards
        val catScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val catRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 6, 0, 22)
        }
        val allChip = TextView(this).apply {
            text = "All (40)"
            textSize = 13f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(if (activeWallCat == null) Color.parseColor("#111318") else Color.WHITE)
            setPadding(30, 18, 30, 18)
            background = GradientDrawable().apply {
                cornerRadius = 999f
                setColor(if (activeWallCat == null) Color.parseColor("#D0BCFF") else Color.parseColor("#222536"))
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { rightMargin = 14 }
            setOnClickListener { activeWallCat = null; renderScreen() }
        }
        catRow.addView(allChip)
        catRow.addView(TextView(this).apply {
            text = "Pack (80)"
            textSize = 13f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#111318"))
            setPadding(30, 18, 30, 18)
            background = GradientDrawable().apply {
                cornerRadius = 999f
                setColor(Color.parseColor("#A8C7FA"))
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { rightMargin = 14 }
            attachBounce(this)
            setOnClickListener { startActivity(Intent(this@M3V3HubActivity, M3WallpaperGalleryActivity::class.java)) }
        })

        WallCategory.values().forEach { cat ->
            val sel = activeWallCat == cat
            catRow.addView(TextView(this).apply {
                text = cat.label
                textSize = 13f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(if (sel) Color.parseColor("#111318") else Color.WHITE)
                setPadding(30, 18, 30, 18)
                background = GradientDrawable().apply {
                    cornerRadius = 999f
                    setColor(if (sel) Color.parseColor(cat.accentHex) else Color.parseColor("#222536"))
                }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = 14 }
                attachBounce(this)
                setOnClickListener { activeWallCat = cat; renderScreen() }
            })
        }
        catScroll.addView(catRow)
        contentHost.addView(catScroll)

        // 2-column grid of HD wallpaper preview cards
        val grid = GridLayout(this).apply {
            columnCount = 2
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        val list = if (activeWallCat == null) M3WallpaperLibrary.all else M3WallpaperLibrary.all.filter { it.category == activeWallCat }
        list.forEach { spec ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 16, 16, 18)
                background = GradientDrawable().apply {
                    cornerRadius = 40f
                    setColor(Color.parseColor("#191C2A"))
                }
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(8, 8, 8, 16)
                }
            }
            val iv = ImageView(this).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 460).apply {
                    bottomMargin = 12
                }
                background = GradientDrawable().apply {
                    cornerRadius = 28f
                    setColor(Color.parseColor(spec.c1))
                }
                clipToOutline = true
            }
            card.addView(iv)
            worker.execute {
                val bmp = M3WallpaperLibrary.render(this, spec, 270, 600)
                ui.post {
                    if (!isFinishing && !isDestroyed) iv.setImageBitmap(bmp)
                }
            }
            card.addView(TextView(this).apply {
                text = spec.title
                textSize = 14f
                setTextColor(Color.WHITE)
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            })
            card.addView(TextView(this).apply {
                text = spec.category.label
                textSize = 11f
                setTextColor(Color.parseColor(spec.category.accentHex))
                setPadding(0, 2, 0, 10)
            })
            val setBtn = Button(this).apply {
                text = "Apply HD"
                isAllCaps = false
                textSize = 12f
                setTextColor(Color.parseColor("#111318"))
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                background = GradientDrawable().apply {
                    cornerRadius = 999f
                    setColor(Color.parseColor(spec.category.accentHex))
                }
                setOnClickListener { applyWallpaper(spec) }
            }
            attachBounce(setBtn)
            card.addView(setBtn)
            attachBounce(card)
            grid.addView(card)
        }
        contentHost.addView(grid)
    }

    private fun pinWidget(item: FlagshipItem) {
        val awm = AppWidgetManager.getInstance(this)
        val provider = ComponentName(this, item.cls)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && awm.isRequestPinAppWidgetSupported) {
            awm.requestPinAppWidget(provider, null, null)
            Toast.makeText(this, "Pinning ${item.name}…", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Long-press home screen → Widgets → M3 FOR GALAXY", Toast.LENGTH_LONG).show()
        }
    }

    private fun applyWallpaper(spec: WallSpec) {
        Toast.makeText(this, "Rendering ${spec.title} (1080×2400)…", Toast.LENGTH_SHORT).show()
        worker.execute {
            try {
                val bmp = M3WallpaperLibrary.render(this, spec, 1080, 2400)
                WallpaperManager.getInstance(this).setBitmap(bmp)
                ui.post { Toast.makeText(this, "Applied ${spec.title}!", Toast.LENGTH_SHORT).show() }
            } catch (e: Exception) {
                ui.post { Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show() }
            }
        }
    }

    private fun attachBounce(view: View) {
        view.setOnTouchListener { v, ev ->
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(90).start()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.animate().scaleX(1f).scaleY(1f)
                    .setDuration(260).setInterpolator(OvershootInterpolator(2.2f)).start()
            }
            false
        }
    }

    override fun onDestroy() {
        worker.shutdownNow()
        super.onDestroy()
    }
}
