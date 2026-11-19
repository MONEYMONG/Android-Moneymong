package com.moneymong.moneymong.data.datasource.push

interface PushLocalDataSource {
    suspend fun getLastReportedPermission(): Boolean?

    /** null이면 저장값을 지운다. */
    suspend fun setLastReportedPermission(enabled: Boolean?)

    suspend fun isPermissionPromptShown(): Boolean
    suspend fun markPermissionPromptShown()
}
