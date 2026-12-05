package com.moneymong.moneymong.network.api

import com.moneymong.moneymong.model.push.RegisterDeviceTokenRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.PUT
import retrofit2.http.Path

interface PushApi {

    @PUT("api/v1/notifications/devices")
    suspend fun registerDevice(
        @Body body: RegisterDeviceTokenRequest,
    ): Result<Unit>

    @DELETE("api/v1/notifications/devices/{deviceId}")
    suspend fun unregisterDevice(
        @Path("deviceId") deviceId: String,
    ): Result<Unit>
}
