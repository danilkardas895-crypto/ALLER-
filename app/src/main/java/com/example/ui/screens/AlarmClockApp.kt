package com.example.ui.screens

import kotlinx.coroutines.flow.StateFlow
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Alarm
import com.example.data.DarkModeOption
import com.example.ui.AlarmViewModel
import com.example.ui.components.SmoothAnalogClock
import com.example.ui.components.DigitalClockView
import com.example.ui.theme.AlarmTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

// Soft background tags for custom alarm card themes
val softTagColorsLight = listOf(
    Color(0xFFEADDFF), // Lavender
    Color(0xFFC9F0CE), // Sage
    Color(0xFFFFD9DF), // Rose
    Color(0xFFB1ECFF), // Sky / Ocean
    Color(0xFFFFDCCF), // Peach
    Color(0xFFA7F2DD)  // Mint
)

val softTagColorsDark = listOf(
    Color(0xFF381E72), // Lavender
    Color(0xFF1B3822), // Sage
    Color(0xFF561D2B), // Rose
    Color(0xFF003541), // Sky / Ocean
    Color(0xFF542205), // Peach
    Color(0xFF00382D)  // Mint
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmClockApp(
    viewModel: AlarmViewModel,
    modifier: Modifier = Modifier
) {
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    val clockTime by viewModel.clockTime.collectAsStateWithLifecycle()
    val activeTriggeredAlarm by viewModel.activeTriggeredAlarm.collectAsStateWithLifecycle()
    
    // Preferences states
    val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()
    val is24HourFormat by viewModel.is24HourFormat.collectAsStateWithLifecycle()
    val snoozeDuration by viewModel.snoozeDuration.collectAsStateWithLifecycle()
    val alarmVolume by viewModel.alarmVolume.collectAsStateWithLifecycle()
    val isVibrateEnabled by viewModel.isVibrateEnabled.collectAsStateWithLifecycle()
    val darkModeOption by viewModel.darkModeOption.collectAsStateWithLifecycle()
    val defaultRingtone by viewModel.defaultRingtone.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) } // 0 = Alarms, 1 = Settings
    var showAddAlarmDialog by remember { mutableStateOf(false) }
    var alarmToEdit by remember { mutableStateOf<Alarm?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        // App Frame Content
        Scaffold(
            bottomBar = {
                NavigationBar(
                    modifier = Modifier.navigationBarsPadding(),
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        label = { Text("Будильник", fontWeight = FontWeight.SemiBold) },
                        icon = {
                            Icon(
                                imageVector = if (activeTab == 0) Icons.Filled.Alarm else Icons.Outlined.Alarm,
                                contentDescription = "Alarms tab"
                            )
                        }
                    )
                    NavigationBarItem(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        label = { Text("Настройки", fontWeight = FontWeight.SemiBold) },
                        icon = {
                            Icon(
                                imageVector = if (activeTab == 1) Icons.Filled.Settings else Icons.Outlined.Settings,
                                contentDescription = "Settings tab"
                            )
                        }
                    )
                }
            },
            floatingActionButton = {
                if (activeTab == 0) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            alarmToEdit = null
                            showAddAlarmDialog = true
                        },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                            .testTag("add_alarm_button"),
                        expanded = alarms.isEmpty(), // Always show icon + text text if empty
                        icon = { Icon(Icons.Filled.Add, "Add Alarm") },
                        text = { Text("Добавить", fontWeight = FontWeight.Bold) }
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Crossfade(targetState = activeTab, label = "tab_crossfade") { tabIndex ->
                    when (tabIndex) {
                        0 -> AlarmsTabScreen(
                            alarms = alarms,
                            clockTime = clockTime,
                            is24Hour = is24HourFormat,
                            onToggleAlarm = { viewModel.toggleAlarmEnabled(it) },
                            onDeleteAlarm = { viewModel.deleteAlarm(it) },
                            onEditAlarm = {
                                alarmToEdit = it
                                showAddAlarmDialog = true
                            },
                            onQuickTest = {
                                // Instantly trigger a quick test alarm
                                val testAlarm = Alarm(
                                    hour = clockTime.get(Calendar.HOUR_OF_DAY),
                                    minute = clockTime.get(Calendar.MINUTE),
                                    label = "Тестовый будильник",
                                    isEnabled = true,
                                    ringtone = defaultRingtone,
                                    isVibrate = isVibrateEnabled,
                                    colorTag = (0..5).random()
                                )
                                viewModel.triggerAlarm(testAlarm)
                            }
                        )
                        1 -> SettingsTabScreen(
                            viewModel = viewModel,
                            selectedTheme = currentTheme,
                            is24Hour = is24HourFormat,
                            snoozeMin = snoozeDuration,
                            volume = alarmVolume,
                            vibrate = isVibrateEnabled,
                            darkOption = darkModeOption,
                            ringtone = defaultRingtone
                        )
                    }
                }
            }
        }

        // Immersive Ringing Full Screen overlay
        if (activeTriggeredAlarm != null) {
            FullscreenRingingOverlay(
                alarm = activeTriggeredAlarm!!,
                is24Hour = is24HourFormat,
                onSnooze = { viewModel.snoozeActiveAlarm() },
                onDismiss = { viewModel.dismissActiveAlarm() }
            )
        }

        // Add / Edit Custom alarm Dialog
        if (showAddAlarmDialog) {
            AlarmInputDialog(
                alarm = alarmToEdit,
                defaultRingtone = defaultRingtone,
                onDismiss = { showAddAlarmDialog = false },
                onSave = { hour, minute, label, repeatDays, ringtone, colorTag ->
                    if (alarmToEdit == null) {
                        viewModel.addAlarm(hour, minute, label, repeatDays, ringtone, colorTag)
                    } else {
                        val updated = alarmToEdit!!.copy(
                            hour = hour,
                            minute = minute,
                            label = label,
                            repeatDays = repeatDays.sorted().joinToString(","),
                            ringtone = ringtone,
                            colorTag = colorTag,
                            isEnabled = true
                        )
                        viewModel.updateAlarm(updated)
                    }
                    showAddAlarmDialog = false
                }
            )
        }
    }
}

// -----------------------------------------------------------------
// ALARMS TAB SCREEN
// -----------------------------------------------------------------
@Composable
fun AlarmsTabScreen(
    alarms: List<Alarm>,
    clockTime: Calendar,
    is24Hour: Boolean,
    onToggleAlarm: (Alarm) -> Unit,
    onDeleteAlarm: (Alarm) -> Unit,
    onEditAlarm: (Alarm) -> Unit,
    onQuickTest: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        
        // Beautiful Sweep Clock Face
        Box(
            modifier = Modifier
                .width(230.dp)
                .height(230.dp)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            SmoothAnalogClock(
                time = clockTime,
                borderColor = MaterialTheme.colorScheme.primaryContainer
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Premium Digital Clock
        DigitalClockView(time = clockTime, is24Hour = is24Hour)

        Spacer(modifier = Modifier.height(20.dp))

        // Quick Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ваши Будильники",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Test Button
            FilledTonalButton(
                onClick = onQuickTest,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                ),
                modifier = Modifier.testTag("test_alarm_trigger")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Тест сейчас", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (alarms.isEmpty()) {
            // Empty State
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    EmptyStateIllustration()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Нет включенных будильников",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Создайте свой первый будильник, чтобы проснуться под гармоничную процедурную мелодию.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }
        } else {
            // List of alarms
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                alarms.forEach { alarm ->
                    AlarmCard(
                        alarm = alarm,
                        is24Hour = is24Hour,
                        onToggle = { onToggleAlarm(alarm) },
                        onDelete = { onDeleteAlarm(alarm) },
                        onEdit = { onEditAlarm(alarm) }
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(80.dp))
    }
}

// Single custom alarm Card with beautiful soft highlight and tag colors
@Composable
fun AlarmCard(
    alarm: Alarm,
    is24Hour: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val baseTagColor = if (isSystemDark) {
        softTagColorsDark.getOrElse(alarm.colorTag) { MaterialTheme.colorScheme.surface }
    } else {
        softTagColorsLight.getOrElse(alarm.colorTag) { MaterialTheme.colorScheme.surface }
    }

    val displayHour = if (is24Hour) alarm.hour else {
        val h = alarm.hour % 12
        if (h == 0) 12 else h
    }
    val amPmStr = if (is24Hour) "" else {
        if (alarm.hour >= 12) " PM" else " AM"
    }
    val timeFormatted = String.format("%02d:%02d", displayHour, alarm.minute)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(
            containerColor = baseTagColor.copy(alpha = if (alarm.isEnabled) 0.85f else 0.35f)
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category Icon Badge at the start of the card
            val categoryIcon = getCategoryIcon(alarm.colorTag)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = if (alarm.isEnabled) 0.6f else 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (alarm.isEnabled) 0.9f else 0.4f),
                    modifier = Modifier.size(22.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(14.dp))

            // Alarm Time and Info
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = timeFormatted,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        letterSpacing = (-1).sp
                    )
                    if (amPmStr.isNotEmpty()) {
                        Text(
                            text = amPmStr,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.padding(bottom = 4.dp, start = 2.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Title and Repeat information
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (alarm.label.isNotEmpty()) {
                        Text(
                            text = alarm.label,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = alarm.getRepeatDaysSummary(),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Sound name indicator with ringtone-specific SVG icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = getRingtoneIcon(alarm.ringtone),
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        text = alarm.ringtone,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            // Controls: Delete and Enable/Disable Switch
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(
                    onClick = onDelete,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete alarm",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Switch(
                    checked = alarm.isEnabled,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }
        }
    }
}

// -----------------------------------------------------------------
// SETTINGS TAB SCREEN
// -----------------------------------------------------------------
@Composable
fun SettingsTabScreen(
    viewModel: AlarmViewModel,
    selectedTheme: AlarmTheme,
    is24Hour: Boolean,
    snoozeMin: Int,
    volume: Float,
    vibrate: Boolean,
    darkOption: DarkModeOption,
    ringtone: String
) {
    var previewingRingtone by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Настройки приложения",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 4.dp, start = 8.dp)
        )

        // 1. Soft Dynamic Color Themes Selector
        SettingsGroup(
            title = "Пастельная Тема Оформления",
            icon = Icons.Outlined.Palette
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Выберите мягкий Google пастель-стиль для всего интерфейса приложения:",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(150.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(AlarmTheme.values()) { theme ->
                        val isSelected = theme == selectedTheme
                        val isDark = isSystemInDarkTheme()
                        
                        // Pick themed primary color representation
                        val displayColor = if (isDark) theme.darkScheme.primary else theme.lightScheme.primary
                        val selectionBack = if (isDark) theme.darkScheme.primaryContainer else theme.lightScheme.primaryContainer

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) selectionBack else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .clickable { viewModel.setTheme(theme) }
                                .padding(8.dp)
                                .testTag("theme_button_${theme.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(displayColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = if (isDark) theme.darkScheme.onPrimary else theme.lightScheme.onPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = theme.displayName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Alarm Trigger Sounds (Procedural Preview)
        SettingsGroup(
            title = "Мелодия Будильника",
            icon = Icons.Outlined.Audiotrack
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                val ringtones = listOf("Classic Bell", "Forest Birds", "Gentle Stream", "Ethereal Chimes")
                ringtones.forEach { name ->
                    val isSelected = name == ringtone
                    val isRingtonePlaying = previewingRingtone == name
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else Color.Transparent)
                            .clickable { viewModel.setDefaultRingtone(name) }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { viewModel.setDefaultRingtone(name) }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            
                            // Beautiful ringtone SVG/vector icon
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = getRingtoneIcon(name),
                                    contentDescription = name,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(10.dp))
                            
                            Column {
                                Text(
                                    text = name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = when (name) {
                                        "Classic Bell" -> "Классический переливистый звон колокольчика"
                                        "Forest Birds" -> "Нежные птичьи переливы леса"
                                        "Gentle Stream" -> "Успокаивающий шелест волн и ручья"
                                        else -> "Таинственные глубокие эмбиент аккорды"
                                    },
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }

                        // Play/Stop Audio Button
                        IconButton(
                            onClick = {
                                if (isRingtonePlaying) {
                                    viewModel.stopSoundPreview()
                                    previewingRingtone = null
                                } else {
                                    viewModel.previewSound(name)
                                    previewingRingtone = name
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isRingtonePlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = if (isRingtonePlaying) "Stop sound" else "Play sound",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)
                }
            }
        }

        // 3. System Preferences & General Options (Format, Snooze, Volume, Dark mode)
        SettingsGroup(
            title = "Общие Параметры",
            icon = Icons.Outlined.Tune
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Time Format Switch
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("24-часовой формат", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("Отображение времени в 24-часовом стиле", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = is24Hour,
                        onCheckedChange = { viewModel.set24HourFormat(it) },
                        modifier = Modifier.testTag("toggle_format")
                    )
                }

                Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)

                // Volume slider
                Column(modifier = Modifier.padding(vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Громкость будильника", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("${(volume * 100).toInt()}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.VolumeMute, "Mute", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Slider(
                            value = volume,
                            onValueChange = { viewModel.setAlarmVolume(it) },
                            valueRange = 0.1f..1.0f,
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp).testTag("volume_slider")
                        )
                        Icon(Icons.Filled.VolumeUp, "Max", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)

                // Snooze duration selector
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    Text("Длительность повтора (Snooze)", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Через какое время сработает будильник после откладывания:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    val snoozeOptions = listOf(5, 10, 15, 20)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        snoozeOptions.forEach { mins ->
                            val selected = mins == snoozeMin
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.setSnoozeDuration(mins) },
                                label = { Text("$mins мин", fontSize = 13.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)

                // Vibrate switch
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Вибрация", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("Вибрировать во время звонка будильника", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = vibrate,
                        onCheckedChange = { viewModel.setVibrateEnabled(it) }
                    )
                }

                Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)

                // Light / Dark themes settings chips
                Column(modifier = Modifier.padding(vertical = 10.dp)) {
                    Text("Режим интерфейса", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Выберите принудительное оформление:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DarkModeOption.values().forEach { option ->
                            val selected = option == darkOption
                            ElevatedFilterChip(
                                selected = selected,
                                onClick = { viewModel.setDarkModeOption(option) },
                                label = {
                                    Text(
                                        text = when(option) {
                                            DarkModeOption.SYSTEM -> "Система"
                                            DarkModeOption.LIGHT -> "Светлый"
                                            DarkModeOption.DARK -> "Темный"
                                        },
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun SettingsGroup(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(top = 16.dp, start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            content()
        }
    }
}


// -----------------------------------------------------------------
// FULLSCREEN ALARM RINGING UI OVERLAY (IMMERSED ARTISTIC SCREEN)
// -----------------------------------------------------------------
@Composable
fun FullscreenRingingOverlay(
    alarm: Alarm,
    is24Hour: Boolean,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit
) {
    // Infinite transition for breathing concentric pastel circles pulsing in and out (like waves)
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_animation")
    val pulseScale1 by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale_1"
    )
    val pulseAlpha1 by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha_1"
    )

    val pulseScale2 by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, delayMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale_2"
    )
    val pulseAlpha2 by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, delayMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha_2"
    )

    // Current living time updater just for the ringing display
    var ringTime by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            ringTime = Calendar.getInstance()
            delay(500)
        }
    }

    val displayHour = ringTime.get(if (is24Hour) Calendar.HOUR_OF_DAY else Calendar.HOUR)
    val minute = ringTime.get(Calendar.MINUTE)
    val second = ringTime.get(Calendar.SECOND)
    val amPmStr = if (is24Hour) "" else if (ringTime.get(Calendar.AM_PM) == Calendar.AM) " AM" else " PM"
    val timeFormatted = String.format("%02d:%02d", displayHour, minute)

    val backgroundThemeColor = softTagColorsDark.getOrElse(alarm.colorTag) { Color(0xFF131118) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        backgroundThemeColor.copy(alpha = 0.95f),
                        Color(0xFF0C0910)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {}, // Consume all clicks under the overlay
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Immersive Ringing Header
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.Alarm,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = alarm.label.ifEmpty { "Будильник" }.uppercase(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.7f),
                    letterSpacing = 3.sp,
                    textAlign = TextAlign.Center
                )
            }

            // Beautiful breathing pulsating rings around the time
            Box(
                modifier = Modifier,
                contentAlignment = Alignment.Center
            ) {
                // Pulsing wave 1
                Box(
                    modifier = Modifier
                        .scale(pulseScale1)
                        .size(180.dp)
                        .clip(CircleShape)
                        .background(softTagColorsLight.getOrElse(alarm.colorTag) { Color.LightGray }.copy(alpha = pulseAlpha1 * 0.3f))
                )
                // Pulsing wave 2
                Box(
                    modifier = Modifier
                        .scale(pulseScale2)
                        .size(180.dp)
                        .clip(CircleShape)
                        .background(softTagColorsLight.getOrElse(alarm.colorTag) { Color.LightGray }.copy(alpha = pulseAlpha2 * 0.3f))
                )

                // Elegant Central Ringing Clock face and Ringtone Badge
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .size(200.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .border(3.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = timeFormatted,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = (-1).sp
                    )
                    
                    Text(
                        text = "секунд: %02d$amPmStr".format(second),
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Interactive dismissal and snooze controls
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Ringing Sound label badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = alarm.ringtone,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))

                // Snooze and Dismiss large touch targets (aligned to Material 3 standard 48dp target)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Snooze Button
                    Button(
                        onClick = onSnooze,
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .testTag("snooze_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Icon(Icons.Filled.Snooze, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Отложить", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    // Stop / Dismiss Button
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .testTag("dismiss_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Выключить", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


// -----------------------------------------------------------------
// ADD / EDIT CUSTOM ALARM DIALOG WITH REVOLUTIONARY TIME SELECTOR
// -----------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmInputDialog(
    alarm: Alarm?,
    defaultRingtone: String,
    onDismiss: () -> Unit,
    onSave: (hour: Int, minute: Int, label: String, repeatDays: Set<Int>, ringtone: String, colorTag: Int) -> Unit
) {
    var hour by remember { mutableStateOf(alarm?.hour ?: 7) }
    var minute by remember { mutableStateOf(alarm?.minute ?: 0) }
    var label by remember { mutableStateOf(alarm?.label ?: "") }
    
    // Parse repeat days
    val initialRepeat = remember {
        alarm?.repeatDays?.split(",")?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
    }
    var repeatDays by remember { mutableStateOf(initialRepeat) }
    var ringtoneSelected by remember { mutableStateOf(alarm?.ringtone ?: defaultRingtone) }
    var colorTagSelected by remember { mutableStateOf(alarm?.colorTag ?: 0) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .shadow(16.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (alarm == null) "Создать Будильник" else "Редактировать",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Beautiful Time Wheel Incrementor Box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Hours Dial control
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = { hour = (hour + 1) % 24 }) {
                            Icon(Icons.Filled.KeyboardArrowUp, "Increase hour", tint = MaterialTheme.colorScheme.primary)
                        }
                        Text(
                            text = String.format("%02d", hour),
                            fontSize = 44.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontFamily = FontFamily.Monospace
                        )
                        IconButton(onClick = { hour = if (hour == 0) 23 else hour - 1 }) {
                            Icon(Icons.Filled.KeyboardArrowDown, "Decrease hour", tint = MaterialTheme.colorScheme.primary)
                        }
                    }

                    Text(
                        text = ":",
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 4.dp)
                    )

                    // Minutes Dial control
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = { minute = (minute + 1) % 60 }) {
                            Icon(Icons.Filled.KeyboardArrowUp, "Increase minute", tint = MaterialTheme.colorScheme.primary)
                        }
                        Text(
                            text = String.format("%02d", minute),
                            fontSize = 44.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontFamily = FontFamily.Monospace
                        )
                        IconButton(onClick = { minute = if (minute == 0) 59 else minute - 1 }) {
                            Icon(Icons.Filled.KeyboardArrowDown, "Decrease minute", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Label Text input field
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Название будильника") },
                    placeholder = { Text("например: На Работу") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Day Selection Row (Mon=1 ... Sun=7)
                Text(
                    text = "Повторять по дням",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.Start).padding(start = 4.dp, bottom = 6.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val daysShort = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
                    for (i in 1..7) {
                        val isSelected = repeatDays.contains(i)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable {
                                    repeatDays = if (isSelected) {
                                        repeatDays - i
                                    } else {
                                        repeatDays + i
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = daysShort[i - 1],
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Ringtone sound picker dropdown options
                Text(
                    text = "Звук сигнала",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.Start).padding(start = 4.dp, bottom = 6.dp)
                )
                
                val ringtones = listOf("Classic Bell", "Forest Birds", "Gentle Stream", "Ethereal Chimes")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ringtones.forEach { rt ->
                        val selected = rt == ringtoneSelected
                        ElevatedFilterChip(
                            selected = selected,
                            onClick = { ringtoneSelected = rt },
                            label = { Text(rt, fontSize = 12.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = getRingtoneIcon(rt),
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Pastel Aesthetic Color Tags Row
                Text(
                    text = "Цветовая пометка",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.Start).padding(start = 4.dp, bottom = 6.dp)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val isSystemDark = isSystemInDarkTheme()
                    for (i in 0..5) {
                        val colorVal = if (isSystemDark) softTagColorsDark[i] else softTagColorsLight[i]
                        val isSelected = colorTagSelected == i
                        val catIcon = getCategoryIcon(i)
                        
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(colorVal)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { colorTagSelected = i },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = catIcon,
                                contentDescription = null,
                                tint = if (isSelected) {
                                    if (isSystemDark) Color.White else MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                },
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Actions: Cancel and Save (aligned to standard 48dp+ target heights)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Отмена", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onSave(hour, minute, label, repeatDays, ringtoneSelected, colorTagSelected) },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("save_alarm_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Сохранить", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------
// SVG VECTOR DYNAMIC RENDERING HELPERS & ILLUSTRATIONS
// -----------------------------------------------------------------

fun getRingtoneIcon(ringtoneName: String): ImageVector {
    return when (ringtoneName) {
        "Classic Bell" -> Icons.Filled.NotificationsActive
        "Forest Birds" -> Icons.Filled.Spa
        "Gentle Stream" -> Icons.Filled.Waves
        "Ethereal Chimes" -> Icons.Filled.AutoAwesome
        else -> Icons.Filled.MusicNote
    }
}

fun getCategoryIcon(colorTag: Int): ImageVector {
    return when (colorTag) {
        0 -> Icons.Filled.Bedtime
        1 -> Icons.Filled.Work
        2 -> Icons.Filled.Favorite
        3 -> Icons.Filled.FitnessCenter
        4 -> Icons.Filled.MenuBook
        5 -> Icons.Filled.WbSunny
        else -> Icons.Filled.Alarm
    }
}

@Composable
fun EmptyStateIllustration(modifier: Modifier = Modifier) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    
    // Smooth breathing animation for elements
    val infiniteTransition = rememberInfiniteTransition(label = "empty_state_transition")
    val scaleFactor by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floating"
    )

    Box(
        modifier = modifier
            .size(160.dp)
            .scale(scaleFactor),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerX = width / 2
            val centerY = height / 2

            // Soft atmospheric glowing rings of background auras
            drawCircle(
                color = primaryColor.copy(alpha = 0.08f),
                radius = centerX * 0.9f,
                center = Offset(centerX, centerY)
            )
            drawCircle(
                color = secondaryColor.copy(alpha = 0.04f),
                radius = centerX * 0.62f,
                center = Offset(centerX, centerY)
            )
        }
        
        // Layered Vector Scene simulating sleeping clouds, stars, and moon
        Box(modifier = Modifier.fillMaxSize()) {
            // Star 1
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = tertiaryColor.copy(alpha = 0.85f),
                modifier = Modifier
                    .size(16.dp)
                    .align(Alignment.TopStart)
                    .offset(x = 35.dp, y = (22f + floatOffset).dp)
            )
            // Star 2
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = primaryColor.copy(alpha = 0.65f),
                modifier = Modifier
                    .size(12.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = (-28).dp, y = (-38f - floatOffset).dp)
            )
            // Sleeping Moon Background Vector
            Icon(
                imageVector = Icons.Filled.Bedtime,
                contentDescription = null,
                tint = tertiaryColor,
                modifier = Modifier
                    .size(68.dp)
                    .align(Alignment.Center)
                    .offset(x = (-8).dp, y = (-12).dp)
            )
            // Sleeping Cloud Foreground Vector representing beautiful SVG scene
            Icon(
                imageVector = Icons.Filled.Cloud,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                modifier = Modifier
                    .size(62.dp)
                    .align(Alignment.Center)
                    .offset(x = 12.dp, y = (16f + floatOffset).dp)
            )
        }
    }
}
