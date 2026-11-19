package com.moneymong.moneymong.domain.usecase.user

import com.moneymong.moneymong.domain.repository.push.PushRepository
import com.moneymong.moneymong.domain.repository.user.UserRepository
import javax.inject.Inject

class WithdrawalUseCase @Inject constructor(
    private val userRepository: UserRepository,
    private val pushRepository: PushRepository
) {

    suspend operator fun invoke(): Result<Unit> {
        return userRepository.withdrawal()
            .onSuccess { pushRepository.discardToken() }
    }
}
