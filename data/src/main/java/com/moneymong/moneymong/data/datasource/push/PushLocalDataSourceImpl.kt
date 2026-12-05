package com.moneymong.moneymong.data.datasource.push

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

// 로그인 정보(jwt)와 분리된 저장소: 로그아웃해도 지워지지 않는 기기 기준 값
private val Context.pushDataStore by preferencesDataStore(name = "push")

@Singleton
class PushLocalDataSourceImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : PushLocalDataSource {
    private val permissionPromptShownKey = booleanPreferencesKey("PERMISSION_PROMPT_SHOWN")
    private val deviceIdKey = stringPreferencesKey("DEVICE_ID")

    // 다른 기기로 백업을 복원해도 서버에서 같은 설치로 인식되지 않게 한다.
    private val deviceDataStore by lazy {
        PreferenceDataStoreFactory.create {
            File(context.noBackupFilesDir, "push_device.preferences_pb")
        }
    }

    override suspend fun getOrCreateDeviceId(): String {
        val preferences = deviceDataStore.edit {
            if (it[deviceIdKey] == null) it[deviceIdKey] = UUID.randomUUID().toString()
        }
        return checkNotNull(preferences[deviceIdKey])
    }

    override suspend fun isPermissionPromptShown(): Boolean =
        context.pushDataStore.data.first()[permissionPromptShownKey] ?: false

    override suspend fun markPermissionPromptShown() {
        context.pushDataStore.edit { preferences -> preferences[permissionPromptShownKey] = true }
    }
}
