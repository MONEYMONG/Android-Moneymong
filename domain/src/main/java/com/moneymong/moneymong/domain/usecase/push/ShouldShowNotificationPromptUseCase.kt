package com.moneymong.moneymong.domain.usecase.push

import com.moneymong.moneymong.domain.repository.push.PushRepository
import javax.inject.Inject

/** 런타임 권한이 필요한 OS + 이 기기에서 아직 안내 안 함 + 아직 미허용일 때만 안내한다. */
class ShouldShowNotificationPromptUseCase @Inject constructor(
    private val pushRepository: PushRepository
) {
    suspend operator fun invoke(): Boolean =
        pushRepository.requiresRuntimePermission() &&
            !pushRepository.isPermissionPromptShown() &&
            !pushRepository.isNotificationEnabled()
}
