package com.moneymong.moneymong.data.datasource.push

interface PushLocalDataSource {
    suspend fun getOrCreateDeviceId(): String

    suspend fun isPermissionPromptShown(): Boolean
    suspend fun markPermissionPromptShown()
}
