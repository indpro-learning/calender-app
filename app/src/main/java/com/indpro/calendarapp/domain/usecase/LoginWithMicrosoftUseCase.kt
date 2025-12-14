package com.indpro.calendarapp.domain.usecase

import com.indpro.calendarapp.domain.repository.AuthRepository
import javax.inject.Inject

class LoginWithMicrosoftUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(authCode: String) =
        authRepository.loginWithMicrosoft(authCode)
}
