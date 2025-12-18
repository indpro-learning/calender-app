package com.indpro.calendarapp.domain.model

enum class EventCategory(val displayName: String) {
    WORK("Work"),
    PERSONAL("Personal"),
    HEALTH("Health"),
    STUDY("Study"),
    TRAVEL("Travel"),
    FINANCE("Finance"),
    SOCIAL("Social"),
    CUSTOM("Custom"),
    NONE("None")
}
