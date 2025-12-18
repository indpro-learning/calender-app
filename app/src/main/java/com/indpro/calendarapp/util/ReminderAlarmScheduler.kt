package com.indpro.calendarapp.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import com.indpro.calendarapp.domain.model.CalendarEvent
import com.indpro.calendarapp.domain.model.EventAlarm
import com.indpro.calendarapp.domain.model.EventReminder
import com.indpro.calendarapp.domain.model.AlarmType
import com.indpro.calendarapp.receiver.EventAlarmReceiver
import java.time.ZoneId

@Singleton
class ReminderAlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleEvent(event: CalendarEvent) {
        cancelEvent(event.id, event.reminders, event.alarms)

        val zoneId = ZoneId.systemDefault()
        val eventStartMillis = event.startTime.atZone(zoneId).toInstant().toEpochMilli()
        val now = System.currentTimeMillis()

        event.reminders.forEach { reminder ->
            schedule(triggerAt = eventStartMillis - reminder.minutesBefore * 60_000L, now, event, reminder.minutesBefore, true, AlarmType.NOTIFICATION)
        }
        event.alarms.forEach { alarm ->
            schedule(triggerAt = eventStartMillis - alarm.minutesBefore * 60_000L, now, event, alarm.minutesBefore, false, alarm.type)
        }
    }

    fun cancelEvent(eventId: String, reminders: List<EventReminder>, alarms: List<EventAlarm>) {
        reminders.forEach { reminder ->
            cancelPendingIntent(eventId, true, AlarmType.NOTIFICATION, reminder.minutesBefore)
        }
        alarms.forEach { alarm ->
            cancelPendingIntent(eventId, false, alarm.type, alarm.minutesBefore)
        }
    }

    private fun schedule(
        triggerAt: Long,
        now: Long,
        event: CalendarEvent,
        minutesBefore: Int,
        isReminder: Boolean,
        alarmType: AlarmType
    ) {
        if (triggerAt <= now) return

        val intent = Intent(context, EventAlarmReceiver::class.java).apply {
            putExtra(EventAlarmReceiver.EXTRA_EVENT_ID, event.id)
            putExtra(EventAlarmReceiver.EXTRA_TITLE, event.title)
            putExtra(EventAlarmReceiver.EXTRA_START_TIME, event.startTime.toString())
            putExtra(EventAlarmReceiver.EXTRA_MINUTES_BEFORE, minutesBefore)
            putExtra(EventAlarmReceiver.EXTRA_ALARM_TYPE, alarmType.name)
            putExtra(EventAlarmReceiver.EXTRA_IS_REMINDER, isReminder)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode(event.id, isReminder, alarmType, minutesBefore),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    }

    private fun cancelPendingIntent(eventId: String, isReminder: Boolean, alarmType: AlarmType, minutesBefore: Int) {
        val intent = Intent(context, EventAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode(eventId, isReminder, alarmType, minutesBefore),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun requestCode(eventId: String, isReminder: Boolean, alarmType: AlarmType, minutesBefore: Int): Int {
        val tag = if (isReminder) "reminder" else "alarm"
        return (eventId + tag + alarmType.name + minutesBefore).hashCode()
    }
}
