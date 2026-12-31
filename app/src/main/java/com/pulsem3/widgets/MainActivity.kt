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
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Portrait
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Widgets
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
import androidx.compose.ui.graphics.toArgb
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
import com.pulsem3.widgets.ui.MagicPortraitTab
import com.pulsem3.widgets.ui.theme.PulseM3Theme
import com.pulsem3.widgets.widgets.ExpressiveCanvas
import com.pulsem3.widgets.widgets.GallerySkinWidget
import com.pulsem3.widgets.widgets.PulseGlanceTheme
import androidx.glance.appwidget.updateAll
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
                PulseGalaxyShell(repo = repo, settings = settings)
            }
        }
    }
}

private enum class WidgetCategory(val label: String) {
    ALL("All"),
    LIVE("Live"),
    CLOCKS("Clocks"),
    WEATHER("Weather"),
    BATTERY("Battery"),
    CALENDAR("Calendar"),
    WELLNESS("Wellness"),
    NOTES("Notes"),
    CONTROLS("Controls"),
    LIFESTYLE("Lifestyle")
}

private fun categoryForFile(fileName: String): WidgetCategory {
    val slug = fileName.removeSuffix(".png").substringAfter("-")
    return when {
        slug.contains("analog") || slug.contains("digital") || slug.startsWith("date") -> WidgetCategory.CLOCKS
        slug.contains("weather") -> WidgetCategory.WEATHER
        slug.contains("battery") || slug.contains("storage") -> WidgetCategory.BATTERY
        slug.contains("calendar") || slug.contains("agenda") || slug.contains("countdown") || slug.contains("focus") -> WidgetCategory.CALENDAR
        slug.contains("steps") || slug.contains("water") || slug.contains("sleep") || slug.contains("heart") -> WidgetCategory.WELLNESS
        slug.contains("notes") || slug.contains("reminder") || slug.contains("quote") -> WidgetCategory.NOTES
        slug.contains("music") || slug.contains("search") || slug.contains("toggle") || slug.contains("quick") || slug.contains("app-shortcut") -> WidgetCategory.CONTROLS
        else -> WidgetCategory.LIFESTYLE
    }
}

private fun prettyName(fileName: String): String =
    fileName.removeSuffix(".png")
        .substringAfter("-")
        .replace("-", " ")
        .split(" ")
        .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }

private data class LiveWidgetInfo(val title: String, val grid: String, val subtitle: String)

private val liveWidgets = listOf(
    LiveWidgetInfo("Search Pill", "4×1+", "Native M3 web search pill • Reflows cleanly"),
    LiveWidgetInfo("Quick Settings Tiles", "4×1+", "Wi-Fi, Bluetooth, Sound & Display shortcuts"),
    LiveWidgetInfo("Calendar & Progress", "2×2+", "Live day card + month & year progress"),
    LiveWidgetInfo("Live Storage & RAM", "4×2+", "Real StatFs storage & free RAM bars"),
    LiveWidgetInfo("Daily Quote", "4×2+", "Clean daily quote card • Rotating copy"),
    LiveWidgetInfo("World Clock", "4×2+", "Live local time + UTC dual-zone reflow"),
    LiveWidgetInfo("M3 Smart Live Card", "2×2+", "Adaptive live card • Material You colors"),
    LiveWidgetInfo("Scallop Analog Clock", "2×2+", "12-lobe dial • Live hands • Strict FillBounds"),
    LiveWidgetInfo("Tall Expressive Clock", "2×2+", "Bold stacked time • Tap for 12/24h"),
    LiveWidgetInfo("Battery Ring", "2×2+", "Live charge arc • Wide pill or square stretch"),
    LiveWidgetInfo("Dot-Matrix Date", "2×2+", "Crisp dot-matrix day card • Strict FillBounds"),
    LiveWidgetInfo("Live Weather", "4×2+", "Open-Meteo live temp & condition"),
    LiveWidgetInfo("Clock & Date", "4×2+", "Wide digital clock • Tap for 12/24h"),
    LiveWidgetInfo("Battery & System", "4×2+", "Battery, RAM & storage bars"),
    LiveWidgetInfo("Hydration Tracker", "2×2+", "1-tap -1 / +1 water cups counter"),
    LiveWidgetInfo("7-Day Habit Streak", "4×2+", "Interactive dot streak tracker"),
    LiveWidgetInfo("Quick To-Do", "4×2+", "Tap tasks to check off on home screen"),
    LiveWidgetInfo("Sticky Note", "2×2+", "Custom pinned reminder note"),
    LiveWidgetInfo("Focus Timer", "2×2+", "Start/pause Pomodoro focus block")
)

@Composable
private fun PulseGalaxyShell(repo: WidgetRepository, settings: WidgetSettings) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tab by remember { mutableIntStateOf(0) }
    var previewWallpaper by remember { mutableStateOf<String?>(null) }
    var previewSkin by remember { mutableStateOf<String?>(null) }

    val wallpaperFiles = remember {
        try {
            context.assets.list("wallpapers")?.filter { it.endsWith(".png") }?.sorted().orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
    }
    val skinFiles = remember {
        try {
            context.assets.list("widget_catalog")?.filter { it.endsWith(".png") }?.sorted().orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
    }

    val appBgBitmap by produceState<Bitmap?>(initialValue = null, settings.appBgMode, settings.selectedWallpaper) {
        value = if (settings.appBgMode == AppBgMode.WALLPAPER) {
            withContext(Dispatchers.IO) {
                try {
                    context.assets.open("wallpapers/${settings.selectedWallpaper}").use { stream ->
                        BitmapFactory.decodeStream(stream, null, BitmapFactory.Options().apply { inSampleSize = 4 })
                    }
                } catch (_: Exception) {
                    null
                }
            }
        } else null
    }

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
                            MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f)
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
                            label = { Text("Walls") }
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
                0 -> CategorizedWidgetsTab(
                    padding = innerPadding,
                    settings = settings,
                    skinFiles = skinFiles,
                    onSelectSkinPreview = { previewSkin = it },
                    onRefreshAll = {
                        scope.launch {
                            val snap = WeatherService.fetch(settings.weatherLat, settings.weatherLon)
                            if (snap != null) repo.saveWeather(snap)
                            PulseGlanceTheme.refreshAllWidgets(context)
                            Toast.makeText(context, "Refreshed all 13 widgets!", Toast.LENGTH_SHORT).show()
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
                                    Toast.makeText(context, "Thanks for supporting M3 FOR GALAXY!", Toast.LENGTH_SHORT).show()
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

    if (previewSkin != null) {
        SkinPreviewDialog(
            fileName = previewSkin!!,
            onDismiss = { previewSkin = null },
            onApply = {
                val chosen = previewSkin!!
                scope.launch {
                    repo.setSelectedWidgetSkin(chosen)
                    GallerySkinWidget().updateAll(context)
                    Toast.makeText(context, "Applied! Live widget updated in your palette!", Toast.LENGTH_SHORT).show()
                }
                previewSkin = null
            }
        )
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
private fun CategorizedWidgetsTab(
    padding: PaddingValues,
    settings: WidgetSettings,
    skinFiles: List<String>,
    onSelectSkinPreview: (String) -> Unit,
    onRefreshAll: () -> Unit
) {
    val context = LocalContext.current
    var selectedCat by remember { mutableStateOf(WidgetCategory.ALL) }
    val snap = SystemMetrics.readSnapshot(context)

    val filteredSkins = remember(skinFiles, selectedCat) {
        when (selectedCat) {
            WidgetCategory.ALL -> skinFiles
            WidgetCategory.LIVE -> emptyList()
            else -> skinFiles.filter { categoryForFile(it) == selectedCat }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = padding.calculateTopPadding() + 10.dp,
                bottom = padding.calculateBottomPadding()
            )
    ) {
        // Brand Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "M3 FOR GALAXY",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
                Text(
                    "${skinFiles.size} Expressive skins • 13 live resizable widgets",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onRefreshAll) {
                Icon(Icons.Filled.Refresh, contentDescription = "Refresh all")
            }
        }

        Spacer(Modifier.height(8.dp))

        // Horizontal Category Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WidgetCategory.entries.forEach { cat ->
                val count = when (cat) {
                    WidgetCategory.ALL -> skinFiles.size
                    WidgetCategory.LIVE -> liveWidgets.size
                    else -> skinFiles.count { categoryForFile(it) == cat }
                }
                FilterChip(
                    selected = selectedCat == cat,
                    onClick = { selectedCat = cat },
                    label = { Text("${cat.label} ($count)") }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        if (selectedCat == WidgetCategory.LIVE) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    ExpressivePreviewStrip(batteryPercent = snap.batteryPercent, isCharging = snap.isCharging)
                }
                items(liveWidgets.size) { i ->
                    val w = liveWidgets[i]
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(w.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(w.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(w.grid, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredSkins, key = { it }) { fileName ->
                    val thumb by produceState<Bitmap?>(initialValue = null, fileName) {
                        value = withContext(Dispatchers.IO) {
                            try {
                                context.assets.open("widget_catalog/$fileName").use { stream ->
                                    BitmapFactory.decodeStream(stream, null, BitmapFactory.Options().apply { inSampleSize = 2 })
                                }
                            } catch (_: Exception) {
                                null
                            }
                        }
                    }
                    val isActive = fileName == settings.selectedWidgetSkin
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isActive) 2.5.dp else 0.dp,
                                color = if (isActive) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(22.dp)
                            )
                            .clickable { onSelectSkinPreview(fileName) }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                                contentAlignment = Alignment.Center
                            ) {
                                if (thumb != null) {
                                    Image(
                                        bitmap = thumb!!.asImageBitmap(),
                                        contentDescription = prettyName(fileName),
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize().padding(4.dp)
                                    )
                                }
                                if (isActive) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(22.dp)
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(prettyName(fileName), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text(categoryForFile(fileName).label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SkinPreviewDialog(fileName: String, onDismiss: () -> Unit, onApply: () -> Unit) {
    val context = LocalContext.current
    val bmp by produceState<Bitmap?>(initialValue = null, fileName) {
        value = withContext(Dispatchers.IO) {
            try {
                context.assets.open("widget_catalog/$fileName").use { BitmapFactory.decodeStream(it) }
            } catch (_: Exception) {
                null
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(28.dp)) {
            Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(prettyName(fileName), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(categoryForFile(fileName).label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close") }
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                    contentAlignment = Alignment.Center
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp!!.asImageBitmap(),
                            contentDescription = prettyName(fileName),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().padding(8.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(onClick = onApply, modifier = Modifier.fillMaxWidth()) {
                    Text("Apply Live to Home Screen Widget")
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Add M3 Live Smart Widget on your home screen & stretch to any shape!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
        Text("Expressive Wallpapers", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("${files.size} QHD+ wallpapers • Tap to preview & apply", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                BitmapFactory.decodeStream(stream, null, BitmapFactory.Options().apply { inSampleSize = 6 })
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
                        .border(if (isSelected) 3.dp else 0.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(20.dp))
                        .clickable { onOpenPreview(fileName) }
                ) {
                    if (thumb != null) {
                        Image(bitmap = thumb!!.asImageBitmap(), contentDescription = prettyName(fileName), contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    }
                    Box(modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().background(Color.Black.copy(alpha = 0.45f)).padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(prettyName(fileName), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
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
                    BitmapFactory.decodeStream(stream, null, BitmapFactory.Options().apply { inSampleSize = 2 })
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            if (fullPreview != null) {
                Image(bitmap = fullPreview!!.asImageBitmap(), contentDescription = prettyName(fileName), contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 40.dp, end = 16.dp).clip(RoundedCornerShape(99.dp)).background(Color.Black.copy(alpha = 0.55f))
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
            }
            Column(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color.Black.copy(alpha = 0.72f)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(prettyName(fileName), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = { onApply(WallpaperManager.FLAG_SYSTEM) }, modifier = Modifier.weight(1f)) { Text("Home") }
                    Button(onClick = { onApply(WallpaperManager.FLAG_LOCK) }, modifier = Modifier.weight(1f)) { Text("Lock") }
                    Button(onClick = { onApply(WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK) }, modifier = Modifier.weight(1f)) { Text("Both") }
                }
                OutlinedButton(onClick = onUseAsAppBg, modifier = Modifier.fillMaxWidth()) {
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
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) wm.setBitmap(bmp, null, true, flags)
                else wm.setBitmap(bmp)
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
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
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
        item {
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Widget Content", fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = noteText, onValueChange = { noteText = it }, label = { Text("Sticky Note text") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = habitText, onValueChange = { habitText = it }, label = { Text("Habit Streak label") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cityText, onValueChange = { cityText = it }, label = { Text("Weather city label") }, modifier = Modifier.fillMaxWidth())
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
        item {
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Quick To-Do Widget", fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = newTodo, onValueChange = { newTodo = it }, label = { Text("Add task") }, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        IconButton(onClick = {
                            if (newTodo.isNotBlank()) {
                                scope.launch {
                                    repo.addTodo(newTodo)
                                    newTodo = ""
                                    PulseGlanceTheme.refreshAllWidgets(context)
                                }
                            }
                        }) { Icon(Icons.Filled.Add, contentDescription = "Add") }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Support M3 FOR GALAXY", fontWeight = FontWeight.Bold)
                        Text("Watch a short video ad • Unlocks: ${settings.rewardUnlocks}", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(onClick = onWatchRewarded) { Text(if (rewardedReady) "Watch Ad" else "Load Ad") }
                }
            }
        }
    }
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
        ExpressiveCanvas.drawScallopClock(primaryContainer, primary, onPrimaryContainer, secondary, onPrimaryContainer, 300)
    }
    val ringBmp = remember(batteryPercent, isCharging, primary, primaryContainer, surface, onSurface) {
        ExpressiveCanvas.drawBatteryRing(batteryPercent, isCharging, primary, primaryContainer, surface, onSurface, 300)
    }
    val dateBmp = remember(surface, onSurface, primary) {
        ExpressiveCanvas.drawDotMatrixDate(surface, onSurface, primary, 300)
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        PreviewSquareTile(scallopBmp, "Scallop Clock", Modifier.weight(1f))
        PreviewSquareTile(ringBmp, "Battery Ring", Modifier.weight(1f))
        PreviewSquareTile(dateBmp, "Dot Date", Modifier.weight(1f))
    }
}

@Composable
private fun PreviewSquareTile(bmp: Bitmap, label: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f))) {
        Column(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(bitmap = bmp.asImageBitmap(), contentDescription = label, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().aspectRatio(1f))
            Spacer(Modifier.height(6.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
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
