package com.moneymong.moneymong.domain.usecase.push

import com.moneymong.moneymong.domain.repository.token.TokenRepository
import javax.inject.Inject

class IsLoggedInUseCase @Inject constructor(
    private val tokenRepository: TokenRepository
) {
    suspend operator fun invoke(): Boolean =
        tokenRepository.getAccessToken().getOrNull().isNullOrEmpty().not()
}
