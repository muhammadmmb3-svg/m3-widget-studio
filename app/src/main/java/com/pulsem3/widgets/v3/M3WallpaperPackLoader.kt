package com.pulsem3.widgets.v3

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory

/**
 * Loads bundled wallpaper images recursively from app/src/main/assets/wallpapers_80/.
 * Supports category subfolders such as Abstract/01_aurora.jpg automatically.
 */
object M3WallpaperPackLoader {

    const val ASSET_DIR = "wallpapers_80"

    data class AssetWallpaper(
        val category: String,
        val title: String,
        val assetPath: String
    )

    private fun isImage(name: String): Boolean {
        val lower = name.lowercase()
        return lower.endsWith(".webp") || lower.endsWith(".jpg") ||
            lower.endsWith(".jpeg") || lower.endsWith(".png")
    }

    private fun prettify(fileName: String): String {
        return fileName
            .substringBeforeLast('.')
            .replace(Regex("^\\d+_"), "")
            .replace('_', ' ')
            .split(' ')
            .filter { it.isNotBlank() }
            .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
    }

    fun listAll(context: Context): List<AssetWallpaper> {
        val out = mutableListOf<AssetWallpaper>()
        try {
            val top = context.assets.list(ASSET_DIR)?.sorted() ?: return emptyList()
            for (entry in top) {
                val path = "$ASSET_DIR/$entry"
                if (isImage(entry)) {
                    out.add(AssetWallpaper("Collection", prettify(entry), path))
                } else {
                    val nested = context.assets.list(path)?.sorted().orEmpty()
                    for (file in nested) {
                        if (isImage(file)) {
                            out.add(AssetWallpaper(entry, prettify(file), "$path/$file"))
                        }
                    }
                }
            }
        } catch (_: Throwable) {
        }
        return out
    }

    fun loadBitmap(context: Context, assetPath: String, maxDim: Int = 720): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.assets.open(assetPath).use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sample = 1
            while (bounds.outWidth / sample > maxDim * 2 || bounds.outHeight / sample > maxDim * 2) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.assets.open(assetPath).use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        } catch (_: Throwable) {
            null
        }
    }
}
