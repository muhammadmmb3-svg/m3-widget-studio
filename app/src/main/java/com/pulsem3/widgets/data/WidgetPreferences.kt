package com.pulsem3.widgets.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.widgetDataStore: DataStore<Preferences> by preferencesDataStore(name = "pulse_m3_widgets")

enum class PalettePreset(val id: String, val label: String) {
    DYNAMIC("dynamic", "Material You"),
    VIOLET("violet", "Expressive Violet"),
    MINT("mint", "Mint Calm"),
    AMOLED("amoled", "AMOLED Dark"),
    SUNSET("sunset", "Warm Sunset");

    companion object {
        fun fromId(id: String?): PalettePreset = entries.firstOrNull { it.id == id } ?: DYNAMIC
    }
}

enum class AppBgMode(val id: String, val label: String) {
    AMOLED("amoled", "AMOLED"),
    SOLID("solid", "Solid"),
    GRADIENT("gradient", "Gradient"),
    WALLPAPER("wallpaper", "Wallpaper");

    companion object {
        fun fromId(id: String?): AppBgMode = entries.firstOrNull { it.id == id } ?: SOLID
    }
}

data class TodoItem(
    val id: String,
    val title: String,
    val done: Boolean
)

data class WidgetSettings(
    val palette: PalettePreset = PalettePreset.DYNAMIC,
    val appBgMode: AppBgMode = AppBgMode.AMOLED,
    val appBgDimPercent: Int = 55,
    val selectedWallpaper: String = "01-pixel-blue-oval.png",
    val selectedWidgetSkin: String = "001-analog-clock.png",
    val cornerRadiusDp: Int = 28,
    val opacityPercent: Int = 100,
    val use24HourClock: Boolean = false,
    val waterCount: Int = 3,
    val waterGoal: Int = 8,
    val stickyNote: String = "Ship Pulse M3 Widgets v3!",
    val focusMinutes: Int = 25,
    val focusRunning: Boolean = false,
    val weatherCity: String = "Lahore",
    val weatherLat: Double = 31.5204,
    val weatherLon: Double = 74.3587,
    val weatherTempC: Int? = null,
    val weatherHighC: Int = 0,
    val weatherLowC: Int = 0,
    val weatherHumidity: Int = 0,
    val weatherCondition: String = "Tap to refresh",
    val weatherIcon: String = "🌤️",
    val habitName: String = "Daily Focus",
    val habitDaysMask: Int = 0b0111011,
    val rewardUnlocks: Int = 0,
    val todos: List<TodoItem> = defaultTodos
)

val defaultTodos = listOf(
    TodoItem("1", "Try the 4 new M3 Expressive widgets", false),
    TodoItem("2", "Pick a wallpaper from the 20-pack", false),
    TodoItem("3", "Set real AdMob IDs before upload", false)
)

object WidgetPrefsKeys {
    val PALETTE = stringPreferencesKey("palette_preset")
    val APP_BG_MODE = stringPreferencesKey("app_bg_mode")
    val APP_BG_DIM = intPreferencesKey("app_bg_dim_percent")
    val SELECTED_WALLPAPER = stringPreferencesKey("selected_wallpaper")
    val SELECTED_WIDGET_SKIN = stringPreferencesKey("selected_widget_skin")
    val CORNER_RADIUS = intPreferencesKey("corner_radius_dp")
    val OPACITY = intPreferencesKey("opacity_percent")
    val USE_24H = booleanPreferencesKey("use_24h_clock")
    val WATER_COUNT = intPreferencesKey("water_count")
    val WATER_GOAL = intPreferencesKey("water_goal")
    val STICKY_NOTE = stringPreferencesKey("sticky_note")
    val FOCUS_MINUTES = intPreferencesKey("focus_minutes")
    val FOCUS_RUNNING = booleanPreferencesKey("focus_running")
    val WEATHER_CITY = stringPreferencesKey("weather_city")
    val WEATHER_LAT = doublePreferencesKey("weather_lat")
    val WEATHER_LON = doublePreferencesKey("weather_lon")
    val WEATHER_TEMP = intPreferencesKey("weather_temp_c")
    val WEATHER_HIGH = intPreferencesKey("weather_high_c")
    val WEATHER_LOW = intPreferencesKey("weather_low_c")
    val WEATHER_HUMIDITY = intPreferencesKey("weather_humidity")
    val WEATHER_CONDITION = stringPreferencesKey("weather_condition")
    val WEATHER_ICON = stringPreferencesKey("weather_icon")
    val HABIT_NAME = stringPreferencesKey("habit_name")
    val HABIT_MASK = intPreferencesKey("habit_days_mask")
    val REWARD_UNLOCKS = intPreferencesKey("reward_unlocks")
    val TODOS_RAW = stringPreferencesKey("todos_raw")
}

object TodoCodec {
    fun encode(items: List<TodoItem>): String =
        items.joinToString("\n") { item ->
            "${item.id}|${if (item.done) "1" else "0"}|${item.title.replace("|", " ").replace("\n", " ")}"
        }

    fun decode(raw: String?): List<TodoItem> {
        if (raw.isNullOrBlank()) return defaultTodos
        return raw.lines()
            .mapNotNull { line ->
                val parts = line.split("|", limit = 3)
                if (parts.size < 3) null
                else TodoItem(id = parts[0], done = parts[1] == "1", title = parts[2])
            }
            .ifEmpty { defaultTodos }
    }
}

class WidgetRepository(private val context: Context) {

    val settingsFlow: Flow<WidgetSettings> = context.widgetDataStore.data.map { prefs ->
        WidgetSettings(
            palette = PalettePreset.fromId(prefs[WidgetPrefsKeys.PALETTE]),
            appBgMode = AppBgMode.fromId(prefs[WidgetPrefsKeys.APP_BG_MODE]),
            appBgDimPercent = (prefs[WidgetPrefsKeys.APP_BG_DIM] ?: 55).coerceIn(15, 90),
            selectedWallpaper = prefs[WidgetPrefsKeys.SELECTED_WALLPAPER] ?: "01-pixel-blue-oval.png",
            selectedWidgetSkin = prefs[WidgetPrefsKeys.SELECTED_WIDGET_SKIN] ?: "001-analog-clock.png",
            cornerRadiusDp = (prefs[WidgetPrefsKeys.CORNER_RADIUS] ?: 28).coerceIn(12, 36),
            opacityPercent = (prefs[WidgetPrefsKeys.OPACITY] ?: 100).coerceIn(45, 100),
            use24HourClock = prefs[WidgetPrefsKeys.USE_24H] ?: false,
            waterCount = prefs[WidgetPrefsKeys.WATER_COUNT] ?: 3,
            waterGoal = (prefs[WidgetPrefsKeys.WATER_GOAL] ?: 8).coerceIn(1, 20),
            stickyNote = prefs[WidgetPrefsKeys.STICKY_NOTE] ?: "Ship Pulse M3 Widgets v3!",
            focusMinutes = prefs[WidgetPrefsKeys.FOCUS_MINUTES] ?: 25,
            focusRunning = prefs[WidgetPrefsKeys.FOCUS_RUNNING] ?: false,
            weatherCity = prefs[WidgetPrefsKeys.WEATHER_CITY] ?: "Lahore",
            weatherLat = prefs[WidgetPrefsKeys.WEATHER_LAT] ?: 31.5204,
            weatherLon = prefs[WidgetPrefsKeys.WEATHER_LON] ?: 74.3587,
            weatherTempC = prefs[WidgetPrefsKeys.WEATHER_TEMP],
            weatherHighC = prefs[WidgetPrefsKeys.WEATHER_HIGH] ?: 0,
            weatherLowC = prefs[WidgetPrefsKeys.WEATHER_LOW] ?: 0,
            weatherHumidity = prefs[WidgetPrefsKeys.WEATHER_HUMIDITY] ?: 0,
            weatherCondition = prefs[WidgetPrefsKeys.WEATHER_CONDITION] ?: "Tap to refresh",
            weatherIcon = prefs[WidgetPrefsKeys.WEATHER_ICON] ?: "🌤️",
            habitName = prefs[WidgetPrefsKeys.HABIT_NAME] ?: "Daily Focus",
            habitDaysMask = prefs[WidgetPrefsKeys.HABIT_MASK] ?: 0b0111011,
            rewardUnlocks = prefs[WidgetPrefsKeys.REWARD_UNLOCKS] ?: 0,
            todos = TodoCodec.decode(prefs[WidgetPrefsKeys.TODOS_RAW])
        )
    }

    suspend fun setPalette(preset: PalettePreset) {
        context.widgetDataStore.edit { it[WidgetPrefsKeys.PALETTE] = preset.id }
    }

    suspend fun setAppBgMode(mode: AppBgMode) {
        context.widgetDataStore.edit { it[WidgetPrefsKeys.APP_BG_MODE] = mode.id }
    }

    suspend fun setAppBgDim(percent: Int) {
        context.widgetDataStore.edit { it[WidgetPrefsKeys.APP_BG_DIM] = percent.coerceIn(15, 90) }
    }

    suspend fun setSelectedWallpaper(fileName: String) {
        context.widgetDataStore.edit { it[WidgetPrefsKeys.SELECTED_WALLPAPER] = fileName }
    }

    suspend fun setSelectedWidgetSkin(fileName: String) {
        context.widgetDataStore.edit { it[WidgetPrefsKeys.SELECTED_WIDGET_SKIN] = fileName }
    }

    suspend fun setCornerRadius(dp: Int) {
        context.widgetDataStore.edit { it[WidgetPrefsKeys.CORNER_RADIUS] = dp.coerceIn(12, 36) }
    }

    suspend fun setOpacity(percent: Int) {
        context.widgetDataStore.edit { it[WidgetPrefsKeys.OPACITY] = percent.coerceIn(45, 100) }
    }

    suspend fun setUse24Hour(use24h: Boolean) {
        context.widgetDataStore.edit { it[WidgetPrefsKeys.USE_24H] = use24h }
    }

    suspend fun toggleUse24Hour() {
        context.widgetDataStore.edit {
            it[WidgetPrefsKeys.USE_24H] = !(it[WidgetPrefsKeys.USE_24H] ?: false)
        }
    }

    suspend fun adjustWater(delta: Int) {
        context.widgetDataStore.edit { prefs ->
            val goal = (prefs[WidgetPrefsKeys.WATER_GOAL] ?: 8).coerceIn(1, 20)
            val current = prefs[WidgetPrefsKeys.WATER_COUNT] ?: 3
            prefs[WidgetPrefsKeys.WATER_COUNT] = (current + delta).coerceIn(0, goal * 2)
        }
    }

    suspend fun setStickyNote(text: String) {
        context.widgetDataStore.edit { it[WidgetPrefsKeys.STICKY_NOTE] = text }
    }

    suspend fun setFocusPreset(minutes: Int) {
        context.widgetDataStore.edit {
            it[WidgetPrefsKeys.FOCUS_MINUTES] = minutes
            it[WidgetPrefsKeys.FOCUS_RUNNING] = false
        }
    }

    suspend fun toggleFocusRunning() {
        context.widgetDataStore.edit {
            it[WidgetPrefsKeys.FOCUS_RUNNING] = !(it[WidgetPrefsKeys.FOCUS_RUNNING] ?: false)
        }
    }

    suspend fun saveWeather(snap: WeatherSnapshot) {
        context.widgetDataStore.edit {
            it[WidgetPrefsKeys.WEATHER_TEMP] = snap.tempC
            it[WidgetPrefsKeys.WEATHER_HIGH] = snap.highC
            it[WidgetPrefsKeys.WEATHER_LOW] = snap.lowC
            it[WidgetPrefsKeys.WEATHER_HUMIDITY] = snap.humidity
            it[WidgetPrefsKeys.WEATHER_CONDITION] = snap.condition
            it[WidgetPrefsKeys.WEATHER_ICON] = snap.icon
        }
    }

    suspend fun setWeatherCity(city: String, lat: Double, lon: Double) {
        context.widgetDataStore.edit {
            it[WidgetPrefsKeys.WEATHER_CITY] = city
            it[WidgetPrefsKeys.WEATHER_LAT] = lat
            it[WidgetPrefsKeys.WEATHER_LON] = lon
        }
    }

    suspend fun toggleHabitToday() {
        context.widgetDataStore.edit { prefs ->
            val mask = prefs[WidgetPrefsKeys.HABIT_MASK] ?: 0b0111011
            prefs[WidgetPrefsKeys.HABIT_MASK] = mask xor (1 shl 6)
        }
    }

    suspend fun setHabitName(name: String) {
        context.widgetDataStore.edit { it[WidgetPrefsKeys.HABIT_NAME] = name.ifBlank { "Daily Focus" } }
    }

    suspend fun incrementRewardUnlocks() {
        context.widgetDataStore.edit {
            it[WidgetPrefsKeys.REWARD_UNLOCKS] = (it[WidgetPrefsKeys.REWARD_UNLOCKS] ?: 0) + 1
        }
    }

    suspend fun toggleTodo(id: String) {
        context.widgetDataStore.edit { prefs ->
            val updated = TodoCodec.decode(prefs[WidgetPrefsKeys.TODOS_RAW]).map { item ->
                if (item.id == id) item.copy(done = !item.done) else item
            }
            prefs[WidgetPrefsKeys.TODOS_RAW] = TodoCodec.encode(updated)
        }
    }

    suspend fun addTodo(title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        context.widgetDataStore.edit { prefs ->
            val current = TodoCodec.decode(prefs[WidgetPrefsKeys.TODOS_RAW])
            val newId = (System.currentTimeMillis() % 100000).toString()
            prefs[WidgetPrefsKeys.TODOS_RAW] = TodoCodec.encode((listOf(TodoItem(newId, clean, false)) + current).take(6))
        }
    }

    suspend fun clearCompletedTodos() {
        context.widgetDataStore.edit { prefs ->
            val remaining = TodoCodec.decode(prefs[WidgetPrefsKeys.TODOS_RAW]).filterNot { it.done }
            prefs[WidgetPrefsKeys.TODOS_RAW] = TodoCodec.encode(remaining)
        }
    }
}
