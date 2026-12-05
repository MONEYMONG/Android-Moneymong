package com.moneymong.moneymong.domain.usecase.user

import com.moneymong.moneymong.domain.repository.push.PushRepository
import com.moneymong.moneymong.domain.repository.user.UserRepository
import com.moneymong.moneymong.domain.usecase.push.SyncPushTokenUseCase
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val userRepository: UserRepository,
    private val pushRepository: PushRepository,
    private val syncPushTokenUseCase: SyncPushTokenUseCase,
) {

    suspend operator fun invoke(): Result<Unit> {
        // 기기 삭제는 아직 로그인되어 있을 때 호출한다. 실패하면 Firebase 토큰 폐기로 알림을 차단한다.
        pushRepository.unregisterDevice()
        return userRepository.logout()
            .onSuccess { pushRepository.discardToken() }
            .onFailure { syncPushTokenUseCase() }
    }
}
