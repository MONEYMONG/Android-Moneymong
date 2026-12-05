package com.moneymong.moneymong.data.datasource.push

import com.moneymong.moneymong.model.push.RegisterDeviceTokenRequest
import com.moneymong.moneymong.network.api.PushApi
import javax.inject.Inject

class PushRemoteDataSourceImpl @Inject constructor(
    private val pushApi: PushApi
) : PushRemoteDataSource {

    override suspend fun registerDevice(deviceId: String, token: String): Result<Unit> =
        pushApi.registerDevice(RegisterDeviceTokenRequest(deviceId, token, platform = "ANDROID"))

    override suspend fun unregisterDevice(deviceId: String): Result<Unit> =
        pushApi.unregisterDevice(deviceId)
}
