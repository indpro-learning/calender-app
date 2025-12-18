package com.indpro.calendarapp.ui.screen.advancedoptions

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.indpro.calendarapp.domain.model.*
import com.indpro.calendarapp.ui.theme.glassCard
import com.indpro.calendarapp.ui.theme.glassTopBar
import com.indpro.calendarapp.ui.viewmodel.CreateEditEventViewModel
import androidx.compose.runtime.LaunchedEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedOptionsScreen(
    navController: NavController,
    viewModel: CreateEditEventViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Initialize state from uiState only once
    var reminders by remember { mutableStateOf(uiState.reminders) }
    var alarms by remember { mutableStateOf(uiState.alarms) }
    var selectedColor by remember { mutableStateOf(uiState.color) }
    var selectedCategory by remember { mutableStateOf(uiState.category) }
    var customCategory by remember { mutableStateOf(uiState.customCategory) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var showAlarmDialog by remember { mutableStateOf(false) }
    
    // Update local state when uiState changes (e.g., when editing existing event)
    LaunchedEffect(uiState.eventId) {
        reminders = uiState.reminders
        alarms = uiState.alarms
        selectedColor = uiState.color
        selectedCategory = uiState.category
        customCategory = uiState.customCategory
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Advanced Options",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    ) 
                },
                navigationIcon = {
                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(40.dp)
                            .glassCard()
                            .clickable { navController.navigateUp() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Close,
                            "Close",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .glassCard()
                            .clickable {
                                viewModel.updateAdvancedOptions(
                                    reminders = reminders,
                                    alarms = alarms,
                                    color = selectedColor,
                                    category = selectedCategory,
                                    customCategory = customCategory
                                )
                                navController.navigateUp()
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            "Apply",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),
                modifier = Modifier.glassTopBar()
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Reminders Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().glassCard()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "🔔 Reminders",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { showReminderDialog = true }) {
                                Icon(Icons.Default.Add, "Add Reminder")
                            }
                        }
                        
                        if (reminders.isEmpty()) {
                            Text(
                                "No reminders set",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        } else {
                            reminders.forEach { reminder ->
                                ReminderChip(
                                    reminder = reminder,
                                    onRemove = { reminders = reminders - reminder }
                                )
                            }
                        }
                    }
                }
            }

            // Alarms Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().glassCard()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "⏰ Alarms",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { showAlarmDialog = true }) {
                                Icon(Icons.Default.Add, "Add Alarm")
                            }
                        }
                        
                        if (alarms.isEmpty()) {
                            Text(
                                "No alarms set",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        } else {
                            alarms.forEach { alarm ->
                                AlarmChip(
                                    alarm = alarm,
                                    onRemove = { alarms = alarms - alarm }
                                )
                            }
                        }
                    }
                }
            }

            // Color Picker Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().glassCard()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "🎨 Event Color",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.heightIn(max = 200.dp)
                        ) {
                            items(EventColor.values().toList()) { color ->
                                ColorSwatch(
                                    color = color,
                                    isSelected = selectedColor == color,
                                    onClick = { selectedColor = color }
                                )
                            }
                        }
                    }
                }
            }

            // Category Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().glassCard()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "🏷 Category",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            EventCategory.values().forEach { category ->
                                CategoryChip(
                                    category = category,
                                    isSelected = selectedCategory == category,
                                    onClick = { selectedCategory = category }
                                )
                            }
                        }
                        
                        // Custom Category Input
                        if (selectedCategory == EventCategory.CUSTOM) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = customCategory,
                                onValueChange = { customCategory = it },
                                label = { Text("Custom Category Name") },
                                placeholder = { Text("Enter category name") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    cursorColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    if (showReminderDialog) {
        ReminderPickerDialog(
            onDismiss = { showReminderDialog = false },
            onConfirm = { minutes ->
                reminders = reminders + EventReminder(minutes)
                showReminderDialog = false
            }
        )
    }

    if (showAlarmDialog) {
        AlarmPickerDialog(
            onDismiss = { showAlarmDialog = false },
            onConfirm = { type, minutes ->
                alarms = alarms + EventAlarm(type, minutes)
                showAlarmDialog = false
            }
        )
    }
}

@Composable
fun ReminderChip(
    reminder: EventReminder,
    onRemove: () -> Unit
) {
    AssistChip(
        onClick = onRemove,
        label = {
            Text(formatMinutes(reminder.minutesBefore))
        },
        trailingIcon = {
            Icon(Icons.Default.Close, "Remove", modifier = Modifier.size(16.dp))
        }
    )
}

@Composable
fun AlarmChip(
    alarm: EventAlarm,
    onRemove: () -> Unit
) {
    AssistChip(
        onClick = onRemove,
        label = {
            Text("${alarm.type.name} - ${formatMinutes(alarm.minutesBefore)}")
        },
        trailingIcon = {
            Icon(Icons.Default.Close, "Remove", modifier = Modifier.size(16.dp))
        }
    )
}

@Composable
fun ColorSwatch(
    color: EventColor,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(color.color)
            .border(
                width = if (isSelected) 3.dp else 0.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Icon(
                Icons.Default.Check,
                contentDescription = "Selected",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun CategoryChip(
    category: EventCategory,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = {
            Text(category.displayName)
        }
    )
}

@Composable
fun ReminderPickerDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var customMinutes by remember { mutableStateOf("") }
    var showCustom by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Reminder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EventReminder.PRESETS.forEach { preset ->
                    TextButton(
                        onClick = { onConfirm(preset.minutesBefore) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(formatMinutes(preset.minutesBefore))
                    }
                }
                
                if (showCustom) {
                    OutlinedTextField(
                        value = customMinutes,
                        onValueChange = { customMinutes = it },
                        label = { Text("Minutes before") },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    TextButton(
                        onClick = { showCustom = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Custom...")
                    }
                }
            }
        },
        confirmButton = {
            if (showCustom) {
                TextButton(
                    onClick = {
                        customMinutes.toIntOrNull()?.let { onConfirm(it) }
                    }
                ) {
                    Text("Add")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AlarmPickerDialog(
    onDismiss: () -> Unit,
    onConfirm: (AlarmType, Int) -> Unit
) {
    var selectedType by remember { mutableStateOf(AlarmType.NOTIFICATION) }
    var minutes by remember { mutableStateOf("15") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Alarm") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Alarm Type", style = MaterialTheme.typography.labelMedium)
                Column {
                    AlarmType.values().forEach { type ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedType = type }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedType == type,
                                onClick = { selectedType = type }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(type.name)
                        }
                    }
                }
                
                OutlinedTextField(
                    value = minutes,
                    onValueChange = { minutes = it },
                    label = { Text("Minutes before") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    minutes.toIntOrNull()?.let { onConfirm(selectedType, it) }
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

fun formatMinutes(minutes: Int): String = when {
    minutes < 60 -> "$minutes minutes before"
    minutes < 1440 -> "${minutes / 60} hour${if (minutes / 60 > 1) "s" else ""} before"
    else -> "${minutes / 1440} day${if (minutes / 1440 > 1) "s" else ""} before"
}
