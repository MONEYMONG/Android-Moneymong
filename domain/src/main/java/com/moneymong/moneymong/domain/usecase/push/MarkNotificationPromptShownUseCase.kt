package com.moneymong.moneymong.domain.usecase.push

import com.moneymong.moneymong.domain.repository.push.PushRepository
import javax.inject.Inject

class MarkNotificationPromptShownUseCase @Inject constructor(
    private val pushRepository: PushRepository
) {
    suspend operator fun invoke() = pushRepository.markPermissionPromptShown()
}
