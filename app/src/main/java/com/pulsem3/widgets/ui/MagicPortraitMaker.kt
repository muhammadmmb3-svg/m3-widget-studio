package com.pulsem3.widgets.ui

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class PortraitShape(val label: String) {
    ARCH("Arch"),
    OVAL("Oval"),
    CLOVER("Clover"),
    SCALLOP("Scallop"),
    SQUIRCLE("Squircle"),
    HEXAGON("Hexagon")
}

private data class PortraitPalette(
    val name: String,
    val topHex: String,
    val bottomHex: String,
    val glowHex: String,
    val rimHex: String
)

private val portraitPalettes = listOf(
    PortraitPalette("Electric Cobalt", "#0F2B6B", "#1A73E8", "#64B5F6", "#D2E3FC"),
    PortraitPalette("Coral Sunset", "#5C1428", "#FF5733", "#FFB74D", "#FFE0B2"),
    PortraitPalette("Emerald Glow", "#00332C", "#00BFA5", "#69F0AE", "#B9F6CA"),
    PortraitPalette("Royal Violet", "#2B0C59", "#7C4DFF", "#E040FB", "#EDE7F6"),
    PortraitPalette("Solar Amber", "#4A2C00", "#FF9800", "#FFE57F", "#FFF8E1"),
    PortraitPalette("Cyber Berry", "#3D0A38", "#E91E63", "#FF80AB", "#FCE4EC"),
    PortraitPalette("Mint Aurora", "#003B46", "#00ACC1", "#84FFFF", "#E0F7FA"),
    PortraitPalette("AMOLED Neon", "#000000", "#0A0E17", "#7C4DFF", "#80D8FF")
)

private fun buildShapePath(shape: PortraitShape, cx: Float, cy: Float, r: Float): Path {
    val path = Path()
    when (shape) {
        PortraitShape.OVAL -> {
            path.addOval(
                RectF(cx - r * 0.86f, cy - r * 1.10f, cx + r * 0.86f, cy + r * 1.10f),
                Path.Direction.CW
            )
        }
        PortraitShape.SQUIRCLE -> {
            path.addRoundRect(
                RectF(cx - r * 0.96f, cy - r * 0.96f, cx + r * 0.96f, cy + r * 0.96f),
                r * 0.44f, r * 0.44f, Path.Direction.CW
            )
        }
        PortraitShape.ARCH -> {
            val rect = RectF(cx - r * 0.88f, cy - r * 1.10f, cx + r * 0.88f, cy + r * 1.10f)
            val topR = r * 0.88f
            val botR = r * 0.24f
            path.addRoundRect(
                rect,
                floatArrayOf(topR, topR, topR, topR, botR, botR, botR, botR),
                Path.Direction.CW
            )
        }
        PortraitShape.CLOVER -> {
            val steps = 200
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
                val rad = r * (0.90f + 0.085f * cos(12 * a).toFloat())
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
    palette: PortraitPalette,
    shape: PortraitShape,
    scalePercent: Float,
    showSoftGlow: Boolean,
    width: Int,
    height: Int
): Bitmap {
    val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)

    val topColor = AndroidColor.parseColor(palette.topHex)
    val bottomColor = AndroidColor.parseColor(palette.bottomHex)
    val glowColor = AndroidColor.parseColor(palette.glowHex)
    val rimColor = AndroidColor.parseColor(palette.rimHex)

    // 1. Rich diagonal linear backdrop gradient (Pixel Magic Portrait style)
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, 0f, width * 0.6f, height.toFloat(),
            intArrayOf(topColor, bottomColor, topColor),
            floatArrayOf(0f, 0.58f, 1f),
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    val cx = width / 2f
    val cy = height * 0.55f
    val r = width * (0.31f + 0.14f * scalePercent.coerceIn(0f, 1f))

    // 2. Radiant ambient orb glow behind the cutout
    if (showSoftGlow) {
        val orbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy - r * 0.15f, r * 1.9f,
                intArrayOf(
                    AndroidColor.argb(145, AndroidColor.red(glowColor), AndroidColor.green(glowColor), AndroidColor.blue(glowColor)),
                    AndroidColor.argb(40, AndroidColor.red(glowColor), AndroidColor.green(glowColor), AndroidColor.blue(glowColor)),
                    AndroidColor.TRANSPARENT
                ),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy - r * 0.15f, r * 1.9f, orbPaint)
    }

    val shapePath = buildShapePath(shape, cx, cy, r)

    // 3. Soft outer translucent glass halo
    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = rimColor
        alpha = 0
        style = Paint.Style.FILL
    }
    canvas.save()
    canvas.scale(1.06f, 1.06f, cx, cy)
    canvas.drawPath(shapePath, haloPaint)
    canvas.restore()

    // 4. Subtle offset depth shadow
    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.BLACK
        alpha = 0
        style = Paint.Style.FILL
    }
    canvas.save()
    canvas.translate(0f, width * 0.022f)
    canvas.drawPath(shapePath, shadowPaint)
    canvas.restore()

    // 5. Cutout photo or soft placeholder silhouette
    if (source == null) {
        val phPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cx - r, cy - r, cx + r, cy + r,
                AndroidColor.argb(120, 255, 255, 255),
                AndroidColor.argb(45, 255, 255, 255),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(shapePath, phPaint)
    } else {
        val layerId = canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), null)
        val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            style = Paint.Style.FILL
        }
        canvas.drawPath(shapePath, maskPaint)

        val srcPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        }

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
    }

    // 6. Crisp Pixel-style inner rim highlight
    val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = rimColor
        alpha = 185
        style = Paint.Style.STROKE
        strokeWidth = (width * 0.008f).coerceAtLeast(3f)
    }
    canvas.drawPath(shapePath, rimPaint)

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
    var selectedShape by remember { mutableStateOf(PortraitShape.ARCH) }
    var selectedPaletteIdx by remember { mutableIntStateOf(0) }
    var shapeScale by remember { mutableFloatStateOf(0.55f) }
    var showSoftGlow by remember { mutableStateOf(false) }
    var showClockOverlay by remember { mutableStateOf(true) }

    val palette = portraitPalettes[selectedPaletteIdx]
    val accentColor by animateColorAsState(
        targetValue = Color(AndroidColor.parseColor(palette.glowHex)),
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "accent"
    )

    val pulseTransition = rememberInfiniteTransition(label = "glowPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.992f,
        targetValue = 1.012f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val shapeBounce by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "bounce"
    )

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) pickedUri = uri }

    val sourcePreview by produceState<Bitmap?>(initialValue = null, pickedUri) {
        value = pickedUri?.let { uri ->
            withContext(Dispatchers.IO) { decodeUriBitmap(context, uri, 960) }
        }
    }

    val renderedPreview by produceState<Bitmap?>(
        initialValue = null,
        sourcePreview,
        selectedShape,
        selectedPaletteIdx,
        shapeScale,
        showSoftGlow
    ) {
        value = withContext(Dispatchers.Default) {
            renderMagicPortrait(sourcePreview, palette, selectedShape, shapeScale, showSoftGlow, 540, 1200)
        }
    }

    val liveTime = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
    val liveDate = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date()) }

    fun applyPortrait(flags: Int) {
        val uri = pickedUri
        if (uri == null) {
            Toast.makeText(context, "Pick a photo first!", Toast.LENGTH_SHORT).show()
            return
        }
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                try {
                    val hiRes = decodeUriBitmap(context, uri, 1800) ?: return@withContext false
                    val wall = renderMagicPortrait(hiRes, palette, selectedShape, shapeScale, showSoftGlow, 1080, 2400)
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
            bottom = padding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    "Magic Portrait",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = accentColor
                )
                Text(
                    "Pure flat 2D Magic Portrait • Expressive Shape + Clean Color",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Tall Pixel-grade Lock Screen Preview
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .scale(pulseScale * shapeBounce)
                        .width(228.dp)
                        .aspectRatio(9f / 20f)
                        .shadow(22.dp, RoundedCornerShape(36.dp), ambientColor = accentColor, spotColor = accentColor)
                        .clip(RoundedCornerShape(36.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(AndroidColor.parseColor(palette.topHex)),
                                    Color(AndroidColor.parseColor(palette.bottomHex))
                                )
                            )
                        )
                        .border(2.5.dp, accentColor.copy(alpha = 0.85f), RoundedCornerShape(36.dp))
                        .clickable {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                ) {
                    if (renderedPreview != null) {
                        Image(
                            bitmap = renderedPreview!!.asImageBitmap(),
                            contentDescription = "Magic Portrait preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Pixel-style Lock Screen Clock Overlay (preview only — clean export!)
                    if (showClockOverlay) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 34.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Filled.Lock,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                liveDate,
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                liveTime,
                                color = Color.White,
                                fontSize = 54.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-1.5).sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    if (pickedUri == null) {
                        Column(
                            modifier = Modifier.align(Alignment.Center).padding(top = 56.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Filled.AddPhotoAlternate,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(38.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Tap to add portrait",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    // Bottom Pixel gesture pill
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                            .width(76.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.72f))
                    )
                }
            }
        }

        // Expressive Controls Card
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (pickedUri == null) "Choose Photo" else "Change Photo", fontWeight = FontWeight.Bold)
                    }

                    Text("Expressive Shape", fontWeight = FontWeight.ExtraBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PortraitShape.entries.forEach { shape ->
                            val isSel = selectedShape == shape
                            FilterChip(
                                selected = isSel,
                                onClick = { selectedShape = shape },
                                label = { Text(shape.label, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accentColor.copy(alpha = 0.28f),
                                    selectedLabelColor = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }

                    Text("Radiant Palette • ${palette.name}", fontWeight = FontWeight.ExtraBold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        portraitPalettes.forEachIndexed { idx, p ->
                            val isSel = idx == selectedPaletteIdx
                            val scale by animateFloatAsState(
                                targetValue = if (isSel) 1.18f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "swatch"
                            )
                            Box(
                                modifier = Modifier
                                    .scale(scale)
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(AndroidColor.parseColor(p.bottomHex)),
                                                Color(AndroidColor.parseColor(p.glowHex))
                                            )
                                        )
                                    )
                                    .border(
                                        width = if (isSel) 3.dp else 1.dp,
                                        color = if (isSel) Color.White else Color.White.copy(alpha = 0.35f),
                                        shape = CircleShape
                                    )
                                    .clickable { selectedPaletteIdx = idx }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Radiant Halo Glow", fontWeight = FontWeight.SemiBold)
                        Switch(checked = showSoftGlow, onCheckedChange = { showSoftGlow = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Preview Lock Clock", fontWeight = FontWeight.SemiBold)
                        Switch(checked = showClockOverlay, onCheckedChange = { showClockOverlay = it })
                    }

                    Text("Portrait Size", fontWeight = FontWeight.ExtraBold)
                    Slider(
                        value = shapeScale,
                        onValueChange = { shapeScale = it },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = accentColor,
                            activeTrackColor = accentColor
                        )
                    )
                }
            }
        }

        // Vibrant Apply Card
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(
                    containerColor = accentColor.copy(alpha = 0.22f)
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { applyPortrait(WallpaperManager.FLAG_SYSTEM) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(AndroidColor.parseColor(palette.bottomHex)))
                    ) { Text("Home", color = Color.White, fontWeight = FontWeight.Bold) }
                    Button(
                        onClick = { applyPortrait(WallpaperManager.FLAG_LOCK) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(AndroidColor.parseColor(palette.bottomHex)))
                    ) { Text("Lock", color = Color.White, fontWeight = FontWeight.Bold) }
                    Button(
                        onClick = { applyPortrait(WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                    ) { Text("Both", color = Color.Black, fontWeight = FontWeight.Black) }
                }
            }
        }
    }
}
