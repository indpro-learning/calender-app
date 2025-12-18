package com.indpro.calendarapp.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Color
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.indpro.calendarapp.R

object NotificationHelper {

    const val REMINDER_CHANNEL_ID = "event_reminders"
    const val ALARM_CHANNEL_ID = "event_alarms"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val reminderChannel = NotificationChannel(
            REMINDER_CHANNEL_ID,
            "Event Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notifications for event reminders"
            enableVibration(true)
            enableLights(true)
            lightColor = Color.CYAN
        }

        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        val alarmAudioAttrs = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setUsage(AudioAttributes.USAGE_ALARM)
            .build()

        val alarmChannel = NotificationChannel(
            ALARM_CHANNEL_ID,
            "Event Alarms",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alarms for upcoming events"
            enableVibration(true)
            enableLights(true)
            lightColor = Color.RED
            setSound(alarmSound, alarmAudioAttrs)
        }

        manager.createNotificationChannel(reminderChannel)
        manager.createNotificationChannel(alarmChannel)
    }

    fun showNotification(
        context: Context,
        channelId: String,
        title: String,
        message: String,
        notificationId: Int,
        withVibration: Boolean = true,
        withSound: Boolean = false
    ) {
        val soundUri = if (withSound) RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) else null
        val vibrationPattern = if (withVibration) longArrayOf(0, 200, 150, 200) else longArrayOf(0)

        val builder = NotificationCompat.Builder(context, channelId)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setVibrate(vibrationPattern)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))

        if (soundUri != null) {
            builder.setSound(soundUri)
        }

        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    }
}
