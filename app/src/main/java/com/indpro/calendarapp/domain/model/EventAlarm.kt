package com.indpro.calendarapp.domain.model

data class EventAlarm(
    val type: AlarmType,
    val minutesBefore: Int
)

enum class AlarmType {
    NOTIFICATION,
    SOUND,
    VIBRATION
}
