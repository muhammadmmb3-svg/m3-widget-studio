package com.pulsem3.widgets.v3

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory

/**
 * Loads bundled custom wallpaper images from app/src/main/assets/wallpapers_80/
 * without hardcoding filenames. Returns empty list gracefully if not yet dropped in.
 */
object M3WallpaperPackLoader {

    const val ASSET_DIR = "wallpapers_80"

    fun listAssetWallpapers(context: Context): List<String> {
        return try {
            context.assets.list(ASSET_DIR)
                ?.filter { name ->
                    val lower = name.lowercase()
                    lower.endsWith(".webp") || lower.endsWith(".jpg") ||
                        lower.endsWith(".jpeg") || lower.endsWith(".png")
                }
                ?.sorted()
                ?: emptyList()
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun loadBitmap(context: Context, fileName: String, maxDim: Int = 1080): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.assets.open("$ASSET_DIR/$fileName").use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sample = 1
            while (bounds.outWidth / sample > maxDim * 2 || bounds.outHeight / sample > maxDim * 2) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.assets.open("$ASSET_DIR/$fileName").use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        } catch (_: Throwable) {
            null
        }
    }
}
