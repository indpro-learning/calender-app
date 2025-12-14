package com.indpro.calendarapp.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.indpro.calendarapp.domain.usecase.SyncPhoneCalendarUseCase
import com.indpro.calendarapp.domain.usecase.SyncOutlookCalendarUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class CalendarSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val syncPhoneCalendarUseCase: SyncPhoneCalendarUseCase,
    private val syncOutlookCalendarUseCase: SyncOutlookCalendarUseCase
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            var phoneSuccess = false
            var outlookSuccess = true // Default true since not implemented yet

            val phoneResult = syncPhoneCalendarUseCase()
            phoneResult.fold(
                onSuccess = { phoneSuccess = true },
                onFailure = { e ->
                    if (e is SecurityException) {
                        return Result.failure()
                    }
                }
            )

            val outlookResult = syncOutlookCalendarUseCase()
            outlookResult.fold(
                onSuccess = { outlookSuccess = true },
                onFailure = { }
            )

            if (phoneSuccess) {
                Result.success()
            } else if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        } catch (e: Exception) {
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}
