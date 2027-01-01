package com.pulsem3.widgets.studio300

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.pulsem3.widgets.R

abstract class BaseM3StudioWidget(
    private val defaultSpecId: String,
    private val aspect: String,
    private val renderW: Int,
    private val renderH: Int
) : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_BUMP) {
            val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            val family = intent.getStringExtra(EXTRA_FAMILY) ?: return
            if (family in setOf("chai", "water", "steps", "habit")) {
                M3LiveData300.bumpCounter(context, family, if (family == "steps") 500 else 1)
            } else {
                // Tap cycles to next widget design in the same aspect ratio!
                val pool = M3Catalog300.byAspect(context, aspect)
                val cur = M3LiveData300.getSelectedId(context, id, defaultSpecId)
                val idx = pool.indexOfFirst { it.id == cur }
                val next = pool[(idx + 1).mod(pool.size)]
                M3LiveData300.saveSelectedId(context, id, next.id)
            }
            if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                updateOne(context, AppWidgetManager.getInstance(context), id)
            }
        }
    }

    private fun updateOne(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
        val specId = M3LiveData300.getSelectedId(context, appWidgetId, defaultSpecId)
        val spec = M3Catalog300.byId(context, specId)
        val data = M3LiveData300.read(context, spec.family)
        val bmp = M3WidgetRenderer300.render(spec, data, renderW, renderH)
        val rv = RemoteViews(context.packageName, R.layout.widget_m3_studio_300)
        rv.setImageViewBitmap(R.id.m3_studio_image, bmp)

        val tap = Intent(context, this::class.java).apply {
            action = ACTION_BUMP
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(EXTRA_FAMILY, spec.family)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            appWidgetId,
            tap,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        rv.setOnClickPendingIntent(R.id.m3_studio_image, pi)
        manager.updateAppWidget(appWidgetId, rv)
    }

    companion object {
        const val ACTION_BUMP = "com.pulsem3.widgets.STUDIO300_TAP"
        const val EXTRA_FAMILY = "family"
    }
}

class M3StudioSquareWidget : BaseM3StudioWidget("001", "square", 640, 640)
class M3StudioWideWidget : BaseM3StudioWidget("002", "wide", 960, 480)
class M3StudioTallWidget : BaseM3StudioWidget("004", "tall", 480, 800)
