package com.moneymong.moneymong.domain.usecase.push

import com.moneymong.moneymong.domain.repository.push.PushRepository
import javax.inject.Inject

/** 갱신된 FCM 토큰을 로그인 상태일 때만 서버에 등록한다. */
class RegisterPushTokenUseCase @Inject constructor(
    private val isLoggedIn: IsLoggedInUseCase,
    private val pushRepository: PushRepository
) {
    suspend operator fun invoke(token: String): Result<Unit> {
        if (!isLoggedIn()) return Result.success(Unit)
        return pushRepository.registerToken(token)
    }
}
