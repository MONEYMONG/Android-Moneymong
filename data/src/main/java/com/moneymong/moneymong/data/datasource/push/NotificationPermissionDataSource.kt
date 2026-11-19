package com.moneymong.moneymong.data.datasource.push

interface NotificationPermissionDataSource {
    /** Android 13(API 33) 이상이면 true */
    val requiresRuntimePermission: Boolean

    fun isEnabled(): Boolean
}
