package com.moneymong.moneymong.domain.usecase.push

import com.moneymong.moneymong.domain.repository.push.PushRepository
import com.moneymong.moneymong.domain.repository.token.TokenRepository
import com.moneymong.moneymong.domain.repository.user.UserRepository
import com.moneymong.moneymong.model.sign.LoginType
import com.moneymong.moneymong.model.sign.RefreshTokenRequest
import com.moneymong.moneymong.model.sign.RefreshTokenResponse
import com.moneymong.moneymong.model.sign.TokenResponse
import com.moneymong.moneymong.model.sign.UserDataStoreInfoResponse
import com.moneymong.moneymong.model.user.UserResponse
import kotlinx.coroutines.flow.SharedFlow

class FakePushRepository(
    private val current: String? = "t1",
    private val renewed: String? = "t2",
    private val requiresRuntime: Boolean = true,
    private val enabled: Boolean = false,
    private val promptShown: Boolean = false,
    var registerResult: Result<Unit> = Result.success(Unit),
    var reportResult: Result<Unit> = Result.success(Unit),
) : PushRepository {
    val calls = mutableListOf<String>()

    override suspend fun getCurrentToken(): String? = current
    override suspend fun renewToken(): String? = renewed
    override fun discardToken() {
        calls += "discard"
    }

    override suspend fun registerToken(token: String): Result<Unit> {
        calls += "register:$token"
        return registerResult
    }

    override suspend fun reportNotificationPermission(): Result<Unit> {
        calls += "report"
        return reportResult
    }

    override suspend fun resetReportedNotificationPermission() {
        calls += "reset"
    }

    override fun requiresRuntimePermission(): Boolean = requiresRuntime
    override fun isNotificationEnabled(): Boolean = enabled
    override suspend fun isPermissionPromptShown(): Boolean = promptShown
    override suspend fun markPermissionPromptShown() {
        calls += "markShown"
    }
}

class FakeTokenRepository(private val accessToken: String?) : TokenRepository {
    override suspend fun getAccessToken(): Result<String> =
        accessToken?.let { Result.success(it) } ?: Result.failure(Exception("accessToken is null"))

    override val tokenUpdateFailed: SharedFlow<Boolean> get() = error("unused")
    override suspend fun notifyTokenUpdateFailed(failed: Boolean) = error("unused")
    override suspend fun getRefreshToken(): Result<String> = error("unused")
    override suspend fun postAccessToken(type: LoginType, accessToken: String): Result<TokenResponse> = error("unused")
    override suspend fun getDataStoreInfo(): Result<UserDataStoreInfoResponse> = error("unused")
    override suspend fun getUpdateToken(refreshToken: String): Result<RefreshTokenResponse> = error("unused")
    override suspend fun deleteToken() = error("unused")
    override suspend fun updateTokens(accessToken: String, refreshToken: String) = error("unused")
    override suspend fun updateAccessToken(accessToken: String) = error("unused")
    override suspend fun deleteRefreshToken(body: RefreshTokenRequest) = error("unused")
    override suspend fun getSchoolInfo(): Result<Boolean> = error("unused")
    override suspend fun setSchoolInfoProvided(infoExist: Boolean) = error("unused")
}

class FakeUserRepository(
    private val logoutResult: Result<Unit> = Result.success(Unit),
    private val withdrawalResult: Result<Unit> = Result.success(Unit),
) : UserRepository {
    override suspend fun logout(): Result<Unit> = logoutResult
    override suspend fun withdrawal(): Result<Unit> = withdrawalResult

    override suspend fun getMyInfo(): Result<UserResponse> = error("unused")
    override suspend fun saveUserId(userId: Int) = error("unused")
    override suspend fun fetchUserId(): Int = error("unused")
    override suspend fun saveUserInfo() = error("unused")
    override suspend fun saveUserNickName(nickname: String) = error("unused")
    override suspend fun fetchUserNickName(): String = error("unused")
    override suspend fun saveDeniedCameraPermission(isDenied: Boolean) = error("unused")
    override suspend fun fetchDeniedCameraPermission(): Boolean = error("unused")
}

fun loggedIn(token: String? = "a") = IsLoggedInUseCase(FakeTokenRepository(token))
