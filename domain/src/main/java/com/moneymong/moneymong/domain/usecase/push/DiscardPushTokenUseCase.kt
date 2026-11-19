package com.moneymong.moneymong.domain.usecase.push

import com.moneymong.moneymong.domain.repository.push.PushRepository
import javax.inject.Inject

/** 세션이 끝나면(만료 등) FCM 토큰을 폐기해 이후 알림을 받지 않게 한다. */
class DiscardPushTokenUseCase @Inject constructor(
    private val pushRepository: PushRepository
) {
    operator fun invoke() = pushRepository.discardToken()
}
