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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.draw.scale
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

private enum class WidgetCategory(val label: String, val accent: Color) {
    ALL("All", Color(0xFF7C4DFF)),
    CLOCKS("Clocks", Color(0xFF4F8CFF)),
    SYSTEM("System", Color(0xFF00C9A7)),
    CONTROLS("Controls", Color(0xFFFF6B4A)),
    PLANNING("Planning", Color(0xFFFFB703)),
    WELLNESS("Wellness", Color(0xFF34D399)),
    NOTES("Notes", Color(0xFFFF4D8D))
}

private data class LiveWidgetInfo(
    val title: String,
    val grid: String,
    val subtitle: String,
    val category: WidgetCategory,
    val emoji: String
)


private fun categoryForFile(fileName: String): WidgetCategory = WidgetCategory.ALL

private fun prettyName(fileName: String): String =
    fileName.removeSuffix(".png")
        .substringAfter("-")
        .replace("-", " ")
        .split(" ")
        .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }

private val liveWidgets = listOf(
    LiveWidgetInfo("Cookie Analog Clock", "2×2+", "Flat 2D cookie dial • Zero-lag AnalogClock", WidgetCategory.CLOCKS, "🍪"),
    LiveWidgetInfo("Arch Analog Clock", "2×2+", "Flat 2D arch frame • Zero-lag AnalogClock", WidgetCategory.CLOCKS, "🏛️"),
    LiveWidgetInfo("Pill Digital Clock", "4×1+", "Flat 2D pill • Zero-lag TextClock", WidgetCategory.CLOCKS, "💊"),
    LiveWidgetInfo("Chai Tracker", "2×2+", "1-tap −/+ cups counter • Pure flat 2D", WidgetCategory.WELLNESS, "☕"),
    LiveWidgetInfo("Live Moon Phase", "2×2+", "Real lunar phase & illumination %", WidgetCategory.SYSTEM, "🌕"),
    LiveWidgetInfo("Prayer Times", "4×2+", "Live next prayer countdown card", WidgetCategory.PLANNING, "🕌"),
    LiveWidgetInfo("Search Pill", "4×1+", "Native M3 web search pill • Reflows cleanly", WidgetCategory.CONTROLS, "🔍"),
    LiveWidgetInfo("Quick Settings Tiles", "4×1+", "Wi-Fi, Bluetooth, Sound & Display shortcuts", WidgetCategory.CONTROLS, "⚡"),
    LiveWidgetInfo("M3 Smart Live Card", "2×2+", "Adaptive live card • Material You colors", WidgetCategory.CONTROLS, "✨"),
    LiveWidgetInfo("Native Stacked Clock", "2×2+", "Zero-lag TextClock • Instant Material You", WidgetCategory.CLOCKS, "🕑"),
    LiveWidgetInfo("Native Digital Clock", "4×2+", "Zero-lag TextClock • Live date subtitle", WidgetCategory.CLOCKS, "🕓"),
    LiveWidgetInfo("Native Date Clock", "2×2+", "Zero-lag live day & date • Material You", WidgetCategory.CLOCKS, "📆"),
    LiveWidgetInfo("Native World Clock", "4×2+", "Zero-lag dual timezone TextClock", WidgetCategory.CLOCKS, "🌐"),
    LiveWidgetInfo("Native Analog Clock", "2×2+", "Real AnalogClock hands • Smooth live tick", WidgetCategory.CLOCKS, "⌚"),
    LiveWidgetInfo("World Clock", "4×2+", "Live local time + UTC dual-zone reflow", WidgetCategory.CLOCKS, "🌍"),
    LiveWidgetInfo("Scallop Analog Clock", "2×2+", "12-lobe dial • Live hands • Material You", WidgetCategory.CLOCKS, "🕰️"),
    LiveWidgetInfo("Tall Expressive Clock", "2×2+", "Bold stacked time • Tap for 12/24h", WidgetCategory.CLOCKS, "⏰"),
    LiveWidgetInfo("Clock & Date", "4×2+", "Wide digital clock • Tap for 12/24h", WidgetCategory.CLOCKS, "🕒"),
    LiveWidgetInfo("Live Storage & RAM", "4×2+", "Real StatFs storage & free RAM bars", WidgetCategory.SYSTEM, "💾"),
    LiveWidgetInfo("Battery Ring", "2×2+", "Live charge arc • Adaptive colors", WidgetCategory.SYSTEM, "🔋"),
    LiveWidgetInfo("Battery & System", "4×2+", "Battery, RAM & storage bars", WidgetCategory.SYSTEM, "📊"),
    LiveWidgetInfo("Live Weather", "4×2+", "Open-Meteo live temp & condition", WidgetCategory.SYSTEM, "🌤️"),
    LiveWidgetInfo("Calendar & Progress", "2×2+", "Live day card + month & year progress", WidgetCategory.PLANNING, "📅"),
    LiveWidgetInfo("Dot-Matrix Date", "2×2+", "Crisp dot-matrix day card • Live date", WidgetCategory.PLANNING, "🗓️"),
    LiveWidgetInfo("Quick To-Do", "4×2+", "Tap tasks to check off on home screen", WidgetCategory.PLANNING, "✅"),
    LiveWidgetInfo("Focus Timer", "2×2+", "Start/pause Pomodoro focus block", WidgetCategory.PLANNING, "⏱️"),
    LiveWidgetInfo("Hydration Tracker", "2×2+", "1-tap -1 / +1 water cups counter", WidgetCategory.WELLNESS, "💧"),
    LiveWidgetInfo("7-Day Habit Streak", "4×2+", "Interactive dot streak tracker", WidgetCategory.WELLNESS, "🔥"),
    LiveWidgetInfo("Daily Quote", "4×2+", "Clean daily quote card • Rotating copy", WidgetCategory.NOTES, "💬"),
    LiveWidgetInfo("Sticky Note", "2×2+", "Custom pinned reminder note", WidgetCategory.NOTES, "📝"),
    LiveWidgetInfo("M3 Studio 300 (Square)", "2×2+", "Cycles all square Studio 300 designs on tap", WidgetCategory.CONTROLS, "🔷"),
    LiveWidgetInfo("M3 Studio 300 (Wide)", "4×2+", "Cycles all wide Studio 300 designs on tap", WidgetCategory.CONTROLS, "🟦"),
    LiveWidgetInfo("M3 Studio 300 (Tall)", "2×4+", "Cycles all tall Studio 300 designs on tap", WidgetCategory.CONTROLS, "🟪"),
    LiveWidgetInfo("Clock • Rounded #001", "2×2", "Pure flat 2D Rounded • Light • #BED3F6", WidgetCategory.CLOCKS, "🕑"),
    LiveWidgetInfo("Clock • Pill #002", "4×2", "Pure flat 2D Pill • Light • #F9C8D8", WidgetCategory.CLOCKS, "🕑"),
    LiveWidgetInfo("Clock • Scallop #003", "2×2", "Pure flat 2D Scallop • Light • #F5D19F", WidgetCategory.CLOCKS, "🕑"),
    LiveWidgetInfo("Clock • Tall #004", "2×4", "Pure flat 2D Tall • Light • #F6E698", WidgetCategory.CLOCKS, "🕑"),
    LiveWidgetInfo("Clock • Minimal #005", "4×2", "Pure flat 2D Minimal • Dark • #1C3A2B", WidgetCategory.CLOCKS, "🕑"),
    LiveWidgetInfo("Clock • Arch #006", "2×2", "Pure flat 2D Arch • Dark • #26282E", WidgetCategory.CLOCKS, "🕑"),
    LiveWidgetInfo("Analog • Rounded #007", "2×2", "Pure flat 2D Rounded • Light • #D9CCF3", WidgetCategory.CLOCKS, "⌚"),
    LiveWidgetInfo("Analog • Pill #008", "4×2", "Pure flat 2D Pill • Light • #A2DEE6", WidgetCategory.CLOCKS, "⌚"),
    LiveWidgetInfo("Analog • Scallop #009", "2×2", "Pure flat 2D Scallop • Light • #F4C4C0", WidgetCategory.CLOCKS, "⌚"),
    LiveWidgetInfo("Analog • Tall #010", "2×4", "Pure flat 2D Tall • Dark • #1D2529", WidgetCategory.CLOCKS, "⌚"),
    LiveWidgetInfo("Analog • Minimal #011", "4×2", "Pure flat 2D Minimal • Dark • #2C2E35", WidgetCategory.CLOCKS, "⌚"),
    LiveWidgetInfo("Analog • Arch #012", "2×2", "Pure flat 2D Arch • Dark • #1E272A", WidgetCategory.CLOCKS, "⌚"),
    LiveWidgetInfo("Weather • Rounded #013", "2×2", "Pure flat 2D Rounded • Light • #F4E598", WidgetCategory.SYSTEM, "🌤️"),
    LiveWidgetInfo("Weather • Pill #014", "4×2", "Pure flat 2D Pill • Dark • #27282F", WidgetCategory.SYSTEM, "🌤️"),
    LiveWidgetInfo("Weather • Scallop #015", "2×2", "Pure flat 2D Scallop • Dark • #33273F", WidgetCategory.SYSTEM, "🌤️"),
    LiveWidgetInfo("Weather • Tall #016", "2×4", "Pure flat 2D Tall • Dark • #1B3829", WidgetCategory.SYSTEM, "🌤️"),
    LiveWidgetInfo("Weather • Minimal #017", "4×2", "Pure flat 2D Minimal • Dark • #1A2427", WidgetCategory.SYSTEM, "🌤️"),
    LiveWidgetInfo("Weather • Arch #018", "2×2", "Pure flat 2D Arch • Dark • #332840", WidgetCategory.SYSTEM, "🌤️"),
    LiveWidgetInfo("This Week • Rounded #019", "2×2", "Pure flat 2D Rounded • Dark • #1F282B", WidgetCategory.SYSTEM, "🌦️"),
    LiveWidgetInfo("This Week • Pill #020", "4×2", "Pure flat 2D Pill • Dark • #392D21", WidgetCategory.SYSTEM, "🌦️"),
    LiveWidgetInfo("This Week • Scallop #021", "2×2", "Pure flat 2D Scallop • Light • #F5D0E3", WidgetCategory.SYSTEM, "🌦️"),
    LiveWidgetInfo("This Week • Tall #022", "2×4", "Pure flat 2D Tall • Light • #BAD1F5", WidgetCategory.SYSTEM, "🌦️"),
    LiveWidgetInfo("This Week • Minimal #023", "4×2", "Pure flat 2D Minimal • Dark • #352A43", WidgetCategory.SYSTEM, "🌦️"),
    LiveWidgetInfo("This Week • Arch #024", "2×2", "Pure flat 2D Arch • Dark • #3F3225", WidgetCategory.SYSTEM, "🌦️"),
    LiveWidgetInfo("Battery • Rounded #025", "2×2", "Pure flat 2D Rounded • Dark • #213F2F", WidgetCategory.SYSTEM, "🔋"),
    LiveWidgetInfo("Battery • Pill #026", "4×2", "Pure flat 2D Pill • Light • #C3E5F7", WidgetCategory.SYSTEM, "🔋"),
    LiveWidgetInfo("Battery • Scallop #027", "2×2", "Pure flat 2D Scallop • Light • #B4E2C1", WidgetCategory.SYSTEM, "🔋"),
    LiveWidgetInfo("Battery • Tall #028", "2×4", "Pure flat 2D Tall • Light • #DBCDF6", WidgetCategory.SYSTEM, "🔋"),
    LiveWidgetInfo("Battery • Minimal #029", "4×2", "Pure flat 2D Minimal • Dark • #423425", WidgetCategory.SYSTEM, "🔋"),
    LiveWidgetInfo("Battery • Arch #030", "2×2", "Pure flat 2D Arch • Dark • #1F3D2E", WidgetCategory.SYSTEM, "🔋"),
    LiveWidgetInfo("Now Playing • Rounded #031", "2×2", "Pure flat 2D Rounded • Light • #BACFF1", WidgetCategory.CONTROLS, "🎵"),
    LiveWidgetInfo("Now Playing • Pill #032", "4×2", "Pure flat 2D Pill • Light • #F2C2D2", WidgetCategory.CONTROLS, "🎵"),
    LiveWidgetInfo("Now Playing • Scallop #033", "2×2", "Pure flat 2D Scallop • Light • #F3CE9C", WidgetCategory.CONTROLS, "🎵"),
    LiveWidgetInfo("Now Playing • Tall #034", "2×4", "Pure flat 2D Tall • Light • #ECDE95", WidgetCategory.CONTROLS, "🎵"),
    LiveWidgetInfo("Now Playing • Minimal #035", "4×2", "Pure flat 2D Minimal • Dark • #234232", WidgetCategory.CONTROLS, "🎵"),
    LiveWidgetInfo("Now Playing • Arch #036", "2×2", "Pure flat 2D Arch • Dark • #303138", WidgetCategory.CONTROLS, "🎵"),
    LiveWidgetInfo("Calendar • Rounded #037", "2×2", "Pure flat 2D Rounded • Light • #DBCDF7", WidgetCategory.PLANNING, "📅"),
    LiveWidgetInfo("Calendar • Pill #038", "4×2", "Pure flat 2D Pill • Light • #9FDFE7", WidgetCategory.PLANNING, "📅"),
    LiveWidgetInfo("Calendar • Scallop #039", "2×2", "Pure flat 2D Scallop • Light • #F5C7C2", WidgetCategory.PLANNING, "📅"),
    LiveWidgetInfo("Calendar • Tall #040", "2×4", "Pure flat 2D Tall • Dark • #1B2327", WidgetCategory.PLANNING, "📅"),
    LiveWidgetInfo("Calendar • Minimal #041", "4×2", "Pure flat 2D Minimal • Dark • #28292F", WidgetCategory.PLANNING, "📅"),
    LiveWidgetInfo("Calendar • Arch #042", "2×2", "Pure flat 2D Arch • Dark • #1C2327", WidgetCategory.PLANNING, "📅"),
    LiveWidgetInfo("Agenda • Rounded #043", "2×2", "Pure flat 2D Rounded • Light • #EFE198", WidgetCategory.PLANNING, "🗓️"),
    LiveWidgetInfo("Agenda • Pill #044", "4×2", "Pure flat 2D Pill • Dark • #2D2E35", WidgetCategory.PLANNING, "🗓️"),
    LiveWidgetInfo("Agenda • Scallop #045", "2×2", "Pure flat 2D Scallop • Dark • #372C44", WidgetCategory.PLANNING, "🗓️"),
    LiveWidgetInfo("Agenda • Tall #046", "2×4", "Pure flat 2D Tall • Dark • #1F3D2E", WidgetCategory.PLANNING, "🗓️"),
    LiveWidgetInfo("Agenda • Minimal #047", "4×2", "Pure flat 2D Minimal • Dark • #212C2F", WidgetCategory.PLANNING, "🗓️"),
    LiveWidgetInfo("Agenda • Arch #048", "2×2", "Pure flat 2D Arch • Dark • #382D45", WidgetCategory.PLANNING, "🗓️"),
    LiveWidgetInfo("Steps • Rounded #049", "2×2", "Pure flat 2D Rounded • Dark • #212C2E", WidgetCategory.WELLNESS, "👟"),
    LiveWidgetInfo("Steps • Pill #050", "4×2", "Pure flat 2D Pill • Dark • #3B2E22", WidgetCategory.WELLNESS, "👟"),
    LiveWidgetInfo("Steps • Scallop #051", "2×2", "Pure flat 2D Scallop • Light • #F4D4E5", WidgetCategory.WELLNESS, "👟"),
    LiveWidgetInfo("Steps • Tall #052", "2×4", "Pure flat 2D Tall • Light • #BFD4F5", WidgetCategory.WELLNESS, "👟"),
    LiveWidgetInfo("Steps • Minimal #053", "4×2", "Pure flat 2D Minimal • Dark • #362A43", WidgetCategory.WELLNESS, "👟"),
    LiveWidgetInfo("Steps • Arch #054", "2×2", "Pure flat 2D Arch • Dark • #3F3225", WidgetCategory.WELLNESS, "👟"),
    LiveWidgetInfo("Heart Rate • Rounded #055", "2×2", "Pure flat 2D Rounded • Dark • #203E2F", WidgetCategory.WELLNESS, "❤️"),
    LiveWidgetInfo("Heart Rate • Pill #056", "4×2", "Pure flat 2D Pill • Light • #C5E5F6", WidgetCategory.WELLNESS, "❤️"),
    LiveWidgetInfo("Heart Rate • Scallop #057", "2×2", "Pure flat 2D Scallop • Light • #B1DFBE", WidgetCategory.WELLNESS, "❤️"),
    LiveWidgetInfo("Heart Rate • Tall #058", "2×4", "Pure flat 2D Tall • Light • #DBCEF5", WidgetCategory.WELLNESS, "❤️"),
    LiveWidgetInfo("Heart Rate • Minimal #059", "4×2", "Pure flat 2D Minimal • Dark • #3E3124", WidgetCategory.WELLNESS, "❤️"),
    LiveWidgetInfo("Heart Rate • Arch #060", "2×2", "Pure flat 2D Arch • Dark • #223F30", WidgetCategory.WELLNESS, "❤️"),
    LiveWidgetInfo("Sleep • Rounded #061", "2×2", "Pure flat 2D Rounded • Light • #B9CFF1", WidgetCategory.WELLNESS, "😴"),
    LiveWidgetInfo("Sleep • Pill #062", "4×2", "Pure flat 2D Pill • Light • #F7C4D5", WidgetCategory.WELLNESS, "😴"),
    LiveWidgetInfo("Sleep • Scallop #063", "2×2", "Pure flat 2D Scallop • Light • #F5CF9A", WidgetCategory.WELLNESS, "😴"),
    LiveWidgetInfo("Sleep • Tall #064", "2×4", "Pure flat 2D Tall • Light • #F3E498", WidgetCategory.WELLNESS, "😴"),
    LiveWidgetInfo("Sleep • Minimal #065", "4×2", "Pure flat 2D Minimal • Dark • #213F2F", WidgetCategory.WELLNESS, "😴"),
    LiveWidgetInfo("Sleep • Arch #066", "2×2", "Pure flat 2D Arch • Dark • #2D2F36", WidgetCategory.WELLNESS, "😴"),
    LiveWidgetInfo("Water • Rounded #067", "2×2", "Pure flat 2D Rounded • Light • #D9CBF5", WidgetCategory.WELLNESS, "💧"),
    LiveWidgetInfo("Water • Pill #068", "4×2", "Pure flat 2D Pill • Light • #A0DFE8", WidgetCategory.WELLNESS, "💧"),
    LiveWidgetInfo("Water • Scallop #069", "2×2", "Pure flat 2D Scallop • Light • #F7C8C3", WidgetCategory.WELLNESS, "💧"),
    LiveWidgetInfo("Water • Tall #070", "2×4", "Pure flat 2D Tall • Dark • #1D2629", WidgetCategory.WELLNESS, "💧"),
    LiveWidgetInfo("Water • Minimal #071", "4×2", "Pure flat 2D Minimal • Dark • #2A2C34", WidgetCategory.WELLNESS, "💧"),
    LiveWidgetInfo("Water • Arch #072", "2×2", "Pure flat 2D Arch • Dark • #1E272A", WidgetCategory.WELLNESS, "💧"),
    LiveWidgetInfo("Prayer Times • Rounded #073", "2×2", "Pure flat 2D Rounded • Light • #EFE195", WidgetCategory.PLANNING, "🕌"),
    LiveWidgetInfo("Prayer Times • Pill #074", "4×2", "Pure flat 2D Pill • Dark • #2A2B32", WidgetCategory.PLANNING, "🕌"),
    LiveWidgetInfo("Prayer Times • Scallop #075", "2×2", "Pure flat 2D Scallop • Dark • #3A2F47", WidgetCategory.PLANNING, "🕌"),
    LiveWidgetInfo("Prayer Times • Tall #076", "2×4", "Pure flat 2D Tall • Dark • #1E3C2D", WidgetCategory.PLANNING, "🕌"),
    LiveWidgetInfo("Prayer Times • Minimal #077", "4×2", "Pure flat 2D Minimal • Dark • #202B2E", WidgetCategory.PLANNING, "🕌"),
    LiveWidgetInfo("Prayer Times • Arch #078", "2×2", "Pure flat 2D Arch • Dark • #382D45", WidgetCategory.PLANNING, "🕌"),
    LiveWidgetInfo("Chai Tracker • Rounded #079", "2×2", "Pure flat 2D Rounded • Dark • #20292D", WidgetCategory.WELLNESS, "☕"),
    LiveWidgetInfo("Chai Tracker • Pill #080", "4×2", "Pure flat 2D Pill • Dark • #3E3124", WidgetCategory.WELLNESS, "☕"),
    LiveWidgetInfo("Chai Tracker • Scallop #081", "2×2", "Pure flat 2D Scallop • Light • #F4CFE3", WidgetCategory.WELLNESS, "☕"),
    LiveWidgetInfo("Chai Tracker • Tall #082", "2×4", "Pure flat 2D Tall • Light • #BED3F5", WidgetCategory.WELLNESS, "☕"),
    LiveWidgetInfo("Chai Tracker • Minimal #083", "4×2", "Pure flat 2D Minimal • Dark • #362B43", WidgetCategory.WELLNESS, "☕"),
    LiveWidgetInfo("Chai Tracker • Arch #084", "2×2", "Pure flat 2D Arch • Dark • #3F3224", WidgetCategory.WELLNESS, "☕"),
    LiveWidgetInfo("YouTube • Rounded #085", "2×2", "Pure flat 2D Rounded • Dark • #1D3A2B", WidgetCategory.CONTROLS, "▶️"),
    LiveWidgetInfo("YouTube • Pill #086", "4×2", "Pure flat 2D Pill • Light • #C5E6F8", WidgetCategory.CONTROLS, "▶️"),
    LiveWidgetInfo("YouTube • Scallop #087", "2×2", "Pure flat 2D Scallop • Light • #B4E2C1", WidgetCategory.CONTROLS, "▶️"),
    LiveWidgetInfo("YouTube • Tall #088", "2×4", "Pure flat 2D Tall • Light • #DDD0F7", WidgetCategory.CONTROLS, "▶️"),
    LiveWidgetInfo("YouTube • Minimal #089", "4×2", "Pure flat 2D Minimal • Dark • #3B2E22", WidgetCategory.CONTROLS, "▶️"),
    LiveWidgetInfo("YouTube • Arch #090", "2×2", "Pure flat 2D Arch • Dark • #1D3A2B", WidgetCategory.CONTROLS, "▶️"),
    LiveWidgetInfo("Fastboot • Rounded #091", "2×2", "Pure flat 2D Rounded • Light • #B8CEF1", WidgetCategory.CONTROLS, "⚡"),
    LiveWidgetInfo("Fastboot • Pill #092", "4×2", "Pure flat 2D Pill • Light • #F5C3D4", WidgetCategory.CONTROLS, "⚡"),
    LiveWidgetInfo("Fastboot • Scallop #093", "2×2", "Pure flat 2D Scallop • Light • #F3CF9E", WidgetCategory.CONTROLS, "⚡"),
    LiveWidgetInfo("Fastboot • Tall #094", "2×4", "Pure flat 2D Tall • Light • #F2E294", WidgetCategory.CONTROLS, "⚡"),
    LiveWidgetInfo("Fastboot • Minimal #095", "4×2", "Pure flat 2D Minimal • Dark • #1F3F2E", WidgetCategory.CONTROLS, "⚡"),
    LiveWidgetInfo("Fastboot • Arch #096", "2×2", "Pure flat 2D Arch • Dark • #31333A", WidgetCategory.CONTROLS, "⚡"),
    LiveWidgetInfo("Search • Rounded #097", "2×2", "Pure flat 2D Rounded • Light • #D7CAF2", WidgetCategory.CONTROLS, "🔍"),
    LiveWidgetInfo("Search • Pill #098", "4×2", "Pure flat 2D Pill • Light • #9FDEE6", WidgetCategory.CONTROLS, "🔍"),
    LiveWidgetInfo("Search • Scallop #099", "2×2", "Pure flat 2D Scallop • Light • #F5C4BF", WidgetCategory.CONTROLS, "🔍"),
    LiveWidgetInfo("Search • Tall #100", "2×4", "Pure flat 2D Tall • Dark • #1D2529", WidgetCategory.CONTROLS, "🔍"),
    LiveWidgetInfo("Search • Minimal #101", "4×2", "Pure flat 2D Minimal • Dark • #2B2C33", WidgetCategory.CONTROLS, "🔍"),
    LiveWidgetInfo("Search • Arch #102", "2×2", "Pure flat 2D Arch • Dark • #1E262A", WidgetCategory.CONTROLS, "🔍"),
    LiveWidgetInfo("Wi-Fi • Rounded #103", "2×2", "Pure flat 2D Rounded • Light • #EEE097", WidgetCategory.CONTROLS, "📡"),
    LiveWidgetInfo("Wi-Fi • Pill #104", "4×2", "Pure flat 2D Pill • Dark • #2A2C33", WidgetCategory.CONTROLS, "📡"),
    LiveWidgetInfo("Wi-Fi • Scallop #105", "2×2", "Pure flat 2D Scallop • Dark • #372B44", WidgetCategory.CONTROLS, "📡"),
    LiveWidgetInfo("Wi-Fi • Tall #106", "2×4", "Pure flat 2D Tall • Dark • #203E2E", WidgetCategory.CONTROLS, "📡"),
    LiveWidgetInfo("Wi-Fi • Minimal #107", "4×2", "Pure flat 2D Minimal • Dark • #212D2F", WidgetCategory.CONTROLS, "📡"),
    LiveWidgetInfo("Wi-Fi • Arch #108", "2×2", "Pure flat 2D Arch • Dark • #3A2F47", WidgetCategory.CONTROLS, "📡"),
    LiveWidgetInfo("Bluetooth • Rounded #109", "2×2", "Pure flat 2D Rounded • Dark • #1E282B", WidgetCategory.CONTROLS, "🔵"),
    LiveWidgetInfo("Bluetooth • Pill #110", "4×2", "Pure flat 2D Pill • Dark • #3B2E21", WidgetCategory.CONTROLS, "🔵"),
    LiveWidgetInfo("Bluetooth • Scallop #111", "2×2", "Pure flat 2D Scallop • Light • #F3C7DE", WidgetCategory.CONTROLS, "🔵"),
    LiveWidgetInfo("Bluetooth • Tall #112", "2×4", "Pure flat 2D Tall • Light • #BFD4F5", WidgetCategory.CONTROLS, "🔵"),
    LiveWidgetInfo("Bluetooth • Minimal #113", "4×2", "Pure flat 2D Minimal • Dark • #372C45", WidgetCategory.CONTROLS, "🔵"),
    LiveWidgetInfo("Bluetooth • Arch #114", "2×2", "Pure flat 2D Arch • Dark • #3E3124", WidgetCategory.CONTROLS, "🔵"),
    LiveWidgetInfo("Flashlight • Rounded #115", "2×2", "Pure flat 2D Rounded • Dark • #1A3728", WidgetCategory.CONTROLS, "🔦"),
    LiveWidgetInfo("Flashlight • Pill #116", "4×2", "Pure flat 2D Pill • Light • #CCE7F8", WidgetCategory.CONTROLS, "🔦"),
    LiveWidgetInfo("Flashlight • Scallop #117", "2×2", "Pure flat 2D Scallop • Light • #AFE0BD", WidgetCategory.CONTROLS, "🔦"),
    LiveWidgetInfo("Flashlight • Tall #118", "2×4", "Pure flat 2D Tall • Light • #DBCEF8", WidgetCategory.CONTROLS, "🔦"),
    LiveWidgetInfo("Flashlight • Minimal #119", "4×2", "Pure flat 2D Minimal • Dark • #3A2D20", WidgetCategory.CONTROLS, "🔦"),
    LiveWidgetInfo("Flashlight • Arch #120", "2×2", "Pure flat 2D Arch • Dark • #1A3829", WidgetCategory.CONTROLS, "🔦"),
    LiveWidgetInfo("Airplane • Rounded #121", "2×2", "Pure flat 2D Rounded • Light • #C1D5F5", WidgetCategory.CONTROLS, "✈️"),
    LiveWidgetInfo("Airplane • Pill #122", "4×2", "Pure flat 2D Pill • Light • #F9C8D8", WidgetCategory.CONTROLS, "✈️"),
    LiveWidgetInfo("Airplane • Scallop #123", "2×2", "Pure flat 2D Scallop • Light • #F5D19E", WidgetCategory.CONTROLS, "✈️"),
    LiveWidgetInfo("Airplane • Tall #124", "2×4", "Pure flat 2D Tall • Light • #F6E89C", WidgetCategory.CONTROLS, "✈️"),
    LiveWidgetInfo("Airplane • Minimal #125", "4×2", "Pure flat 2D Minimal • Dark • #1A3829", WidgetCategory.CONTROLS, "✈️"),
    LiveWidgetInfo("Airplane • Arch #126", "2×2", "Pure flat 2D Arch • Dark • #28292F", WidgetCategory.CONTROLS, "✈️"),
    LiveWidgetInfo("Notes • Rounded #127", "2×2", "Pure flat 2D Rounded • Light • #DBCEF4", WidgetCategory.NOTES, "📝"),
    LiveWidgetInfo("Notes • Pill #128", "4×2", "Pure flat 2D Pill • Light • #99DBE4", WidgetCategory.NOTES, "📝"),
    LiveWidgetInfo("Notes • Scallop #129", "2×2", "Pure flat 2D Scallop • Light • #F5C8C4", WidgetCategory.NOTES, "📝"),
    LiveWidgetInfo("Notes • Tall #130", "2×4", "Pure flat 2D Tall • Dark • #1C2428", WidgetCategory.NOTES, "📝"),
    LiveWidgetInfo("Notes • Minimal #131", "4×2", "Pure flat 2D Minimal • Dark • #2A2C33", WidgetCategory.NOTES, "📝"),
    LiveWidgetInfo("Notes • Arch #132", "2×2", "Pure flat 2D Arch • Dark • #1F282A", WidgetCategory.NOTES, "📝"),
    LiveWidgetInfo("Reminder • Rounded #133", "2×2", "Pure flat 2D Rounded • Light • #EEE097", WidgetCategory.PLANNING, "🔔"),
    LiveWidgetInfo("Reminder • Pill #134", "4×2", "Pure flat 2D Pill • Dark • #2C2D33", WidgetCategory.PLANNING, "🔔"),
    LiveWidgetInfo("Reminder • Scallop #135", "2×2", "Pure flat 2D Scallop • Dark • #372C44", WidgetCategory.PLANNING, "🔔"),
    LiveWidgetInfo("Reminder • Tall #136", "2×4", "Pure flat 2D Tall • Dark • #203E2F", WidgetCategory.PLANNING, "🔔"),
    LiveWidgetInfo("Reminder • Minimal #137", "4×2", "Pure flat 2D Minimal • Dark • #232C2F", WidgetCategory.PLANNING, "🔔"),
    LiveWidgetInfo("Reminder • Arch #138", "2×2", "Pure flat 2D Arch • Dark • #382C44", WidgetCategory.PLANNING, "🔔"),
    LiveWidgetInfo("Timer • Rounded #139", "2×2", "Pure flat 2D Rounded • Dark • #1F282B", WidgetCategory.PLANNING, "⏱️"),
    LiveWidgetInfo("Timer • Pill #140", "4×2", "Pure flat 2D Pill • Dark • #392D21", WidgetCategory.PLANNING, "⏱️"),
    LiveWidgetInfo("Timer • Scallop #141", "2×2", "Pure flat 2D Scallop • Light • #F4CEE2", WidgetCategory.PLANNING, "⏱️"),
    LiveWidgetInfo("Timer • Tall #142", "2×4", "Pure flat 2D Tall • Light • #BFD3F3", WidgetCategory.PLANNING, "⏱️"),
    LiveWidgetInfo("Timer • Minimal #143", "4×2", "Pure flat 2D Minimal • Dark • #352942", WidgetCategory.PLANNING, "⏱️"),
    LiveWidgetInfo("Timer • Arch #144", "2×2", "Pure flat 2D Arch • Dark • #3E3225", WidgetCategory.PLANNING, "⏱️"),
    LiveWidgetInfo("Stopwatch • Rounded #145", "2×2", "Pure flat 2D Rounded • Dark • #1F3D2D", WidgetCategory.PLANNING, "⏲️"),
    LiveWidgetInfo("Stopwatch • Pill #146", "4×2", "Pure flat 2D Pill • Light • #C5E5F7", WidgetCategory.PLANNING, "⏲️"),
    LiveWidgetInfo("Stopwatch • Scallop #147", "2×2", "Pure flat 2D Scallop • Light • #AFDEBD", WidgetCategory.PLANNING, "⏲️"),
    LiveWidgetInfo("Stopwatch • Tall #148", "2×4", "Pure flat 2D Tall • Light • #D7C9F5", WidgetCategory.PLANNING, "⏲️"),
    LiveWidgetInfo("Stopwatch • Minimal #149", "4×2", "Pure flat 2D Minimal • Dark • #403224", WidgetCategory.PLANNING, "⏲️"),
    LiveWidgetInfo("Stopwatch • Arch #150", "2×2", "Pure flat 2D Arch • Dark • #1E3C2D", WidgetCategory.PLANNING, "⏲️"),
    LiveWidgetInfo("Currency • Rounded #151", "2×2", "Pure flat 2D Rounded • Light • #BBD0F3", WidgetCategory.PLANNING, "💱"),
    LiveWidgetInfo("Currency • Pill #152", "4×2", "Pure flat 2D Pill • Light • #F5C6D6", WidgetCategory.PLANNING, "💱"),
    LiveWidgetInfo("Currency • Scallop #153", "2×2", "Pure flat 2D Scallop • Light • #F4D1A0", WidgetCategory.PLANNING, "💱"),
    LiveWidgetInfo("Currency • Tall #154", "2×4", "Pure flat 2D Tall • Light • #F3E69C", WidgetCategory.PLANNING, "💱"),
    LiveWidgetInfo("Currency • Minimal #155", "4×2", "Pure flat 2D Minimal • Dark • #203F2F", WidgetCategory.PLANNING, "💱"),
    LiveWidgetInfo("Currency • Arch #156", "2×2", "Pure flat 2D Arch • Dark • #2D2E35", WidgetCategory.PLANNING, "💱"),
    LiveWidgetInfo("Budget • Rounded #157", "2×2", "Pure flat 2D Rounded • Light • #D7CAF0", WidgetCategory.PLANNING, "💰"),
    LiveWidgetInfo("Budget • Pill #158", "4×2", "Pure flat 2D Pill • Light • #A0DEE6", WidgetCategory.PLANNING, "💰"),
    LiveWidgetInfo("Budget • Scallop #159", "2×2", "Pure flat 2D Scallop • Light • #F1C3BE", WidgetCategory.PLANNING, "💰"),
    LiveWidgetInfo("Budget • Tall #160", "2×4", "Pure flat 2D Tall • Dark • #1F272B", WidgetCategory.PLANNING, "💰"),
    LiveWidgetInfo("Budget • Minimal #161", "4×2", "Pure flat 2D Minimal • Dark • #2D2F36", WidgetCategory.PLANNING, "💰"),
    LiveWidgetInfo("Budget • Arch #162", "2×2", "Pure flat 2D Arch • Dark • #212A2D", WidgetCategory.PLANNING, "💰"),
    LiveWidgetInfo("Savings • Rounded #163", "2×2", "Pure flat 2D Rounded • Light • #F3E497", WidgetCategory.PLANNING, "🏦"),
    LiveWidgetInfo("Savings • Pill #164", "4×2", "Pure flat 2D Pill • Dark • #292A30", WidgetCategory.PLANNING, "🏦"),
    LiveWidgetInfo("Savings • Scallop #165", "2×2", "Pure flat 2D Scallop • Dark • #332840", WidgetCategory.PLANNING, "🏦"),
    LiveWidgetInfo("Savings • Tall #166", "2×4", "Pure flat 2D Tall • Dark • #1C392B", WidgetCategory.PLANNING, "🏦"),
    LiveWidgetInfo("Savings • Minimal #167", "4×2", "Pure flat 2D Minimal • Dark • #1D2629", WidgetCategory.PLANNING, "🏦"),
    LiveWidgetInfo("Savings • Arch #168", "2×2", "Pure flat 2D Arch • Dark • #372C43", WidgetCategory.PLANNING, "🏦"),
    LiveWidgetInfo("Gaming • Rounded #169", "2×2", "Pure flat 2D Rounded • Dark • #252F32", WidgetCategory.CONTROLS, "🎮"),
    LiveWidgetInfo("Gaming • Pill #170", "4×2", "Pure flat 2D Pill • Dark • #3D3023", WidgetCategory.CONTROLS, "🎮"),
    LiveWidgetInfo("Gaming • Scallop #171", "2×2", "Pure flat 2D Scallop • Light • #F4CFE3", WidgetCategory.CONTROLS, "🎮"),
    LiveWidgetInfo("Gaming • Tall #172", "2×4", "Pure flat 2D Tall • Light • #BED3F4", WidgetCategory.CONTROLS, "🎮"),
    LiveWidgetInfo("Gaming • Minimal #173", "4×2", "Pure flat 2D Minimal • Dark • #3B3048", WidgetCategory.CONTROLS, "🎮"),
    LiveWidgetInfo("Gaming • Arch #174", "2×2", "Pure flat 2D Arch • Dark • #413426", WidgetCategory.CONTROLS, "🎮"),
    LiveWidgetInfo("Moon Phase • Rounded #175", "2×2", "Pure flat 2D Rounded • Dark • #213F30", WidgetCategory.SYSTEM, "🌕"),
    LiveWidgetInfo("Moon Phase • Pill #176", "4×2", "Pure flat 2D Pill • Light • #C0E3F6", WidgetCategory.SYSTEM, "🌕"),
    LiveWidgetInfo("Moon Phase • Scallop #177", "2×2", "Pure flat 2D Scallop • Light • #AFDEBD", WidgetCategory.SYSTEM, "🌕"),
    LiveWidgetInfo("Moon Phase • Tall #178", "2×4", "Pure flat 2D Tall • Light • #D7CAF2", WidgetCategory.SYSTEM, "🌕"),
    LiveWidgetInfo("Moon Phase • Minimal #179", "4×2", "Pure flat 2D Minimal • Dark • #403224", WidgetCategory.SYSTEM, "🌕"),
    LiveWidgetInfo("Moon Phase • Arch #180", "2×2", "Pure flat 2D Arch • Dark • #223F30", WidgetCategory.SYSTEM, "🌕"),
    LiveWidgetInfo("Air Quality • Rounded #181", "2×2", "Pure flat 2D Rounded • Light • #B8CEF2", WidgetCategory.SYSTEM, "🍃"),
    LiveWidgetInfo("Air Quality • Pill #182", "4×2", "Pure flat 2D Pill • Light • #F6C6D6", WidgetCategory.SYSTEM, "🍃"),
    LiveWidgetInfo("Air Quality • Scallop #183", "2×2", "Pure flat 2D Scallop • Light • #F1CD9B", WidgetCategory.SYSTEM, "🍃"),
    LiveWidgetInfo("Air Quality • Tall #184", "2×4", "Pure flat 2D Tall • Light • #F3E496", WidgetCategory.SYSTEM, "🍃"),
    LiveWidgetInfo("Air Quality • Minimal #185", "4×2", "Pure flat 2D Minimal • Dark • #203F2F", WidgetCategory.SYSTEM, "🍃"),
    LiveWidgetInfo("Air Quality • Arch #186", "2×2", "Pure flat 2D Arch • Dark • #2E3036", WidgetCategory.SYSTEM, "🍃"),
    LiveWidgetInfo("Screen Time • Rounded #187", "2×2", "Pure flat 2D Rounded • Light • #D7CAF3", WidgetCategory.SYSTEM, "📱"),
    LiveWidgetInfo("Screen Time • Pill #188", "4×2", "Pure flat 2D Pill • Light • #9EDCE4", WidgetCategory.SYSTEM, "📱"),
    LiveWidgetInfo("Screen Time • Scallop #189", "2×2", "Pure flat 2D Scallop • Light • #F4C4C0", WidgetCategory.SYSTEM, "📱"),
    LiveWidgetInfo("Screen Time • Tall #190", "2×4", "Pure flat 2D Tall • Dark • #1D2529", WidgetCategory.SYSTEM, "📱"),
    LiveWidgetInfo("Screen Time • Minimal #191", "4×2", "Pure flat 2D Minimal • Dark • #2C2E36", WidgetCategory.SYSTEM, "📱"),
    LiveWidgetInfo("Screen Time • Arch #192", "2×2", "Pure flat 2D Arch • Dark • #1E272B", WidgetCategory.SYSTEM, "📱"),
    LiveWidgetInfo("Habit • Rounded #193", "2×2", "Pure flat 2D Rounded • Light • #EFE094", WidgetCategory.WELLNESS, "🔥"),
    LiveWidgetInfo("Habit • Pill #194", "4×2", "Pure flat 2D Pill • Dark • #2B2C32", WidgetCategory.WELLNESS, "🔥"),
    LiveWidgetInfo("Habit • Scallop #195", "2×2", "Pure flat 2D Scallop • Dark • #382D45", WidgetCategory.WELLNESS, "🔥"),
    LiveWidgetInfo("Habit • Tall #196", "2×4", "Pure flat 2D Tall • Dark • #1F3C2D", WidgetCategory.WELLNESS, "🔥"),
    LiveWidgetInfo("Habit • Minimal #197", "4×2", "Pure flat 2D Minimal • Dark • #1F292C", WidgetCategory.WELLNESS, "🔥"),
    LiveWidgetInfo("Habit • Arch #198", "2×2", "Pure flat 2D Arch • Dark • #372C43", WidgetCategory.WELLNESS, "🔥"),
    LiveWidgetInfo("Parcel • Rounded #199", "2×2", "Pure flat 2D Rounded • Dark • #202A2D", WidgetCategory.PLANNING, "📦"),
    LiveWidgetInfo("Parcel • Pill #200", "4×2", "Pure flat 2D Pill • Dark • #413427", WidgetCategory.PLANNING, "📦"),
    LiveWidgetInfo("Parcel • Scallop #201", "2×2", "Pure flat 2D Scallop • Light • #F4D2E4", WidgetCategory.PLANNING, "📦"),
    LiveWidgetInfo("Parcel • Tall #202", "2×4", "Pure flat 2D Tall • Light • #B7CDF1", WidgetCategory.PLANNING, "📦"),
    LiveWidgetInfo("Parcel • Minimal #203", "4×2", "Pure flat 2D Minimal • Dark • #3A2F48", WidgetCategory.PLANNING, "📦"),
    LiveWidgetInfo("Parcel • Arch #204", "2×2", "Pure flat 2D Arch • Dark • #413426", WidgetCategory.PLANNING, "📦"),
    LiveWidgetInfo("Maps • Rounded #205", "2×2", "Pure flat 2D Rounded • Dark • #203D2E", WidgetCategory.CONTROLS, "🗺️"),
    LiveWidgetInfo("Maps • Pill #206", "4×2", "Pure flat 2D Pill • Light • #C3E4F7", WidgetCategory.CONTROLS, "🗺️"),
    LiveWidgetInfo("Maps • Scallop #207", "2×2", "Pure flat 2D Scallop • Light • #B0E0BE", WidgetCategory.CONTROLS, "🗺️"),
    LiveWidgetInfo("Maps • Tall #208", "2×4", "Pure flat 2D Tall • Light • #D9CBF6", WidgetCategory.CONTROLS, "🗺️"),
    LiveWidgetInfo("Maps • Minimal #209", "4×2", "Pure flat 2D Minimal • Dark • #3F3224", WidgetCategory.CONTROLS, "🗺️"),
    LiveWidgetInfo("Maps • Arch #210", "2×2", "Pure flat 2D Arch • Dark • #1E3B2C", WidgetCategory.CONTROLS, "🗺️"),
    LiveWidgetInfo("Contacts • Rounded #211", "2×2", "Pure flat 2D Rounded • Light • #BCD1F1", WidgetCategory.CONTROLS, "👤"),
    LiveWidgetInfo("Contacts • Pill #212", "4×2", "Pure flat 2D Pill • Light • #F6C2D4", WidgetCategory.CONTROLS, "👤"),
    LiveWidgetInfo("Contacts • Scallop #213", "2×2", "Pure flat 2D Scallop • Light • #F2CF9D", WidgetCategory.CONTROLS, "👤"),
    LiveWidgetInfo("Contacts • Tall #214", "2×4", "Pure flat 2D Tall • Light • #F0E399", WidgetCategory.CONTROLS, "👤"),
    LiveWidgetInfo("Contacts • Minimal #215", "4×2", "Pure flat 2D Minimal • Dark • #1E3C2C", WidgetCategory.CONTROLS, "👤"),
    LiveWidgetInfo("Contacts • Arch #216", "2×2", "Pure flat 2D Arch • Dark • #2E2F36", WidgetCategory.CONTROLS, "👤"),
    LiveWidgetInfo("Photo • Rounded #217", "2×2", "Pure flat 2D Rounded • Light • #D9CCF4", WidgetCategory.CONTROLS, "🖼️"),
    LiveWidgetInfo("Photo • Pill #218", "4×2", "Pure flat 2D Pill • Light • #9CDCE5", WidgetCategory.CONTROLS, "🖼️"),
    LiveWidgetInfo("Photo • Scallop #219", "2×2", "Pure flat 2D Scallop • Light • #F2C1BD", WidgetCategory.CONTROLS, "🖼️"),
    LiveWidgetInfo("Photo • Tall #220", "2×4", "Pure flat 2D Tall • Dark • #1D2529", WidgetCategory.CONTROLS, "🖼️"),
    LiveWidgetInfo("Photo • Minimal #221", "4×2", "Pure flat 2D Minimal • Dark • #2A2C32", WidgetCategory.CONTROLS, "🖼️"),
    LiveWidgetInfo("Photo • Arch #222", "2×2", "Pure flat 2D Arch • Dark • #1F282B", WidgetCategory.CONTROLS, "🖼️"),
    LiveWidgetInfo("Quote • Rounded #223", "2×2", "Pure flat 2D Rounded • Light • #EFE299", WidgetCategory.NOTES, "💬"),
    LiveWidgetInfo("Quote • Pill #224", "4×2", "Pure flat 2D Pill • Dark • #2E2F36", WidgetCategory.NOTES, "💬"),
    LiveWidgetInfo("Quote • Scallop #225", "2×2", "Pure flat 2D Scallop • Dark • #382C44", WidgetCategory.NOTES, "💬"),
    LiveWidgetInfo("Quote • Tall #226", "2×4", "Pure flat 2D Tall • Dark • #1F3C2D", WidgetCategory.NOTES, "💬"),
    LiveWidgetInfo("Quote • Minimal #227", "4×2", "Pure flat 2D Minimal • Dark • #1F292C", WidgetCategory.NOTES, "💬"),
    LiveWidgetInfo("Quote • Arch #228", "2×2", "Pure flat 2D Arch • Dark • #362B43", WidgetCategory.NOTES, "💬"),
    LiveWidgetInfo("Countdown • Rounded #229", "2×2", "Pure flat 2D Rounded • Dark • #22292D", WidgetCategory.CLOCKS, "⏳"),
    LiveWidgetInfo("Countdown • Pill #230", "4×2", "Pure flat 2D Pill • Dark • #3C2F23", WidgetCategory.CLOCKS, "⏳"),
    LiveWidgetInfo("Countdown • Scallop #231", "2×2", "Pure flat 2D Scallop • Light • #F1CEE0", WidgetCategory.CLOCKS, "⏳"),
    LiveWidgetInfo("Countdown • Tall #232", "2×4", "Pure flat 2D Tall • Light • #C0D4F4", WidgetCategory.CLOCKS, "⏳"),
    LiveWidgetInfo("Countdown • Minimal #233", "4×2", "Pure flat 2D Minimal • Dark • #352942", WidgetCategory.CLOCKS, "⏳"),
    LiveWidgetInfo("Countdown • Arch #234", "2×2", "Pure flat 2D Arch • Dark • #3D3125", WidgetCategory.CLOCKS, "⏳"),
    LiveWidgetInfo("Storage • Rounded #235", "2×2", "Pure flat 2D Rounded • Dark • #234132", WidgetCategory.SYSTEM, "💾"),
    LiveWidgetInfo("Storage • Pill #236", "4×2", "Pure flat 2D Pill • Light • #C3E3F5", WidgetCategory.SYSTEM, "💾"),
    LiveWidgetInfo("Storage • Scallop #237", "2×2", "Pure flat 2D Scallop • Light • #ABDBB9", WidgetCategory.SYSTEM, "💾"),
    LiveWidgetInfo("Storage • Tall #238", "2×4", "Pure flat 2D Tall • Light • #D8CAF4", WidgetCategory.SYSTEM, "💾"),
    LiveWidgetInfo("Storage • Minimal #239", "4×2", "Pure flat 2D Minimal • Dark • #403325", WidgetCategory.SYSTEM, "💾"),
    LiveWidgetInfo("Storage • Arch #240", "2×2", "Pure flat 2D Arch • Dark • #244132", WidgetCategory.SYSTEM, "💾"),
    LiveWidgetInfo("RAM • Rounded #241", "2×2", "Pure flat 2D Rounded • Light • #BCD1F2", WidgetCategory.SYSTEM, "🧠"),
    LiveWidgetInfo("RAM • Pill #242", "4×2", "Pure flat 2D Pill • Light • #F7C3D5", WidgetCategory.SYSTEM, "🧠"),
    LiveWidgetInfo("RAM • Scallop #243", "2×2", "Pure flat 2D Scallop • Light • #F5CD98", WidgetCategory.SYSTEM, "🧠"),
    LiveWidgetInfo("RAM • Tall #244", "2×4", "Pure flat 2D Tall • Light • #F4E597", WidgetCategory.SYSTEM, "🧠"),
    LiveWidgetInfo("RAM • Minimal #245", "4×2", "Pure flat 2D Minimal • Dark • #1F3D2E", WidgetCategory.SYSTEM, "🧠"),
    LiveWidgetInfo("RAM • Arch #246", "2×2", "Pure flat 2D Arch • Dark • #2D2E35", WidgetCategory.SYSTEM, "🧠"),
    LiveWidgetInfo("CPU Temp • Rounded #247", "2×2", "Pure flat 2D Rounded • Light • #DBCEF6", WidgetCategory.SYSTEM, "🌡️"),
    LiveWidgetInfo("CPU Temp • Pill #248", "4×2", "Pure flat 2D Pill • Light • #A4E1E9", WidgetCategory.SYSTEM, "🌡️"),
    LiveWidgetInfo("CPU Temp • Scallop #249", "2×2", "Pure flat 2D Scallop • Light • #F6C9C5", WidgetCategory.SYSTEM, "🌡️"),
    LiveWidgetInfo("CPU Temp • Tall #250", "2×4", "Pure flat 2D Tall • Dark • #1D2528", WidgetCategory.SYSTEM, "🌡️"),
    LiveWidgetInfo("CPU Temp • Minimal #251", "4×2", "Pure flat 2D Minimal • Dark • #292B32", WidgetCategory.SYSTEM, "🌡️"),
    LiveWidgetInfo("CPU Temp • Arch #252", "2×2", "Pure flat 2D Arch • Dark • #1D2629", WidgetCategory.SYSTEM, "🌡️"),
    LiveWidgetInfo("Mobile Data • Rounded #253", "2×2", "Pure flat 2D Rounded • Light • #F1E49A", WidgetCategory.SYSTEM, "📶"),
    LiveWidgetInfo("Mobile Data • Pill #254", "4×2", "Pure flat 2D Pill • Dark • #27292F", WidgetCategory.SYSTEM, "📶"),
    LiveWidgetInfo("Mobile Data • Scallop #255", "2×2", "Pure flat 2D Scallop • Dark • #362B43", WidgetCategory.SYSTEM, "📶"),
    LiveWidgetInfo("Mobile Data • Tall #256", "2×4", "Pure flat 2D Tall • Dark • #1D3A2B", WidgetCategory.SYSTEM, "📶"),
    LiveWidgetInfo("Mobile Data • Minimal #257", "4×2", "Pure flat 2D Minimal • Dark • #1E292C", WidgetCategory.SYSTEM, "📶"),
    LiveWidgetInfo("Mobile Data • Arch #258", "2×2", "Pure flat 2D Arch • Dark • #362A43", WidgetCategory.SYSTEM, "📶"),
    LiveWidgetInfo("Hotspot • Rounded #259", "2×2", "Pure flat 2D Rounded • Dark • #1A2225", WidgetCategory.CONTROLS, "📲"),
    LiveWidgetInfo("Hotspot • Pill #260", "4×2", "Pure flat 2D Pill • Dark • #3B2E21", WidgetCategory.CONTROLS, "📲"),
    LiveWidgetInfo("Hotspot • Scallop #261", "2×2", "Pure flat 2D Scallop • Light • #F6CDE3", WidgetCategory.CONTROLS, "📲"),
    LiveWidgetInfo("Hotspot • Tall #262", "2×4", "Pure flat 2D Tall • Light • #C0D5F7", WidgetCategory.CONTROLS, "📲"),
    LiveWidgetInfo("Hotspot • Minimal #263", "4×2", "Pure flat 2D Minimal • Dark • #332741", WidgetCategory.CONTROLS, "📲"),
    LiveWidgetInfo("Hotspot • Arch #264", "2×2", "Pure flat 2D Arch • Dark • #392D20", WidgetCategory.CONTROLS, "📲"),
    LiveWidgetInfo("Alarm • Rounded #265", "2×2", "Pure flat 2D Rounded • Dark • #244333", WidgetCategory.CLOCKS, "⏰"),
    LiveWidgetInfo("Alarm • Pill #266", "4×2", "Pure flat 2D Pill • Light • #BEE2F6", WidgetCategory.CLOCKS, "⏰"),
    LiveWidgetInfo("Alarm • Scallop #267", "2×2", "Pure flat 2D Scallop • Light • #ABDCBA", WidgetCategory.CLOCKS, "⏰"),
    LiveWidgetInfo("Alarm • Tall #268", "2×4", "Pure flat 2D Tall • Light • #DACDF4", WidgetCategory.CLOCKS, "⏰"),
    LiveWidgetInfo("Alarm • Minimal #269", "4×2", "Pure flat 2D Minimal • Dark • #413325", WidgetCategory.CLOCKS, "⏰"),
    LiveWidgetInfo("Alarm • Arch #270", "2×2", "Pure flat 2D Arch • Dark • #224131", WidgetCategory.CLOCKS, "⏰"),
    LiveWidgetInfo("World Clock • Rounded #271", "2×2", "Pure flat 2D Rounded • Light • #BACFF0", WidgetCategory.CLOCKS, "🌍"),
    LiveWidgetInfo("World Clock • Pill #272", "4×2", "Pure flat 2D Pill • Light • #F4C7D6", WidgetCategory.CLOCKS, "🌍"),
    LiveWidgetInfo("World Clock • Scallop #273", "2×2", "Pure flat 2D Scallop • Light • #F1CD9B", WidgetCategory.CLOCKS, "🌍"),
    LiveWidgetInfo("World Clock • Tall #274", "2×4", "Pure flat 2D Tall • Light • #F2E395", WidgetCategory.CLOCKS, "🌍"),
    LiveWidgetInfo("World Clock • Minimal #275", "4×2", "Pure flat 2D Minimal • Dark • #1F3D2D", WidgetCategory.CLOCKS, "🌍"),
    LiveWidgetInfo("World Clock • Arch #276", "2×2", "Pure flat 2D Arch • Dark • #313339", WidgetCategory.CLOCKS, "🌍"),
    LiveWidgetInfo("Sunset • Rounded #277", "2×2", "Pure flat 2D Rounded • Light • #D4C6EF", WidgetCategory.CLOCKS, "🌅"),
    LiveWidgetInfo("Sunset • Pill #278", "4×2", "Pure flat 2D Pill • Light • #A1DEE6", WidgetCategory.CLOCKS, "🌅"),
    LiveWidgetInfo("Sunset • Scallop #279", "2×2", "Pure flat 2D Scallop • Light • #F5C7C2", WidgetCategory.CLOCKS, "🌅"),
    LiveWidgetInfo("Sunset • Tall #280", "2×4", "Pure flat 2D Tall • Dark • #1E272A", WidgetCategory.CLOCKS, "🌅"),
    LiveWidgetInfo("Sunset • Minimal #281", "4×2", "Pure flat 2D Minimal • Dark • #31343C", WidgetCategory.CLOCKS, "🌅"),
    LiveWidgetInfo("Sunset • Arch #282", "2×2", "Pure flat 2D Arch • Dark • #202A2D", WidgetCategory.CLOCKS, "🌅"),
    LiveWidgetInfo("Rain • Rounded #283", "2×2", "Pure flat 2D Rounded • Light • #F6E79A", WidgetCategory.SYSTEM, "🌧️"),
    LiveWidgetInfo("Rain • Pill #284", "4×2", "Pure flat 2D Pill • Dark • #27282E", WidgetCategory.SYSTEM, "🌧️"),
    LiveWidgetInfo("Rain • Scallop #285", "2×2", "Pure flat 2D Scallop • Dark • #32273E", WidgetCategory.SYSTEM, "🌧️"),
    LiveWidgetInfo("Rain • Tall #286", "2×4", "Pure flat 2D Tall • Dark • #1C392B", WidgetCategory.SYSTEM, "🌧️"),
    LiveWidgetInfo("Rain • Minimal #287", "4×2", "Pure flat 2D Minimal • Dark • #1B2428", WidgetCategory.SYSTEM, "🌧️"),
    LiveWidgetInfo("Rain • Arch #288", "2×2", "Pure flat 2D Arch • Dark • #32283E", WidgetCategory.SYSTEM, "🌧️"),
    LiveWidgetInfo("Workout • Rounded #289", "2×2", "Pure flat 2D Rounded • Dark • #1F292C", WidgetCategory.WELLNESS, "🏋️"),
    LiveWidgetInfo("Workout • Pill #290", "4×2", "Pure flat 2D Pill • Dark • #3B2F22", WidgetCategory.WELLNESS, "🏋️"),
    LiveWidgetInfo("Workout • Scallop #291", "2×2", "Pure flat 2D Scallop • Light • #F3CDE1", WidgetCategory.WELLNESS, "🏋️"),
    LiveWidgetInfo("Workout • Tall #292", "2×4", "Pure flat 2D Tall • Light • #C0D4F5", WidgetCategory.WELLNESS, "🏋️"),
    LiveWidgetInfo("Workout • Minimal #293", "4×2", "Pure flat 2D Minimal • Dark • #372B44", WidgetCategory.WELLNESS, "🏋️"),
    LiveWidgetInfo("Workout • Arch #294", "2×2", "Pure flat 2D Arch • Dark • #3E3124", WidgetCategory.WELLNESS, "🏋️"),
    LiveWidgetInfo("Reading • Rounded #295", "2×2", "Pure flat 2D Rounded • Dark • #213F30", WidgetCategory.NOTES, "📖"),
    LiveWidgetInfo("Reading • Pill #296", "4×2", "Pure flat 2D Pill • Light • #C6E3F4", WidgetCategory.NOTES, "📖"),
    LiveWidgetInfo("Reading • Scallop #297", "2×2", "Pure flat 2D Scallop • Light • #ADDDBC", WidgetCategory.NOTES, "📖"),
    LiveWidgetInfo("Reading • Tall #298", "2×4", "Pure flat 2D Tall • Light • #D8CBF4", WidgetCategory.NOTES, "📖"),
    LiveWidgetInfo("Reading • Minimal #299", "4×2", "Pure flat 2D Minimal • Dark • #3E3124", WidgetCategory.NOTES, "📖"),
    LiveWidgetInfo("Reading • Arch #300", "2×2", "Pure flat 2D Arch • Dark • #1F3D2D", WidgetCategory.NOTES, "📖")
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

    val filteredWidgets = remember(selectedCat) {
        if (selectedCat == WidgetCategory.ALL) liveWidgets
        else liveWidgets.filter { it.category == selectedCat }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = padding.calculateTopPadding() + 10.dp,
                bottom = padding.calculateBottomPadding()
            )
    ) {
        // Vibrant Hero Header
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
                    letterSpacing = 0.6.sp,
                    color = selectedCat.accent
                )
                Text(
                    "${liveWidgets.size} live native widgets • Pure Flat 2D • Live Material You",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onRefreshAll) {
                Icon(Icons.Filled.Refresh, contentDescription = "Refresh all", tint = selectedCat.accent)
            }
        }

        Spacer(Modifier.height(10.dp))

        // Live Device Stats Hero Card
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                selectedCat.accent.copy(alpha = 0.85f),
                                Color(0xFF1A73E8).copy(alpha = 0.78f)
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("LIVE DEVICE PULSE", color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("Battery ${snap.batteryPercent}% • ${snap.storageFreeGb} GB free", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text("Long-press home screen → Widgets → M3 FOR GALAXY", color = Color.White.copy(alpha = 0.88f), fontSize = 11.sp)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Bright Animated Category Chips (real counts!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WidgetCategory.entries.forEach { cat ->
                val count = if (cat == WidgetCategory.ALL) liveWidgets.size else liveWidgets.count { it.category == cat }
                val isSel = selectedCat == cat
                val chipScale by animateFloatAsState(
                    targetValue = if (isSel) 1.05f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "chipScale"
                )
                FilterChip(
                    modifier = Modifier.scale(chipScale),
                    selected = isSel,
                    onClick = { selectedCat = cat },
                    label = {
                        Text(
                            "${cat.label} ($count)",
                            fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = cat.accent.copy(alpha = 0.28f),
                        selectedLabelColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Animated Live Widgets List
        AnimatedContent(
            targetState = selectedCat,
            transitionSpec = {
                (fadeIn() + slideInHorizontally { it / 12 }).togetherWith(fadeOut())
            },
            label = "catSwitch",
            modifier = Modifier.weight(1f)
        ) { activeCat ->
            val itemsToShow = if (activeCat == WidgetCategory.ALL) liveWidgets else liveWidgets.filter { it.category == activeCat }
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsToShow.forEach { w ->
                    item(key = w.title) {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    w.category.accent,
                                                    w.category.accent.copy(alpha = 0.55f)
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(w.emoji, fontSize = 22.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(w.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        w.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(w.category.accent.copy(alpha = 0.22f))
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        w.grid,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = w.category.accent
                                    )
                                }
                            }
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
