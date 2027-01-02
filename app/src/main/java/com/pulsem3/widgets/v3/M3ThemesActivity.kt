package com.pulsem3.widgets.v3

import android.app.Activity
import android.app.AlertDialog
import android.app.WallpaperManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.concurrent.thread

/**
 * Normie-friendly Material 3 Expressive Themes Gallery for M3 FOR GALAXY.
 * 20 bundled themes with live preview, Auto/Light/Dark override, and 1-tap wallpaper apply.
 */
class M3ThemesActivity : Activity() {

    private var allThemes: List<M3ThemeManager.ThemeSummary> = emptyList()
    private var selectedThemeId: String = "01_aurora_obsidian"
    private var selectedMode: String = "auto"
    private var activeFilter: String = "All"

    private lateinit var scrollRoot: ScrollView
    private lateinit var contentColumn: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        allThemes = M3ThemeManager.getThemes(this)
        selectedThemeId = M3ThemeManager.getActiveThemeId(this)
        selectedMode = M3ThemeManager.getActiveMode(this)
        if (allThemes.none { it.id == selectedThemeId } && allThemes.isNotEmpty()) {
            selectedThemeId = allThemes.first().id
        }

        scrollRoot = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        }
        contentColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(20), dp(16), dp(28))
        }
        scrollRoot.addView(
            contentColumn,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        setContentView(scrollRoot)
        render()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun roundedBg(
        fill: Int,
        radiusDp: Float,
        strokeColor: Int = Color.TRANSPARENT,
        strokeDp: Float = 0f
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(fill)
            cornerRadius = radiusDp * resources.displayMetrics.density
            if (strokeDp > 0f && strokeColor != Color.TRANSPARENT) {
                setStroke((strokeDp * resources.displayMetrics.density).toInt().coerceAtLeast(1), strokeColor)
            }
        }
    }

    private fun makePill(
        label: String,
        bgColor: Int,
        textColor: Int,
        strokeColor: Int = Color.TRANSPARENT,
        strokeDp: Float = 0f,
        padH: Int = 14,
        padV: Int = 8,
        textSizeSp: Float = 13f,
        bold: Boolean = true,
        onClick: (() -> Unit)? = null
    ): TextView {
        return TextView(this).apply {
            text = label
            setTextColor(textColor)
            textSize = textSizeSp
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            gravity = Gravity.CENTER
            setPadding(dp(padH), dp(padV), dp(padH), dp(padV))
            background = roundedBg(bgColor, 999f, strokeColor, strokeDp)
            if (onClick != null) {
                setOnClickListener { onClick() }
            }
        }
    }

    private fun formatShape(raw: String): String {
        return raw.replace("_", " ").split(" ").joinToString(" ") { w ->
            w.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        }
    }

    private fun filteredThemes(): List<M3ThemeManager.ThemeSummary> {
        return when (activeFilter) {
            "Dark" -> allThemes.filter { it.defaultDark }
            "Light" -> allThemes.filter { !it.defaultDark }
            "AMOLED" -> allThemes.filter { it.amoled }
            else -> allThemes
        }
    }

    private fun render() {
        val detail = M3ThemeManager.getThemeDetail(this, selectedThemeId)
        val c = M3ThemeManager.resolveColors(detail, selectedMode)
        val savedId = M3ThemeManager.getActiveThemeId(this)
        val savedMode = M3ThemeManager.getActiveMode(this)
        val isApplied = (savedId == selectedThemeId && savedMode == selectedMode)

        // Tint window bars smoothly to match selected theme preview
        try {
            window.statusBarColor = c.background
            window.navigationBarColor = c.background
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val flags = if (!c.isDark) {
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                } else {
                    0
                }
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility = flags
            }
        } catch (_: Throwable) {
            // Safe ignore on older/custom ROMs
        }

        scrollRoot.setBackgroundColor(c.background)
        contentColumn.removeAllViews()

        // Header Row
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(16))
        }
        header.addView(makePill("← Back", c.surfaceContainerHigh, c.onSurface, padH = 12, padV = 7, textSizeSp = 12f) {
            finish()
        })
        val titleWrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(8), 0)
        }
        titleWrap.addView(TextView(this).apply {
            text = "Themes"
            setTextColor(c.onBackground)
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
        })
        titleWrap.addView(TextView(this).apply {
            text = "${allThemes.size} Material 3 Expressive palettes"
            setTextColor(c.onSurfaceVariant)
            textSize = 12f
        })
        header.addView(titleWrap, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(makePill("Reset", c.surfaceContainer, c.onSurfaceVariant, c.outlineVariant, 1f, padH = 12, padV = 7, textSizeSp = 12f) {
            M3ThemeManager.resetToDefault(this)
            selectedThemeId = M3ThemeManager.getActiveThemeId(this)
            selectedMode = M3ThemeManager.getActiveMode(this)
            Toast.makeText(this, "Reset to Aurora Obsidian", Toast.LENGTH_SHORT).show()
            render()
        })
        contentColumn.addView(header)

        if (allThemes.isEmpty()) {
            contentColumn.addView(TextView(this).apply {
                text = "No themes found in assets/pixel_themes/."
                setTextColor(c.onSurfaceVariant)
                textSize = 14f
                setPadding(dp(12), dp(24), dp(12), dp(24))
                gravity = Gravity.CENTER
            })
            return
        }

        // Live Preview Hero Card
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(c.surfaceContainer, detail.cardRadiusDp, c.outlineVariant, 1f)
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        val heroTop = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val heroTitles = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        heroTitles.addView(TextView(this).apply {
            text = detail.summary.name
            setTextColor(c.onSurface)
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
        })
        val amoledTag = if (detail.summary.amoled) " • AMOLED" else ""
        heroTitles.addView(TextView(this).apply {
            text = "${detail.summary.category} • ${formatShape(detail.summary.shape)}$amoledTag"
            setTextColor(c.onSurfaceVariant)
            textSize = 12f
        })
        heroTop.addView(heroTitles, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        if (isApplied) {
            heroTop.addView(makePill("✓ ACTIVE", c.primaryContainer, c.onPrimaryContainer, padH = 10, padV = 5, textSizeSp = 11f))
        }
        hero.addView(heroTop)

        // Mini Clock + Widget Preview Strip
        val previewRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(14), 0, dp(14))
        }
        val clockStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val clockCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = roundedBg(c.primaryContainer, 22f)
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }
        clockCard.addView(TextView(this).apply {
            text = clockStr
            setTextColor(c.onPrimaryContainer)
            textSize = 28f
            typeface = Typeface.DEFAULT_BOLD
        })
        clockCard.addView(TextView(this).apply {
            text = "Adaptive Clock"
            setTextColor(c.onPrimaryContainer)
            alpha = 0.8f
            textSize = 11f
        })
        previewRow.addView(clockCard, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            rightMargin = dp(10)
        })

        val swatchCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(c.surfaceContainerHigh, 22f, c.outlineVariant, 0.7f)
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }
        swatchCard.addView(TextView(this).apply {
            text = "Palette Tokens"
            setTextColor(c.onSurface)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
        })
        val dots = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(8), 0, 0)
        }
        listOf(c.primary, c.secondary, c.tertiary, c.surfaceVariant).forEach { col ->
            dots.addView(View(this).apply {
                background = roundedBg(col, 999f, c.outline, 0.6f)
            }, LinearLayout.LayoutParams(dp(22), dp(22)).apply {
                rightMargin = dp(8)
            })
        }
        swatchCard.addView(dots)
        previewRow.addView(swatchCard, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
        hero.addView(previewRow)

        // Mode Toggle Pills (Auto / Light / Dark)
        val modeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, dp(14))
        }
        listOf("auto" to "Auto", "light" to "Light", "dark" to "Dark").forEachIndexed { idx, (key, label) ->
            val selected = (selectedMode == key)
            val pill = makePill(
                label = label,
                bgColor = if (selected) c.primary else c.surfaceContainerHigh,
                textColor = if (selected) c.onPrimary else c.onSurfaceVariant,
                padH = 12,
                padV = 7,
                textSizeSp = 12f
            ) {
                selectedMode = key
                render()
            }
            modeRow.addView(pill, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                if (idx < 2) rightMargin = dp(8)
            })
        }
        hero.addView(modeRow)

        // Action Buttons (Apply Theme + Set Wallpaper)
        val actionsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val applyBtn = makePill(
            label = if (isApplied) "Theme Applied" else "Apply Theme",
            bgColor = if (isApplied) c.surfaceContainerHighest else c.primary,
            textColor = if (isApplied) c.onSurface else c.onPrimary,
            padH = 14,
            padV = 12,
            textSizeSp = 14f
        ) {
            M3ThemeManager.applyTheme(this, selectedThemeId, selectedMode)
            Toast.makeText(this, "Applied ${detail.summary.name} (${selectedMode.uppercase()})", Toast.LENGTH_SHORT).show()
            render()
        }
        actionsRow.addView(applyBtn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f).apply {
            rightMargin = dp(10)
        })
        val wallBtn = makePill(
            label = "Set Wallpaper",
            bgColor = c.secondaryContainer,
            textColor = c.onSurface,
            strokeColor = c.outlineVariant,
            strokeDp = 1f,
            padH = 12,
            padV = 12,
            textSizeSp = 13f
        ) {
            showWallpaperApplyDialog(detail)
        }
        actionsRow.addView(wallBtn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        hero.addView(actionsRow)

        contentColumn.addView(hero, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(16)
        })

        // Filter Chips Row
        val chipScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }
        val chipRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, dp(12))
        }
        listOf("All", "Dark", "Light", "AMOLED").forEach { f ->
            val selected = (activeFilter == f)
            val count = when (f) {
                "Dark" -> allThemes.count { it.defaultDark }
                "Light" -> allThemes.count { !it.defaultDark }
                "AMOLED" -> allThemes.count { it.amoled }
                else -> allThemes.size
            }
            val pill = makePill(
                label = "$f ($count)",
                bgColor = if (selected) c.primary else c.surfaceContainerHigh,
                textColor = if (selected) c.onPrimary else c.onSurfaceVariant,
                strokeColor = if (selected) Color.TRANSPARENT else c.outlineVariant,
                strokeDp = if (selected) 0f else 1f,
                padH = 14,
                padV = 8,
                textSizeSp = 12f
            ) {
                activeFilter = f
                render()
            }
            chipRow.addView(pill, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                rightMargin = dp(8)
            })
        }
        chipScroll.addView(chipRow)
        contentColumn.addView(chipScroll)

        // 2-Column Theme Grid
        val items = filteredThemes()
        var i = 0
        while (i < items.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            row.addView(buildThemeCard(items[i], savedId, c), LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                rightMargin = dp(6)
            })
            if (i + 1 < items.size) {
                row.addView(buildThemeCard(items[i + 1], savedId, c), LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    leftMargin = dp(6)
                })
            } else {
                row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f).apply {
                    leftMargin = dp(6)
                })
            }
            contentColumn.addView(row, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(12)
            })
            i += 2
        }
    }

    private fun buildThemeCard(
        item: M3ThemeManager.ThemeSummary,
        savedId: String,
        parentColors: M3ThemeManager.ThemeColors
    ): View {
        val isSelected = (item.id == selectedThemeId)
        val isActive = (item.id == savedId)
        val itemDetail = M3ThemeManager.getThemeDetail(this, item.id)
        val ic = M3ThemeManager.resolveColors(itemDetail, if (selectedMode == "auto") "auto" else selectedMode)

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(
                fill = ic.surfaceContainer,
                radiusDp = 22f,
                strokeColor = if (isSelected) parentColors.primary else ic.outlineVariant,
                strokeDp = if (isSelected) 2.2f else 1f
            )
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setOnClickListener {
                selectedThemeId = item.id
                render()
                scrollRoot.smoothScrollTo(0, 0)
            }

            // Top color strip + badge
            val top = LinearLayout(this@M3ThemesActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            listOf(item.seed, item.secondary, item.tertiary).forEach { col ->
                top.addView(View(this@M3ThemesActivity).apply {
                    background = roundedBg(col, 999f)
                }, LinearLayout.LayoutParams(dp(18), dp(18)).apply {
                    rightMargin = dp(5)
                })
            }
            top.addView(View(this@M3ThemesActivity), LinearLayout.LayoutParams(0, 1, 1f))
            if (isActive) {
                top.addView(makePill("✓", ic.primary, ic.onPrimary, padH = 6, padV = 2, textSizeSp = 10f))
            }
            addView(top)

            addView(TextView(this@M3ThemesActivity).apply {
                text = item.name
                setTextColor(ic.onSurface)
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
                maxLines = 1
                setPadding(0, dp(10), 0, dp(2))
            })
            addView(TextView(this@M3ThemesActivity).apply {
                text = "${item.category} • ${if (item.defaultDark) "Dark" else "Light"}"
                setTextColor(ic.onSurfaceVariant)
                textSize = 11f
                maxLines = 1
            })
            addView(TextView(this@M3ThemesActivity).apply {
                text = "Shape: ${formatShape(item.shape)}"
                setTextColor(ic.onSurfaceVariant)
                alpha = 0.8f
                textSize = 10f
                maxLines = 1
                setPadding(0, dp(4), 0, 0)
            })
        }
    }

    private fun showWallpaperApplyDialog(detail: M3ThemeManager.ThemeDetail) {
        val options = arrayOf("Home screen", "Lock screen", "Both screens")
        AlertDialog.Builder(this)
            .setTitle("Set ${detail.summary.name} wallpaper")
            .setItems(options) { _, which ->
                Toast.makeText(this, "Applying wallpaper…", Toast.LENGTH_SHORT).show()
                thread {
                    val bmp = M3ThemeManager.loadThemeWallpaperBitmap(this, detail)
                    if (bmp == null) {
                        runOnUiThread {
                            Toast.makeText(this, "Could not load theme wallpaper", Toast.LENGTH_SHORT).show()
                        }
                        return@thread
                    }
                    try {
                        val wm = WallpaperManager.getInstance(this)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            when (which) {
                                0 -> wm.setBitmap(bmp, null, true, WallpaperManager.FLAG_SYSTEM)
                                1 -> wm.setBitmap(bmp, null, true, WallpaperManager.FLAG_LOCK)
                                else -> {
                                    wm.setBitmap(bmp, null, true, WallpaperManager.FLAG_SYSTEM)
                                    wm.setBitmap(bmp, null, true, WallpaperManager.FLAG_LOCK)
                                }
                            }
                        } else {
                            wm.setBitmap(bmp)
                        }
                        runOnUiThread {
                            Toast.makeText(this, "Wallpaper applied!", Toast.LENGTH_SHORT).show()
                        }
                    } catch (t: Throwable) {
                        runOnUiThread {
                            Toast.makeText(this, "Failed: ${t.message ?: "error"}", Toast.LENGTH_SHORT).show()
                        }
                    } finally {
                        try { bmp.recycle() } catch (_: Throwable) {}
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
