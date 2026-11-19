package com.moneymong.moneymong.domain.usecase.push

import com.moneymong.moneymong.domain.repository.push.PushRepository
import javax.inject.Inject

/**
 * 로그인 직후 호출한다. 계정마다 다른 FCM 토큰을 쓰도록 폐기 후 새로 발급해 등록하고,
 * 새 계정 기준으로 권한 상태를 한 번 보고한다.
 */
class RenewPushTokenUseCase @Inject constructor(
    private val pushRepository: PushRepository
) {
    suspend operator fun invoke() {
        pushRepository.resetReportedNotificationPermission()
        pushRepository.renewToken()?.let { pushRepository.registerToken(it) }
        pushRepository.reportNotificationPermission()
    }
}
