package com.indpro.calendarapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.indpro.calendarapp.domain.model.AlarmType
import com.indpro.calendarapp.util.NotificationHelper
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class EventAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val eventId = intent.getStringExtra(EXTRA_EVENT_ID) ?: return
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Event Reminder"
        val startIso = intent.getStringExtra(EXTRA_START_TIME)
        val minutesBefore = intent.getIntExtra(EXTRA_MINUTES_BEFORE, 0)
        val alarmType = intent.getStringExtra(EXTRA_ALARM_TYPE) ?: AlarmType.NOTIFICATION.name
        val isReminder = intent.getBooleanExtra(EXTRA_IS_REMINDER, true)

        NotificationHelper.ensureChannels(context)

        val channelId = if (isReminder) NotificationHelper.REMINDER_CHANNEL_ID else NotificationHelper.ALARM_CHANNEL_ID
        val startTimeText = startIso?.let {
            try {
                val dt = LocalDateTime.parse(it)
                dt.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
            } catch (_: Exception) {
                null
            }
        }
        val message = buildString {
            append("Starts in $minutesBefore minute")
            if (minutesBefore != 1) append("s")
            if (startTimeText != null) append(" · $startTimeText")
        }

        val withSound = alarmType == AlarmType.SOUND.name
        val withVibration = alarmType == AlarmType.VIBRATION.name || withSound
        val notificationId = (eventId + alarmType + minutesBefore.toString()).hashCode()

        NotificationHelper.showNotification(
            context = context,
            channelId = channelId,
            title = title,
            message = message,
            notificationId = notificationId,
            withVibration = withVibration,
            withSound = withSound
        )
    }

    companion object {
        const val EXTRA_EVENT_ID = "extra_event_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_START_TIME = "extra_start_time"
        const val EXTRA_MINUTES_BEFORE = "extra_minutes_before"
        const val EXTRA_ALARM_TYPE = "extra_alarm_type"
        const val EXTRA_IS_REMINDER = "extra_is_reminder"
    }
}
