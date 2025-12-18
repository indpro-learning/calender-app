package com.indpro.calendarapp.ui.screen.create

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.indpro.calendarapp.domain.model.*
import com.indpro.calendarapp.ui.theme.glassCard

@Composable
fun ReminderPickerDialog(
    onDismiss: () -> Unit,
    onConfirm: (EventReminder) -> Unit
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
                        onClick = { onConfirm(preset) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(formatMinutes(preset.minutesBefore))
                    }
                }
                TextButton(
                    onClick = { showCustom = !showCustom },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Custom...")
                }
                if (showCustom) {
                    OutlinedTextField(
                        value = customMinutes,
                        onValueChange = { customMinutes = it },
                        label = { Text("Minutes before") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            if (showCustom) {
                TextButton(
                    onClick = {
                        customMinutes.toIntOrNull()?.let { onConfirm(EventReminder(it)) }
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
    onConfirm: (EventAlarm) -> Unit
) {
    var selectedType by remember { mutableStateOf(AlarmType.NOTIFICATION) }
    var customMinutes by remember { mutableStateOf("15") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Alarm") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Alarm Type:", fontWeight = FontWeight.Bold)
                AlarmType.values().forEach { type ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(
                            selected = selectedType == type,
                            onClick = { selectedType = type }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(type.name)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = customMinutes,
                    onValueChange = { customMinutes = it },
                    label = { Text("Minutes before") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    customMinutes.toIntOrNull()?.let { 
                        onConfirm(EventAlarm(selectedType, it)) 
                    }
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

fun formatMinutes(minutes: Int): String {
    return when {
        minutes < 60 -> "$minutes minutes before"
        minutes < 1440 -> "${minutes / 60} hours before"
        else -> "${minutes / 1440} days before"
    }
}
