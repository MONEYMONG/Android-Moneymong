package com.moneymong.moneymong.data.datasource.push

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject

// 로그인 정보(jwt)와 분리된 저장소: 로그아웃해도 지워지지 않는 기기 기준 값
private val Context.pushDataStore by preferencesDataStore(name = "push")

class PushLocalDataSourceImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : PushLocalDataSource {
    private val permissionPromptShownKey = booleanPreferencesKey("PERMISSION_PROMPT_SHOWN")
    private val lastReportedPermissionKey = booleanPreferencesKey("LAST_REPORTED_PERMISSION")

    override suspend fun getLastReportedPermission(): Boolean? =
        context.pushDataStore.data.first()[lastReportedPermissionKey]

    override suspend fun setLastReportedPermission(enabled: Boolean?) {
        context.pushDataStore.edit { preferences ->
            if (enabled == null) preferences.remove(lastReportedPermissionKey)
            else preferences[lastReportedPermissionKey] = enabled
        }
    }

    override suspend fun isPermissionPromptShown(): Boolean =
        context.pushDataStore.data.first()[permissionPromptShownKey] ?: false

    override suspend fun markPermissionPromptShown() {
        context.pushDataStore.edit { preferences -> preferences[permissionPromptShownKey] = true }
    }
}
