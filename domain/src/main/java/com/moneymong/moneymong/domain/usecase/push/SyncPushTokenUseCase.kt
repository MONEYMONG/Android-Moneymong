package com.moneymong.moneymong.domain.usecase.push

import com.moneymong.moneymong.domain.repository.push.PushRepository
import javax.inject.Inject

/** 로그인 상태면 현재 FCM 토큰을 서버에 등록한다. 앱 실행마다 호출한다. */
class SyncPushTokenUseCase @Inject constructor(
    private val isLoggedIn: IsLoggedInUseCase,
    private val pushRepository: PushRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        if (!isLoggedIn()) return Result.success(Unit)
        val token = pushRepository.getCurrentToken()
            ?: return Result.failure(IllegalStateException("FCM token unavailable"))
        return pushRepository.registerToken(token)
    }
}
