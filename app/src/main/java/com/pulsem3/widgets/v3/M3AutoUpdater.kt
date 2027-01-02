package com.pulsem3.widgets.v3

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * Lightweight GitHub Releases auto-update checker for M3 FOR GALAXY.
 * Checks releases/latest silently on launch (throttled to once every 6 hours).
 * Opens the direct APK download URL in the browser (no REQUEST_INSTALL_PACKAGES needed).
 */
object M3AutoUpdater {

    private const val API_URL = "https://api.github.com/repos/muhammadmmb3-svg/m3-widget-studio/releases/latest"
    private const val PREFS = "m3_auto_updater"
    private const val KEY_LAST_CHECK = "last_check_ms"
    private const val INTERVAL_MS = 6L * 60L * 60L * 1000L

    private val pool = Executors.newSingleThreadExecutor()
    private val ui = Handler(Looper.getMainLooper())

    fun check(activity: Activity, force: Boolean = false) {
        val prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        if (!force && now - prefs.getLong(KEY_LAST_CHECK, 0L) < INTERVAL_MS) return
        prefs.edit().putLong(KEY_LAST_CHECK, now).apply()

        val currentVersion = try {
            @Suppress("DEPRECATION")
            activity.packageManager.getPackageInfo(activity.packageName, 0).versionName ?: "0.0.0"
        } catch (_: Throwable) {
            "0.0.0"
        }

        pool.execute {
            try {
                val conn = (URL(API_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 7000
                    readTimeout = 7000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "M3-FOR-GALAXY/$currentVersion")
                }
                if (conn.responseCode != 200) {
                    if (force) ui.post {
                        Toast.makeText(activity, "Could not check for updates right now.", Toast.LENGTH_SHORT).show()
                    }
                    return@execute
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val tag = json.optString("tag_name", "").trim()
                val title = json.optString("name", tag)
                val notes = json.optString("body", "").take(700)
                val htmlUrl = json.optString("html_url", "https://github.com/muhammadmmb3-svg/m3-widget-studio/releases/latest")

                var apkUrl = htmlUrl
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val a = assets.getJSONObject(i)
                        if (a.optString("name").lowercase().endsWith(".apk")) {
                            apkUrl = a.optString("browser_download_url", htmlUrl)
                            break
                        }
                    }
                }

                if (isNewer(tag, currentVersion)) {
                    ui.post {
                        if (activity.isFinishing || activity.isDestroyed) return@post
                        AlertDialog.Builder(activity)
                            .setTitle("Update Available: $tag")
                            .setMessage("$title\n\nInstalled: v$currentVersion\n\n$notes")
                            .setPositiveButton("Download APK") { _, _ ->
                                activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl)))
                            }
                            .setNegativeButton("Later", null)
                            .show()
                    }
                } else if (force) {
                    ui.post {
                        Toast.makeText(activity, "You're on the latest version (v$currentVersion).", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (_: Throwable) {
                if (force) ui.post {
                    Toast.makeText(activity, "Offline — couldn't check updates.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun isNewer(remoteTag: String, localVer: String): Boolean {
        val r = remoteTag.trimStart('v', 'V').split('.').map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val l = localVer.trimStart('v', 'V').split('.').map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val maxLen = maxOf(r.size, l.size)
        for (i in 0 until maxLen) {
            val rv = r.getOrElse(i) { 0 }
            val lv = l.getOrElse(i) { 0 }
            if (rv != lv) return rv > lv
        }
        return false
    }
}
