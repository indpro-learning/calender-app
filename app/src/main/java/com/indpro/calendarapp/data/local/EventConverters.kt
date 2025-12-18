package com.indpro.calendarapp.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.indpro.calendarapp.domain.model.EventAlarm
import com.indpro.calendarapp.domain.model.EventCategory
import com.indpro.calendarapp.domain.model.EventColor
import com.indpro.calendarapp.domain.model.EventReminder

class EventConverters {
    
    private val gson = Gson()
    
    @TypeConverter
    fun remindersToJson(value: List<EventReminder>): String =
        gson.toJson(value)
    
    @TypeConverter
    fun jsonToReminders(value: String): List<EventReminder> =
        gson.fromJson(value, object : TypeToken<List<EventReminder>>() {}.type)
    
    @TypeConverter
    fun alarmsToJson(value: List<EventAlarm>): String =
        gson.toJson(value)
    
    @TypeConverter
    fun jsonToAlarms(value: String): List<EventAlarm> =
        gson.fromJson(value, object : TypeToken<List<EventAlarm>>() {}.type)
    
    @TypeConverter
    fun eventColorToString(value: EventColor): String = value.name
    
    @TypeConverter
    fun stringToEventColor(value: String): EventColor =
        EventColor.valueOf(value)
    
    @TypeConverter
    fun eventCategoryToString(value: EventCategory): String = value.name
    
    @TypeConverter
    fun stringToEventCategory(value: String): EventCategory =
        EventCategory.valueOf(value)
}
