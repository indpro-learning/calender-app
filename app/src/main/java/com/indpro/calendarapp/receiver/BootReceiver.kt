package com.indpro.calendarapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.WorkManager
import com.indpro.calendarapp.util.NotificationHelper
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.indpro.calendarapp.domain.repository.EventRepository
import com.indpro.calendarapp.util.ReminderAlarmScheduler
import kotlinx.coroutines.flow.first

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var eventRepository: EventRepository

    @Inject
    lateinit var reminderAlarmScheduler: ReminderAlarmScheduler

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            NotificationHelper.ensureChannels(context)

            // Reschedule all future events
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    // Get all events from today onwards and reschedule
                    val startDate = java.time.LocalDate.now()
                    val endDate = startDate.plusMonths(3) // Next 3 months

                    var currentDate = startDate
                    while (!currentDate.isAfter(endDate)) {
                        val events = eventRepository.getAllEventsForDate(currentDate).first()
                        events.forEach { event ->
                            if (event.startTime.isAfter(java.time.LocalDateTime.now())) {
                                reminderAlarmScheduler.scheduleEvent(event)
                            }
                        }
                        currentDate = currentDate.plusDays(1)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
