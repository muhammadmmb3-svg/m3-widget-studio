package com.pulsem3.widgets.v3

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Native 28 Adaptive Clock Widgets Studio.
 * Shows the exact Canvas bitmap that lands on your home screen, with 1-tap + Add pinning.
 */
class M3ClockStudioActivity : Activity() {

    private var useMaterialYou = true
    private lateinit var listHost: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#10121B"))
        }

        // Header
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(22), dp(16), dp(12))
        }

        val back = TextView(this).apply {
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
        }

        val titleBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        titleBox.addView(TextView(this).apply {
            text = "Adaptive Clocks (28)"
            textSize = 20f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.WHITE)
        })
        titleBox.addView(TextView(this).apply {
            text = "Real home-screen widgets • Tap + Add to pin"
            textSize = 12f
            setTextColor(Color.parseColor("#B8C0E0"))
        })

        val modeChip = TextView(this).apply {
            text = "M3 Sync"
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(Color.parseColor("#111318"))
            setPadding(dp(14), dp(8), dp(14), dp(8))
            background = GradientDrawable().apply {
                cornerRadius = 999f
                setColor(Color.parseColor("#D0BCFF"))
            }
            attachBounce(this)
            setOnClickListener {
                useMaterialYou = !useMaterialYou
                text = if (useMaterialYou) "M3 Sync" else "Classic"
                (background as GradientDrawable).setColor(
                    if (useMaterialYou) Color.parseColor("#D0BCFF") else Color.parseColor("#A8C7FA")
                )
                renderClocks()
            }
        }

        header.addView(back)
        header.addView(titleBox)
        header.addView(modeChip)
        root.addView(header)

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        listHost = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(6), dp(16), dp(28))
        }
        scroll.addView(listHost)
        root.addView(scroll)

        setContentView(root)
        renderClocks()
    }

    private fun renderClocks() {
        listHost.removeAllViews()
        M3AdaptiveClocks.ALL.forEach { spec ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(14), dp(14), dp(12))
                background = GradientDrawable().apply {
                    cornerRadius = dp(24).toFloat()
                    setColor(Color.parseColor("#191C2A"))
                }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(12) }
            }
            attachBounce(card)

            val preview = ImageView(this).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(112)
                )
                setImageBitmap(
                    M3AdaptiveClockRenderer.render(
                        this@M3ClockStudioActivity,
                        spec.id,
                        720,
                        280,
                        useMaterialYou = useMaterialYou
                    )
                )
            }

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(4), dp(8), dp(2), 0)
            }

            val meta = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            meta.addView(TextView(this).apply {
                text = spec.name
                textSize = 15f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(Color.WHITE)
            })
            meta.addView(TextView(this).apply {
                text = if (spec.stacked) "Stacked • Tap widget to cycle styles" else "${spec.fontFamily} • Tap widget to cycle"
                textSize = 11f
                setTextColor(Color.parseColor("#9DA5C2"))
            })

            val addBtn = TextView(this).apply {
                text = "+ Add"
                textSize = 13f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
                setTextColor(Color.parseColor("#111318"))
                setPadding(dp(18), dp(9), dp(18), dp(9))
                background = GradientDrawable().apply {
                    cornerRadius = 999f
                    setColor(Color.parseColor("#A8C7FA"))
                }
                attachBounce(this)
                setOnClickListener { pinClockWidget(spec) }
            }

            row.addView(meta)
            row.addView(addBtn)
            card.addView(preview)
            card.addView(row)
            listHost.addView(card)
        }
    }

    private fun pinClockWidget(spec: M3AdaptiveClocks.ClockSpec) {
        M3AdaptiveClockWidgetProvider.setPendingClockId(this, spec.id)
        val awm = AppWidgetManager.getInstance(this)
        val cn = ComponentName(this, M3AdaptiveClockWidgetProvider::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && awm.isRequestPinAppWidgetSupported) {
            awm.requestPinAppWidget(cn, null, null)
            Toast.makeText(this, "Pinning ${spec.name} clock widget…", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Add 'M3 Adaptive Clock' from your launcher widget picker", Toast.LENGTH_LONG).show()
        }
    }

    private fun attachBounce(view: android.view.View) {
        view.setOnTouchListener { v, e ->
            when (e.action) {
                android.view.MotionEvent.ACTION_DOWN ->
                    v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90).start()
                android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL ->
                    v.animate().scaleX(1f).scaleY(1f).setDuration(260)
                        .setInterpolator(OvershootInterpolator(2.2f)).start()
            }
            false
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
