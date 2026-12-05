package com.moneymong.moneymong.data.datasource.push

interface PushRemoteDataSource {
    suspend fun registerDevice(deviceId: String, token: String): Result<Unit>
    suspend fun unregisterDevice(deviceId: String): Result<Unit>
}
