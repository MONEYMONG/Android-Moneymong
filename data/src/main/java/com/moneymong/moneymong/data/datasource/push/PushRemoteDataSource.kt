package com.moneymong.moneymong.data.datasource.push

interface PushRemoteDataSource {
    suspend fun registerToken(token: String): Result<Unit>
    suspend fun reportNotificationPermission(enabled: Boolean): Result<Unit>
}
