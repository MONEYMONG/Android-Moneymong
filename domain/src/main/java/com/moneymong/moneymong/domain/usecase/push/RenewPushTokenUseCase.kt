package com.moneymong.moneymong.domain.usecase.push

import com.moneymong.moneymong.domain.repository.push.PushRepository
import javax.inject.Inject

/** 로그인 직후 이전 계정의 FCM 토큰을 폐기하고 새로 발급해 등록한다. */
class RenewPushTokenUseCase @Inject constructor(
    private val pushRepository: PushRepository
) {
    suspend operator fun invoke() {
        pushRepository.renewToken()?.let { pushRepository.registerToken(it) }
    }
}
