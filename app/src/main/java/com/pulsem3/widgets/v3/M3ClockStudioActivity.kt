package com.pulsem3.widgets.v3

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Interactive 28 Adaptive Digital Clocks Studio screen.
 * Syncs automatically with the device's Material You system_accent1 seed color.
 */
class M3ClockStudioActivity : Activity() {

    private var webView: WebView? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val isDark = (resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES

        val bg = if (isDark) Color.parseColor("#0F0E13") else Color.parseColor("#F7F2FA")
        val fg = if (isDark) Color.parseColor("#F5EFF7") else Color.parseColor("#1D1B20")
        val chipBg = if (isDark) Color.parseColor("#2B2930") else Color.parseColor("#E8DEF8")

        val seedHex = M3AdaptiveClocks.resolveMaterialYouSeedHex(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(18), dp(14), dp(12))
        }

        val backBtn = TextView(this).apply {
            text = "←"
            textSize = 20f
            setTextColor(fg)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(chipBg)
            }
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(40))
            setOnClickListener { finish() }
        }

        val titleWrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val title = TextView(this).apply {
            text = "Adaptive Clocks"
            textSize = 20f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(fg)
        }

        val subtitle = TextView(this).apply {
            text = "28 styles • Live Material You ($seedHex) • Tap any clock"
            textSize = 12f
            setTextColor(if (isDark) Color.parseColor("#CAC4D0") else Color.parseColor("#49454F"))
        }

        titleWrap.addView(title)
        titleWrap.addView(subtitle)

        val syncBtn = TextView(this).apply {
            text = "Sync"
            textSize = 12f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(fg)
            setPadding(dp(14), dp(8), dp(14), dp(8))
            background = GradientDrawable().apply {
                cornerRadius = dp(20).toFloat()
                setColor(chipBg)
            }
            setOnClickListener {
                val freshHex = M3AdaptiveClocks.resolveMaterialYouSeedHex(this@M3ClockStudioActivity)
                webView?.evaluateJavascript(
                    "if(typeof setSeed==='function'){setSeed('$freshHex');seed.value='$freshHex';}",
                    null
                )
            }
        }

        header.addView(backBtn)
        header.addView(titleWrap)
        header.addView(syncBtn)
        root.addView(header)

        val wv = WebView(this).apply {
            setBackgroundColor(Color.TRANSPARENT)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    view?.evaluateJavascript(
                        "if(typeof setSeed==='function'){setSeed('$seedHex');if(window.seed)seed.value='$seedHex';}",
                        null
                    )
                }
            }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        webView = wv
        root.addView(wv)
        setContentView(root)

        wv.loadUrl("file:///android_asset/digital_clocks.html")
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        webView?.destroy()
        webView = null
        super.onDestroy()
    }
}
