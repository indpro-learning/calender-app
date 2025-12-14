package com.indpro.calendarapp.domain.usecase

import com.indpro.calendarapp.domain.repository.SyncRepository
import javax.inject.Inject

class SyncPhoneCalendarUseCase @Inject constructor(
    private val syncRepository: SyncRepository
) {
    suspend operator fun invoke() = syncRepository.syncPhoneCalendar()
}
