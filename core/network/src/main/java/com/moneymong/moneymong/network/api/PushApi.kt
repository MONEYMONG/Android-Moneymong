package com.moneymong.moneymong.network.api

import com.moneymong.moneymong.model.push.FcmTokenRequest
import com.moneymong.moneymong.model.push.NotificationPermissionRequest
import retrofit2.http.Body
import retrofit2.http.PATCH
import retrofit2.http.POST

// TODO(서버 협의): 엔드포인트·필드명은 임시값. 확정되면 이 파일만 수정한다.
interface PushApi {

    @POST("api/v1/users/me/fcm-token")
    suspend fun registerToken(
        @Body body: FcmTokenRequest
    ): Result<Unit>

    @PATCH("api/v1/users/me/notification-permission")
    suspend fun reportNotificationPermission(
        @Body body: NotificationPermissionRequest
    ): Result<Unit>
}
