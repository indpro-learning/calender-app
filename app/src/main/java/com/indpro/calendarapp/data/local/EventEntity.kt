package com.indpro.calendarapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "calendar_events")
data class EventEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String?,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime,
    val location: String?,
    val isAllDay: Boolean,
    val source: String,
    val remoteId: String?,
    val lastModified: LocalDateTime,
    
    // Advanced Options
    val remindersJson: String = "[]",
    val alarmsJson: String = "[]",
    val color: String = "NONE",
    val category: String = "NONE",
    val customCategory: String? = null
)
