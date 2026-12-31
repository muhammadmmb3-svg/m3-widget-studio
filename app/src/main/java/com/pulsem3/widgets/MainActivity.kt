package com.pulsem3.widgets

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pulsem3.widgets.data.PalettePreset
import com.pulsem3.widgets.data.WidgetRepository
import com.pulsem3.widgets.data.WidgetSettings
import com.pulsem3.widgets.ui.theme.PulseM3Theme
import com.pulsem3.widgets.widgets.BatterySystemWidgetReceiver
import com.pulsem3.widgets.widgets.ClockDateWidgetReceiver
import com.pulsem3.widgets.widgets.FocusTimerWidgetReceiver
import com.pulsem3.widgets.widgets.HydrationHabitWidgetReceiver
import com.pulsem3.widgets.widgets.PulseGlanceTheme
import com.pulsem3.widgets.widgets.QuickTodoWidgetReceiver
import com.pulsem3.widgets.widgets.StickyNoteWidgetReceiver
import kotlinx.coroutines.launch

data class WidgetCatalogItem(
    val title: String,
    val subtitle: String,
    val category: String,
    val sizeLabel: String,
    val icon: ImageVector,
    val receiverClass: Class<*>
)

private val catalog = listOf(
    WidgetCatalogItem("Clock & Date", "Tap on home screen to toggle 12/24h", "Time", "3×2", Icons.Rounded.Schedule, ClockDateWidgetReceiver::class.java),
    WidgetCatalogItem("System & Battery", "Live battery, RAM & free storage", "System", "3×2", Icons.Rounded.BatteryChargingFull, BatterySystemWidgetReceiver::class.java),
    WidgetCatalogItem("Water Tracker", "One-tap +1 / -1 daily hydration log", "Habits", "2×2", Icons.Rounded.WaterDrop, HydrationHabitWidgetReceiver::class.java),
    WidgetCatalogItem("Quick To-Do", "Interactive checklist on home screen", "Productivity", "4×2", Icons.Rounded.CheckCircle, QuickTodoWidgetReceiver::class.java),
    WidgetCatalogItem("Sticky Note", "Clean M3 card synced with app", "Productivity", "3×2", Icons.Rounded.StickyNote2, StickyNoteWidgetReceiver::class.java),
    WidgetCatalogItem("Focus Timer", "15m / 25m / 50m Pomodoro presets", "Productivity", "3×2", Icons.Rounded.Timer, FocusTimerWidgetReceiver::class.java)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val repo = remember { WidgetRepository(applicationContext) }
            val settings by repo.settingsFlow.collectAsState(initial = WidgetSettings())
            PulseM3Theme(preset = settings.palette) {
                WidgetStudioScreen(repo = repo, settings = settings)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetStudioScreen(repo: WidgetRepository, settings: WidgetSettings) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var selectedCategory by remember { mutableStateOf("All") }
    var noteInput by remember(settings.stickyNote) { mutableStateOf(settings.stickyNote) }
    var newTodoInput by remember { mutableStateOf("") }

    val categories = listOf("All", "Time", "System", "Habits", "Productivity")
    val filtered = remember(selectedCategory) {
        if (selectedCategory == "All") catalog else catalog.filter { it.category == selectedCategory }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text("Pulse M3 Widgets", fontWeight = FontWeight.Bold) },
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Theme Palette",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PalettePreset.entries) { preset ->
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
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "24-Hour Clock Format",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Updates your Clock widget immediately",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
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

            item {
                Text(
                    "Widget Gallery",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            items(filtered) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(12.dp)
                        ) {
                            Icon(
                                item.icon,
                                contentDescription = item.title,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    item.sizeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = {
                                val manager = AppWidgetManager.getInstance(context)
                                val provider = ComponentName(context, item.receiverClass)
                                if (manager.isRequestPinAppWidgetSupported) {
                                    manager.requestPinAppWidget(provider, null, null)
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Long-press your home screen to add ${item.title}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.PushPin, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Pin")
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Edit Sticky Note Widget", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = noteInput,
                            onValueChange = { noteInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Write a note to display on your home screen…") },
                            minLines = 2
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                scope.launch {
                                    repo.setStickyNote(noteInput)
                                    PulseGlanceTheme.refreshAllWidgets(context)
                                    Toast.makeText(context, "Sticky Note widget updated", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Text("Save & Sync Widget")
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Quick To-Do Widget Items", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            TextButton(
                                onClick = {
                                    scope.launch {
                                        repo.clearCompletedTodos()
                                        PulseGlanceTheme.refreshAllWidgets(context)
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Clear done")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newTodoInput,
                                onValueChange = { newTodoInput = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                placeholder = { Text("Add task…") }
                            )
                            Spacer(Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    if (newTodoInput.isNotBlank()) {
                                        scope.launch {
                                            repo.addTodo(newTodoInput)
                                            newTodoInput = ""
                                            PulseGlanceTheme.refreshAllWidgets(context)
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add task")
                            }
                        }
                    }
                }
            }
        }
    }
}
