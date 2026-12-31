package com.pulsem3.widgets.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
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

data class TodoItem(
    val id: String,
    val title: String,
    val done: Boolean
)

data class WidgetSettings(
    val palette: PalettePreset = PalettePreset.DYNAMIC,
    val use24HourClock: Boolean = false,
    val waterCount: Int = 3,
    val waterGoal: Int = 8,
    val stickyNote: String = "Ship Pulse M3 Widgets v1.0 to Google Play.",
    val focusMinutes: Int = 25,
    val focusRunning: Boolean = false,
    val todos: List<TodoItem> = defaultTodos
)

val defaultTodos = listOf(
    TodoItem("1", "Test widgets on Pixel & One UI", false),
    TodoItem("2", "Polish Play Store screenshots", false),
    TodoItem("3", "Invite 15 closed-test friends", true)
)

object WidgetPrefsKeys {
    val PALETTE = stringPreferencesKey("palette_preset")
    val USE_24H = booleanPreferencesKey("use_24h_clock")
    val WATER_COUNT = intPreferencesKey("water_count")
    val WATER_GOAL = intPreferencesKey("water_goal")
    val STICKY_NOTE = stringPreferencesKey("sticky_note")
    val FOCUS_MINUTES = intPreferencesKey("focus_minutes")
    val FOCUS_RUNNING = booleanPreferencesKey("focus_running")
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
            use24HourClock = prefs[WidgetPrefsKeys.USE_24H] ?: false,
            waterCount = prefs[WidgetPrefsKeys.WATER_COUNT] ?: 3,
            waterGoal = (prefs[WidgetPrefsKeys.WATER_GOAL] ?: 8).coerceIn(1, 20),
            stickyNote = prefs[WidgetPrefsKeys.STICKY_NOTE]
                ?: "Ship Pulse M3 Widgets v1.0 to Google Play.",
            focusMinutes = prefs[WidgetPrefsKeys.FOCUS_MINUTES] ?: 25,
            focusRunning = prefs[WidgetPrefsKeys.FOCUS_RUNNING] ?: false,
            todos = TodoCodec.decode(prefs[WidgetPrefsKeys.TODOS_RAW])
        )
    }

    suspend fun setPalette(preset: PalettePreset) {
        context.widgetDataStore.edit { it[WidgetPrefsKeys.PALETTE] = preset.id }
    }

    suspend fun setUse24Hour(use24h: Boolean) {
        context.widgetDataStore.edit { it[WidgetPrefsKeys.USE_24H] = use24h }
    }

    suspend fun toggleUse24Hour() {
        context.widgetDataStore.edit {
            val current = it[WidgetPrefsKeys.USE_24H] ?: false
            it[WidgetPrefsKeys.USE_24H] = !current
        }
    }

    suspend fun adjustWater(delta: Int) {
        context.widgetDataStore.edit { prefs ->
            val goal = (prefs[WidgetPrefsKeys.WATER_GOAL] ?: 8).coerceIn(1, 20)
            val current = prefs[WidgetPrefsKeys.WATER_COUNT] ?: 3
            prefs[WidgetPrefsKeys.WATER_COUNT] = (current + delta).coerceIn(0, goal * 2)
        }
    }

    suspend fun resetWater() {
        context.widgetDataStore.edit { it[WidgetPrefsKeys.WATER_COUNT] = 0 }
    }

    suspend fun setWaterGoal(goal: Int) {
        context.widgetDataStore.edit { it[WidgetPrefsKeys.WATER_GOAL] = goal.coerceIn(1, 20) }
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
            val current = it[WidgetPrefsKeys.FOCUS_RUNNING] ?: false
            it[WidgetPrefsKeys.FOCUS_RUNNING] = !current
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
            val updated = (listOf(TodoItem(newId, clean, false)) + current).take(6)
            prefs[WidgetPrefsKeys.TODOS_RAW] = TodoCodec.encode(updated)
        }
    }

    suspend fun clearCompletedTodos() {
        context.widgetDataStore.edit { prefs ->
            val remaining = TodoCodec.decode(prefs[WidgetPrefsKeys.TODOS_RAW]).filterNot { it.done }
            prefs[WidgetPrefsKeys.TODOS_RAW] = TodoCodec.encode(remaining)
        }
    }
}
