package com.moneymong.moneymong.data.datasource.push

import com.moneymong.moneymong.model.push.FcmTokenRequest
import com.moneymong.moneymong.model.push.NotificationPermissionRequest
import com.moneymong.moneymong.network.api.PushApi
import javax.inject.Inject

class PushRemoteDataSourceImpl @Inject constructor(
    private val pushApi: PushApi
) : PushRemoteDataSource {

    override suspend fun registerToken(token: String): Result<Unit> =
        pushApi.registerToken(FcmTokenRequest(fcmToken = token))

    override suspend fun reportNotificationPermission(enabled: Boolean): Result<Unit> =
        pushApi.reportNotificationPermission(NotificationPermissionRequest(notificationEnabled = enabled))
}
