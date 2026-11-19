package com.moneymong.moneymong.data.repository.push

import com.moneymong.moneymong.data.datasource.push.FcmTokenDataSource
import com.moneymong.moneymong.data.datasource.push.NotificationPermissionDataSource
import com.moneymong.moneymong.data.datasource.push.PushLocalDataSource
import com.moneymong.moneymong.data.datasource.push.PushRemoteDataSource
import com.moneymong.moneymong.domain.repository.push.PushRepository
import javax.inject.Inject

class PushRepositoryImpl @Inject constructor(
    private val fcmTokenDataSource: FcmTokenDataSource,
    private val notificationPermissionDataSource: NotificationPermissionDataSource,
    private val pushRemoteDataSource: PushRemoteDataSource,
    private val pushLocalDataSource: PushLocalDataSource,
) : PushRepository {

    override suspend fun getCurrentToken(): String? = fcmTokenDataSource.getToken()

    override suspend fun renewToken(): String? {
        fcmTokenDataSource.deleteToken()
        return fcmTokenDataSource.getToken()
    }

    override fun discardToken() = fcmTokenDataSource.requestDeleteToken()

    override suspend fun registerToken(token: String): Result<Unit> =
        pushRemoteDataSource.registerToken(token)

    override suspend fun reportNotificationPermission(): Result<Unit> {
        val enabled = notificationPermissionDataSource.isEnabled()
        // 같은 값을 반복해서 보내지 않는다
        if (pushLocalDataSource.getLastReportedPermission() == enabled) return Result.success(Unit)
        return pushRemoteDataSource.reportNotificationPermission(enabled)
            .onSuccess { pushLocalDataSource.setLastReportedPermission(enabled) }
    }

    override suspend fun resetReportedNotificationPermission() =
        pushLocalDataSource.setLastReportedPermission(null)

    override fun requiresRuntimePermission(): Boolean =
        notificationPermissionDataSource.requiresRuntimePermission

    override fun isNotificationEnabled(): Boolean = notificationPermissionDataSource.isEnabled()

    override suspend fun isPermissionPromptShown(): Boolean =
        pushLocalDataSource.isPermissionPromptShown()

    override suspend fun markPermissionPromptShown() = pushLocalDataSource.markPermissionPromptShown()
}
