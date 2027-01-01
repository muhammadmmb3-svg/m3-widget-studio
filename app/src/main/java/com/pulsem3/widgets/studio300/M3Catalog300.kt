package com.pulsem3.widgets.studio300

import android.content.Context
import org.json.JSONArray

data class M3WidgetSpec(
    val id: String,
    val family: String,
    val label: String,
    val variant: String,
    val aspect: String,
    val shape: String,
    val indicator: String,
    val isDark: Boolean,
    val bgHex: String,
    val blobHex: String,
    val fgHex: String,
    val dimHex: String,
    val accentHex: String
)

object M3Catalog300 {
    @Volatile
    private var cached: List<M3WidgetSpec>? = null

    fun all(context: Context): List<M3WidgetSpec> {
        cached?.let { return it }
        val text = context.assets.open("m3_catalog_300.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(text)
        val out = ArrayList<M3WidgetSpec>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(
                M3WidgetSpec(
                    id = o.getString("id"),
                    family = o.getString("family"),
                    label = o.getString("label"),
                    variant = o.getString("variant"),
                    aspect = o.getString("aspect"),
                    shape = o.getString("shape"),
                    indicator = o.getString("indicator"),
                    isDark = o.getBoolean("isDark"),
                    bgHex = o.getString("bgHex"),
                    blobHex = o.getString("blobHex"),
                    fgHex = o.getString("fgHex"),
                    dimHex = o.getString("dimHex"),
                    accentHex = o.getString("accentHex")
                )
            )
        }
        cached = out
        return out
    }

    fun byId(context: Context, id: String): M3WidgetSpec =
        all(context).firstOrNull { it.id == id } ?: all(context).first()

    fun byAspect(context: Context, aspect: String): List<M3WidgetSpec> =
        all(context).filter { it.aspect == aspect }

    fun families(context: Context): List<String> =
        all(context).map { it.family }.distinct()
}
