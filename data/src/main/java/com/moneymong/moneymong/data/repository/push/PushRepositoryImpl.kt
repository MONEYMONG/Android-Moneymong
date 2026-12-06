package com.moneymong.moneymong.data.repository.push

import com.moneymong.moneymong.data.datasource.push.FcmTokenDataSource
import com.moneymong.moneymong.data.datasource.push.NotificationPermissionDataSource
import com.moneymong.moneymong.data.datasource.push.PushLocalDataSource
import com.moneymong.moneymong.data.datasource.push.PushRemoteDataSource
import com.moneymong.moneymong.domain.repository.push.PushRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import javax.inject.Inject

class PushRepositoryImpl @Inject constructor(
    private val fcmTokenDataSource: FcmTokenDataSource,
    private val notificationPermissionDataSource: NotificationPermissionDataSource,
    private val pushRemoteDataSource: PushRemoteDataSource,
    private val pushLocalDataSource: PushLocalDataSource,
) : PushRepository {
    private val deviceRegistrationMutex = Mutex()

    // 이번 실행에서 서버 등록에 성공한 토큰. 같은 토큰을 다시 등록하지 않는다.
    // 로그아웃 후 재로그인 시 토큰 발급과 onNewToken이 같은 토큰을 연달아 등록하는 것을 막는다.
    @Volatile
    private var registeredToken: String? = null

    override suspend fun getCurrentToken(): String? = fcmTokenDataSource.getToken()

    override fun discardToken() {
        // 토큰 폐기가 실패해 같은 토큰이 남아도 다음 로그인에서 다시 등록되게 한다.
        registeredToken = null
        fcmTokenDataSource.requestDeleteToken()
    }

    override suspend fun registerToken(token: String): Result<Unit> = withDeviceId { deviceId ->
        if (token == registeredToken) return@withDeviceId Result.success(Unit)
        pushRemoteDataSource.registerDevice(deviceId, token)
            .onSuccess { registeredToken = token }
    }

    override suspend fun unregisterDevice(): Result<Unit> = withDeviceId { deviceId ->
        registeredToken = null
        pushRemoteDataSource.unregisterDevice(deviceId)
    }

    private suspend fun withDeviceId(action: suspend (String) -> Result<Unit>): Result<Unit> =
        deviceRegistrationMutex.withLock {
            val deviceId = try {
                pushLocalDataSource.getOrCreateDeviceId()
            } catch (error: IOException) {
                return@withLock Result.failure(error)
            }
            action(deviceId)
        }

    override fun requiresRuntimePermission(): Boolean =
        notificationPermissionDataSource.requiresRuntimePermission

    override fun isNotificationEnabled(): Boolean = notificationPermissionDataSource.isEnabled()

    override suspend fun isPermissionPromptShown(): Boolean =
        pushLocalDataSource.isPermissionPromptShown()

    override suspend fun markPermissionPromptShown() = pushLocalDataSource.markPermissionPromptShown()
}
