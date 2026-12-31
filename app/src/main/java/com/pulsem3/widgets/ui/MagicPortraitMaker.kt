package com.pulsem3.widgets.ui

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class PortraitShape(val label: String) {
    OVAL("Oval"),
    SQUIRCLE("Squircle"),
    ARCH("Arch"),
    CLOVER("Clover"),
    SCALLOP("Scallop"),
    HEXAGON("Hexagon")
}

private val portraitBackdrops = listOf(
    "Ochre Gold" to AndroidColor.parseColor("#6E5400"),
    "Pixel Blue" to AndroidColor.parseColor("#2B5B84"),
    "Terracotta" to AndroidColor.parseColor("#8C4327"),
    "Sage Olive" to AndroidColor.parseColor("#4F5D3B"),
    "Plum Slate" to AndroidColor.parseColor("#514559"),
    "AMOLED Black" to AndroidColor.parseColor("#000000"),
    "Mint Deep" to AndroidColor.parseColor("#004D40"),
    "Berry Rose" to AndroidColor.parseColor("#6D2C46")
)

private fun buildShapePath(shape: PortraitShape, cx: Float, cy: Float, r: Float): Path {
    val path = Path()
    when (shape) {
        PortraitShape.OVAL -> {
            path.addOval(RectF(cx - r * 0.88f, cy - r * 1.08f, cx + r * 0.88f, cy + r * 1.08f), Path.Direction.CW)
        }
        PortraitShape.SQUIRCLE -> {
            path.addRoundRect(RectF(cx - r, cy - r, cx + r, cy + r), r * 0.42f, r * 0.42f, Path.Direction.CW)
        }
        PortraitShape.ARCH -> {
            val rect = RectF(cx - r * 0.90f, cy - r * 1.05f, cx + r * 0.90f, cy + r * 1.05f)
            val topR = r * 0.90f
            val botR = r * 0.22f
            path.addRoundRect(
                rect,
                floatArrayOf(topR, topR, topR, topR, botR, botR, botR, botR),
                Path.Direction.CW
            )
        }
        PortraitShape.CLOVER -> {
            val steps = 180
            for (i in 0..steps) {
                val a = (2.0 * PI * i) / steps
                val rad = r * (0.86f + 0.16f * cos(4 * a).toFloat())
                val x = cx + rad * cos(a).toFloat()
                val y = cy + rad * sin(a).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
        }
        PortraitShape.SCALLOP -> {
            val steps = 240
            for (i in 0..steps) {
                val a = (2.0 * PI * i) / steps
                val rad = r * (0.90f + 0.09f * cos(10 * a).toFloat())
                val x = cx + rad * cos(a).toFloat()
                val y = cy + rad * sin(a).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
        }
        PortraitShape.HEXAGON -> {
            for (i in 0..5) {
                val a = Math.toRadians((i * 60 - 30).toDouble())
                val x = cx + r * cos(a).toFloat()
                val y = cy + r * sin(a).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
        }
    }
    return path
}

private fun renderMagicPortrait(
    source: Bitmap?,
    bgColor: Int,
    shape: PortraitShape,
    scalePercent: Float,
    width: Int,
    height: Int
): Bitmap {
    val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    canvas.drawColor(bgColor)

    val cx = width / 2f
    val cy = height * 0.44f
    val r = width * (0.28f + 0.16f * scalePercent.coerceIn(0f, 1f))
    val shapePath = buildShapePath(shape, cx, cy, r)

    // Soft tonal accent halo behind the shape
    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        alpha = 26
        style = Paint.Style.FILL
    }
    canvas.save()
    canvas.scale(1.06f, 1.06f, cx, cy)
    canvas.drawPath(shapePath, haloPaint)
    canvas.restore()

    if (source == null) {
        val placeholderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            alpha = 45
            style = Paint.Style.FILL
        }
        canvas.drawPath(shapePath, placeholderPaint)
        return out
    }

    // Draw photo clipped cleanly inside the chosen Expressive shape
    val layerId = canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), null)
    val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.FILL
    }
    canvas.drawPath(shapePath, maskPaint)

    val srcPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
    }

    // Center-crop source bitmap over the shape bounds
    val bounds = RectF()
    shapePath.computeBounds(bounds, true)
    val scale = maxOf(bounds.width() / source.width, bounds.height() / source.height)
    val dx = bounds.centerX() - (source.width * scale) / 2f
    val dy = bounds.centerY() - (source.height * scale) / 2f
    val matrix = Matrix().apply {
        setScale(scale, scale)
        postTranslate(dx, dy)
    }
    canvas.drawBitmap(source, matrix, srcPaint)
    canvas.restoreToCount(layerId)

    return out
}

private fun decodeUriBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
    return try {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, boundsOpts)
        }
        var sample = 1
        while (maxOf(boundsOpts.outWidth, boundsOpts.outHeight) / sample > maxDim) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        }
    } catch (_: Exception) {
        null
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MagicPortraitTab(padding: PaddingValues) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedShape by remember { mutableStateOf(PortraitShape.OVAL) }
    var selectedBackdropIdx by remember { mutableIntStateOf(0) }
    var shapeScale by remember { mutableFloatStateOf(0.55f) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedUri = uri
    }

    val sourcePreview by produceState<Bitmap?>(initialValue = null, pickedUri) {
        value = pickedUri?.let { uri ->
            withContext(Dispatchers.IO) { decodeUriBitmap(context, uri, 900) }
        }
    }

    val renderedPreview by produceState<Bitmap?>(
        initialValue = null,
        sourcePreview,
        selectedShape,
        selectedBackdropIdx,
        shapeScale
    ) {
        val bg = portraitBackdrops[selectedBackdropIdx].second
        value = withContext(Dispatchers.Default) {
            renderMagicPortrait(sourcePreview, bg, selectedShape, shapeScale, 540, 1200)
        }
    }

    fun applyPortrait(flags: Int) {
        val uri = pickedUri
        if (uri == null) {
            Toast.makeText(context, "Pick a photo first!", Toast.LENGTH_SHORT).show()
            return
        }
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                try {
                    val hiRes = decodeUriBitmap(context, uri, 1600) ?: return@withContext false
                    val bg = portraitBackdrops[selectedBackdropIdx].second
                    val wall = renderMagicPortrait(hiRes, bg, selectedShape, shapeScale, 1080, 2400)
                    val wm = WallpaperManager.getInstance(context)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        wm.setBitmap(wall, null, true, flags)
                    } else {
                        wm.setBitmap(wall)
                    }
                    wall.recycle()
                    hiRes.recycle()
                    true
                } catch (_: Exception) {
                    false
                }
            }
            Toast.makeText(
                context,
                if (ok) "Magic Portrait wallpaper applied!" else "Couldn't apply wallpaper",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = padding.calculateTopPadding() + 14.dp,
            bottom = padding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Magic Portrait Maker", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Upload any photo • Expressive shape + color backdrop",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Live 9:20 wallpaper preview card
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(196.dp)
                        .aspectRatio(9f / 20f)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(portraitBackdrops[selectedBackdropIdx].second))
                        .border(2.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(28.dp))
                        .clickable {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (renderedPreview != null) {
                        Image(
                            bitmap = renderedPreview!!.asImageBitmap(),
                            contentDescription = "Magic Portrait preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    if (pickedUri == null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Filled.AddPhotoAlternate,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("Tap to pick photo", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Controls card
        item {
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (pickedUri == null) "Choose Photo" else "Change Photo")
                    }

                    Text("Frame Shape", fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PortraitShape.entries.forEach { shape ->
                            FilterChip(
                                selected = selectedShape == shape,
                                onClick = { selectedShape = shape },
                                label = { Text(shape.label) }
                            )
                        }
                    }

                    Text("Backdrop Color", fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        portraitBackdrops.forEachIndexed { idx, (_, colorInt) ->
                            val isSel = idx == selectedBackdropIdx
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(colorInt))
                                    .border(
                                        width = if (isSel) 3.dp else 1.dp,
                                        color = if (isSel) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.5f),
                                        shape = CircleShape
                                    )
                                    .clickable { selectedBackdropIdx = idx }
                            )
                        }
                    }

                    Text("Shape Size", fontWeight = FontWeight.Bold)
                    Slider(
                        value = shapeScale,
                        onValueChange = { shapeScale = it },
                        valueRange = 0f..1f
                    )
                }
            }
        }

        // Apply buttons
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { applyPortrait(WallpaperManager.FLAG_SYSTEM) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Home") }
                    Button(
                        onClick = { applyPortrait(WallpaperManager.FLAG_LOCK) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Lock") }
                    Button(
                        onClick = { applyPortrait(WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Both") }
                }
            }
        }
    }
}
