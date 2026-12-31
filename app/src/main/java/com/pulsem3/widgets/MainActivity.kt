package com.pulsem3.widgets

import android.app.Activity
import android.app.WallpaperManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.Portrait
import com.pulsem3.widgets.ui.MagicPortraitTab
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.pulsem3.widgets.ads.AdConfig
import com.pulsem3.widgets.data.AppBgMode
import com.pulsem3.widgets.data.PalettePreset
import com.pulsem3.widgets.data.SystemMetrics
import com.pulsem3.widgets.data.WeatherService
import com.pulsem3.widgets.data.WidgetRepository
import com.pulsem3.widgets.data.WidgetSettings
import com.pulsem3.widgets.ui.theme.PulseM3Theme
import com.pulsem3.widgets.widgets.ExpressiveCanvas
import com.pulsem3.widgets.widgets.PulseGlanceTheme
import androidx.compose.ui.graphics.toArgb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val repo = remember { WidgetRepository(context) }
            val settings by repo.settingsFlow.collectAsState(initial = WidgetSettings())

            PulseM3Theme(preset = settings.palette) {
                PulseAppShell(repo = repo, settings = settings)
            }
        }
    }
}

private data class WidgetCatalogItem(
    val title: String,
    val grid: String,
    val subtitle: String,
    val isExpressive: Boolean = false
)

private val widgetCatalog = listOf(
    WidgetCatalogItem("Scallop Analog Clock", "2x2", "Organic 12-lobe dial with live hands & date", true),
    WidgetCatalogItem("Tall Expressive Clock", "2x2", "Bold stacked time + AM/PM pill badge", true),
    WidgetCatalogItem("Battery Ring", "2x2", "Thick circular charge arc + charging bolt", true),
    WidgetCatalogItem("Dot-Matrix Date", "2x2", "Crisp dot-matrix day card with month", true),
    WidgetCatalogItem("Live Weather", "4x2", "Open-Meteo live temp, range & condition", true),
    WidgetCatalogItem("Clock & Date", "4x2", "Wide digital clock, tap to toggle 12/24h"),
    WidgetCatalogItem("Battery & System", "4x2", "Battery, RAM & free storage progress bars"),
    WidgetCatalogItem("Hydration Tracker", "2x2", "1-tap -1 / +1 water cups counter"),
    WidgetCatalogItem("7-Day Habit Streak", "4x2", "Interactive dot streak with today toggle"),
    WidgetCatalogItem("Quick To-Do", "4x2", "Tap items to check off right on home screen"),
    WidgetCatalogItem("Sticky Note", "2x2", "Custom pinned reminder note"),
    WidgetCatalogItem("Focus Timer", "2x2", "Tap to start/pause Pomodoro focus block")
)

private fun prettyWallpaperName(fileName: String): String =
    fileName.removeSuffix(".png")
        .substringAfter("-")
        .replace("-", " ")
        .split(" ")
        .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }

@Composable
private fun PulseAppShell(repo: WidgetRepository, settings: WidgetSettings) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tab by remember { mutableIntStateOf(0) }
    var previewWallpaper by remember { mutableStateOf<String?>(null) }

    val wallpaperFiles = remember {
        try {
            context.assets.list("wallpapers")?.filter { it.endsWith(".png") }?.sorted().orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
    }

    // Optional background bitmap when AppBgMode.WALLPAPER is active
    val appBgBitmap by produceState<Bitmap?>(initialValue = null, settings.appBgMode, settings.selectedWallpaper) {
        value = if (settings.appBgMode == AppBgMode.WALLPAPER) {
            withContext(Dispatchers.IO) {
                try {
                    context.assets.open("wallpapers/${settings.selectedWallpaper}").use { stream ->
                        val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                        BitmapFactory.decodeStream(stream, null, opts)
                    }
                } catch (_: Exception) {
                    null
                }
            }
        } else null
    }

    // Rewarded Ad state
    var rewardedAd by remember { mutableStateOf<RewardedAd?>(null) }
    var adLoading by remember { mutableStateOf(false) }
    fun loadRewarded() {
        if (adLoading) return
        adLoading = true
        RewardedAd.load(
            context,
            AdConfig.REWARDED_AD_UNIT_ID,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    adLoading = false
                }
                override fun onAdFailedToLoad(err: LoadAdError) {
                    rewardedAd = null
                    adLoading = false
                }
            }
        )
    }
    LaunchedEffect(Unit) { loadRewarded() }

    val bgBrush = when (settings.appBgMode) {
        AppBgMode.AMOLED -> Brush.verticalGradient(listOf(Color.Black, Color.Black))
        AppBgMode.SOLID -> Brush.verticalGradient(
            listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background)
        )
        AppBgMode.GRADIENT -> Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                MaterialTheme.colorScheme.surface,
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            )
        )
        AppBgMode.WALLPAPER -> Brush.verticalGradient(listOf(Color.Black, Color.Black))
    }

    Box(modifier = Modifier.fillMaxSize().background(bgBrush)) {
        if (settings.appBgMode == AppBgMode.WALLPAPER && appBgBitmap != null) {
            Image(
                bitmap = appBgBitmap!!.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = settings.appBgDimPercent / 100f))
            )
        }

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    BannerAdBar()
                    NavigationBar(
                        containerColor = if (settings.appBgMode == AppBgMode.AMOLED)
                            Color(0xFF0A0A0A)
                        else
                            MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f)
                    ) {
                        NavigationBarItem(
                            selected = tab == 0,
                            onClick = { tab = 0 },
                            icon = { Icon(Icons.Filled.Widgets, contentDescription = null) },
                            label = { Text("Widgets") }
                        )
                        NavigationBarItem(
                            selected = tab == 1,
                            onClick = { tab = 1 },
                            icon = { Icon(Icons.Filled.Wallpaper, contentDescription = null) },
                            label = { Text("Walls (${wallpaperFiles.size})") }
                        )
                        NavigationBarItem(
                            selected = tab == 2,
                            onClick = { tab = 2 },
                            icon = { Icon(Icons.Filled.Portrait, contentDescription = null) },
                            label = { Text("Portrait") }
                        )
                        NavigationBarItem(
                            selected = tab == 3,
                            onClick = { tab = 3 },
                            icon = { Icon(Icons.Filled.Brush, contentDescription = null) },
                            label = { Text("Studio") }
                        )
                    }
                }
            }
        ) { innerPadding ->
            when (tab) {
                0 -> WidgetsTab(
                    padding = innerPadding,
                    settings = settings,
                    onRefreshAll = {
                        scope.launch {
                            val snap = WeatherService.fetch(settings.weatherLat, settings.weatherLon)
                            if (snap != null) repo.saveWeather(snap)
                            PulseGlanceTheme.refreshAllWidgets(context)
                            Toast.makeText(context, "Refreshed all 12 widgets!", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
                1 -> WallpapersTab(
                    padding = innerPadding,
                    files = wallpaperFiles,
                    selected = settings.selectedWallpaper,
                    onOpenPreview = { previewWallpaper = it }
                )
                2 -> MagicPortraitTab(padding = innerPadding)
                3 -> StudioTab(
                    padding = innerPadding,
                    repo = repo,
                    settings = settings,
                    rewardedReady = rewardedAd != null,
                    onWatchRewarded = {
                        val activity = context as? Activity
                        val ad = rewardedAd
                        if (activity != null && ad != null) {
                            ad.show(activity) {
                                scope.launch {
                                    repo.incrementRewardUnlocks()
                                    Toast.makeText(context, "Thanks for supporting Pulse M3!", Toast.LENGTH_SHORT).show()
                                }
                            }
                            rewardedAd = null
                            loadRewarded()
                        } else {
                            loadRewarded()
                            Toast.makeText(context, "Loading ad, try again in a sec!", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }

    if (previewWallpaper != null) {
        WallpaperPreviewDialog(
            fileName = previewWallpaper!!,
            onDismiss = { previewWallpaper = null },
            onUseAsAppBg = {
                scope.launch {
                    repo.setSelectedWallpaper(previewWallpaper!!)
                    repo.setAppBgMode(AppBgMode.WALLPAPER)
                    Toast.makeText(context, "App background updated!", Toast.LENGTH_SHORT).show()
                }
                previewWallpaper = null
            },
            onApply = { flag ->
                val target = previewWallpaper!!
                scope.launch {
                    val ok = applyWallpaperFromAssets(context, target, flag)
                    Toast.makeText(
                        context,
                        if (ok) "Wallpaper applied!" else "Couldn't apply wallpaper",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }
}

@Composable
private fun WidgetsTab(
    padding: PaddingValues,
    settings: WidgetSettings,
    onRefreshAll: () -> Unit
) {
    val snap = SystemMetrics.readSnapshot(LocalContext.current)
    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = padding.calculateTopPadding() + 14.dp,
            bottom = padding.calculateBottomPadding() + 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Pulse M3 Widgets",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "12 resizable widgets • Strict 2×2 / 4×2 grids",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRefreshAll) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh all")
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(settings.cornerRadiusDp.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "${SystemMetrics.formatTime(settings.use24HourClock)} ${SystemMetrics.formatAmPm(settings.use24HourClock)}",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            "${settings.weatherCity}: ${settings.weatherTempC?.let { "$it°C" } ?: "Tap refresh"} • Battery ${snap.batteryPercent}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        "v3.1",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            ExpressivePreviewStrip(batteryPercent = snap.batteryPercent, isCharging = snap.isCharging)
        }

        items(widgetCatalog.size) { index ->
            val item = widgetCatalog[index]
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            if (item.isExpressive) {
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            item.grid,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        item {
            Text(
                "Tip: Long-press your home screen → Widgets → Pulse M3 Widgets to add any widget. All 12 are freely resizable!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun WallpapersTab(
    padding: PaddingValues,
    files: List<String>,
    selected: String,
    onOpenPreview: (String) -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = 14.dp,
                end = 14.dp,
                top = padding.calculateTopPadding() + 12.dp,
                bottom = padding.calculateBottomPadding()
            )
    ) {
        Text(
            "Expressive Wallpapers",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            "${files.size} QHD+ Material 3 Expressive walls • Tap to preview & apply",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(files, key = { it }) { fileName ->
                val thumb by produceState<Bitmap?>(initialValue = null, fileName) {
                    value = withContext(Dispatchers.IO) {
                        try {
                            context.assets.open("wallpapers/$fileName").use { stream ->
                                val opts = BitmapFactory.Options().apply { inSampleSize = 6 }
                                BitmapFactory.decodeStream(stream, null, opts)
                            }
                        } catch (_: Exception) {
                            null
                        }
                    }
                }
                val isSelected = fileName == selected
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(9f / 16f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .border(
                            width = if (isSelected) 3.dp else 0.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable { onOpenPreview(fileName) }
                ) {
                    if (thumb != null) {
                        Image(
                            bitmap = thumb!!.asImageBitmap(),
                            contentDescription = prettyWallpaperName(fileName),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            prettyWallpaperName(fileName),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(24.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WallpaperPreviewDialog(
    fileName: String,
    onDismiss: () -> Unit,
    onUseAsAppBg: () -> Unit,
    onApply: (Int) -> Unit
) {
    val context = LocalContext.current
    val fullPreview by produceState<Bitmap?>(initialValue = null, fileName) {
        value = withContext(Dispatchers.IO) {
            try {
                context.assets.open("wallpapers/$fileName").use { stream ->
                    val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                    BitmapFactory.decodeStream(stream, null, opts)
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            if (fullPreview != null) {
                Image(
                    bitmap = fullPreview!!.asImageBitmap(),
                    contentDescription = prettyWallpaperName(fileName),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 40.dp, end = 16.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.70f))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    prettyWallpaperName(fileName),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { onApply(WallpaperManager.FLAG_SYSTEM) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Home") }
                    Button(
                        onClick = { onApply(WallpaperManager.FLAG_LOCK) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Lock") }
                    Button(
                        onClick = { onApply(WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Both") }
                }
                OutlinedButton(
                    onClick = onUseAsAppBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Use as App Background", color = Color.White)
                }
            }
        }
    }
}

private suspend fun applyWallpaperFromAssets(context: android.content.Context, fileName: String, flags: Int): Boolean =
    withContext(Dispatchers.IO) {
        try {
            val wm = WallpaperManager.getInstance(context)
            context.assets.open("wallpapers/$fileName").use { stream ->
                val bmp = BitmapFactory.decodeStream(stream) ?: return@withContext false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    wm.setBitmap(bmp, null, true, flags)
                } else {
                    wm.setBitmap(bmp)
                }
                bmp.recycle()
            }
            true
        } catch (_: Exception) {
            false
        }
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudioTab(
    padding: PaddingValues,
    repo: WidgetRepository,
    settings: WidgetSettings,
    rewardedReady: Boolean,
    onWatchRewarded: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var noteText by remember(settings.stickyNote) { mutableStateOf(settings.stickyNote) }
    var newTodo by remember { mutableStateOf("") }
    var habitText by remember(settings.habitName) { mutableStateOf(settings.habitName) }
    var cityText by remember(settings.weatherCity) { mutableStateOf(settings.weatherCity) }

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = padding.calculateTopPadding() + 14.dp,
            bottom = padding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Customization Studio", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        // App Background Mode (AMOLED / Solid / Gradient / Wallpaper)
        item {
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("App Background Mode", fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppBgMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.appBgMode == mode,
                                onClick = { scope.launch { repo.setAppBgMode(mode) } },
                                label = { Text(mode.label) }
                            )
                        }
                    }
                    if (settings.appBgMode == AppBgMode.WALLPAPER) {
                        Text("Wallpaper Dim: ${settings.appBgDimPercent}%", style = MaterialTheme.typography.bodySmall)
                        Slider(
                            value = settings.appBgDimPercent.toFloat(),
                            onValueChange = { v -> scope.launch { repo.setAppBgDim(v.toInt()) } },
                            valueRange = 15f..90f
                        )
                    }
                }
            }
        }

        // Widget Palette & Sliders
        item {
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Widget Palette & Shape", fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PalettePreset.entries.forEach { preset ->
                            FilterChip(
                                selected = settings.palette == preset,
                                onClick = {
                                    scope.launch {
                                        repo.setPalette(preset)
                                        PulseGlanceTheme.refreshAllWidgets(context)
                                    }
                                },
                                label = { Text(preset.label) }
                            )
                        }
                    }
                    Text("Corner Radius: ${settings.cornerRadiusDp} dp", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = settings.cornerRadiusDp.toFloat(),
                        onValueChange = { v -> scope.launch { repo.setCornerRadius(v.toInt()) } },
                        onValueChangeFinished = { scope.launch { PulseGlanceTheme.refreshAllWidgets(context) } },
                        valueRange = 12f..36f
                    )
                    Text("Widget Opacity: ${settings.opacityPercent}%", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = settings.opacityPercent.toFloat(),
                        onValueChange = { v -> scope.launch { repo.setOpacity(v.toInt()) } },
                        onValueChangeFinished = { scope.launch { PulseGlanceTheme.refreshAllWidgets(context) } },
                        valueRange = 45f..100f
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("24-hour clock format")
                        Switch(
                            checked = settings.use24HourClock,
                            onCheckedChange = { checked ->
                                scope.launch {
                                    repo.setUse24Hour(checked)
                                    PulseGlanceTheme.refreshAllWidgets(context)
                                }
                            }
                        )
                    }
                }
            }
        }

        // Quick Note / Habit / City
        item {
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Widget Content", fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Sticky Note text") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = habitText,
                        onValueChange = { habitText = it },
                        label = { Text("Habit Streak label") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cityText,
                        onValueChange = { cityText = it },
                        label = { Text("Weather city label") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                repo.setStickyNote(noteText)
                                repo.setHabitName(habitText)
                                repo.setWeatherCity(cityText, settings.weatherLat, settings.weatherLon)
                                PulseGlanceTheme.refreshAllWidgets(context)
                                Toast.makeText(context, "Saved & updated widgets!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save & Refresh Widgets") }
                }
            }
        }

        // Quick To-Do add
        item {
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Quick To-Do Widget", fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newTodo,
                            onValueChange = { newTodo = it },
                            label = { Text("Add task") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        IconButton(onClick = {
                            if (newTodo.isNotBlank()) {
                                scope.launch {
                                    repo.addTodo(newTodo)
                                    newTodo = ""
                                    PulseGlanceTheme.refreshAllWidgets(context)
                                }
                            }
                        }) {
                            Icon(Icons.Filled.Add, contentDescription = "Add")
                        }
                    }
                }
            }
        }

        // Rewarded Ad Support Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Support Pulse M3", fontWeight = FontWeight.Bold)
                        Text(
                            "Watch a short video ad • Unlocks: ${settings.rewardUnlocks}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Button(onClick = onWatchRewarded) {
                        Text(if (rewardedReady) "Watch Ad" else "Load Ad")
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerAdBar() {
    AndroidView(
        modifier = Modifier.fillMaxWidth().height(52.dp),
        factory = { ctx ->
            AdView(ctx).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = AdConfig.BANNER_AD_UNIT_ID
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}

@Composable
private fun ExpressivePreviewStrip(batteryPercent: Int, isCharging: Boolean) {
    val primary = MaterialTheme.colorScheme.primary.toArgb()
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer.toArgb()
    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer.toArgb()
    val surface = MaterialTheme.colorScheme.surfaceContainerHigh.toArgb()
    val onSurface = MaterialTheme.colorScheme.onSurface.toArgb()
    val secondary = MaterialTheme.colorScheme.secondary.toArgb()

    val scallopBmp = remember(primary, primaryContainer, onPrimaryContainer, secondary) {
        ExpressiveCanvas.drawScallopClock(
            bgColor = primaryContainer,
            hourHandColor = primary,
            minuteHandColor = onPrimaryContainer,
            accentDotColor = secondary,
            textColor = onPrimaryContainer,
            sizePx = 320
        )
    }
    val ringBmp = remember(batteryPercent, isCharging, primary, primaryContainer, surface, onSurface) {
        ExpressiveCanvas.drawBatteryRing(
            percent = batteryPercent,
            isCharging = isCharging,
            ringColor = primary,
            trackColor = primaryContainer,
            coreColor = surface,
            textColor = onSurface,
            sizePx = 320
        )
    }
    val dateBmp = remember(surface, onSurface, primary) {
        ExpressiveCanvas.drawDotMatrixDate(
            bgColor = surface,
            dotColor = onSurface,
            labelColor = primary,
            sizePx = 320
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PreviewSquareTile(bmp = scallopBmp, label = "Scallop Clock", modifier = Modifier.weight(1f))
        PreviewSquareTile(bmp = ringBmp, label = "Battery Ring", modifier = Modifier.weight(1f))
        PreviewSquareTile(bmp = dateBmp, label = "Dot Date", modifier = Modifier.weight(1f))
    }
}

@Composable
private fun PreviewSquareTile(bmp: Bitmap, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f)
            )
            Spacer(Modifier.height(6.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}
