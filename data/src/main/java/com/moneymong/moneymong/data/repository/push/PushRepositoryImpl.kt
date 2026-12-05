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

    override suspend fun getCurrentToken(): String? = fcmTokenDataSource.getToken()

    override suspend fun renewToken(): String? {
        fcmTokenDataSource.deleteToken()
        return fcmTokenDataSource.getToken()
    }

    override fun discardToken() = fcmTokenDataSource.requestDeleteToken()

    override suspend fun registerToken(token: String): Result<Unit> = withDeviceId { deviceId ->
        pushRemoteDataSource.registerDevice(deviceId, token)
    }

    override suspend fun unregisterDevice(): Result<Unit> =
        withDeviceId(pushRemoteDataSource::unregisterDevice)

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
