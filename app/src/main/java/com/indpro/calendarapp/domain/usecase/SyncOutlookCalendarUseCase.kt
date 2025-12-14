package com.indpro.calendarapp.domain.usecase

import com.indpro.calendarapp.domain.repository.SyncRepository
import javax.inject.Inject

class SyncOutlookCalendarUseCase @Inject constructor(
    private val syncRepository: SyncRepository
) {
    suspend operator fun invoke() = syncRepository.syncOutlookCalendar()
}
