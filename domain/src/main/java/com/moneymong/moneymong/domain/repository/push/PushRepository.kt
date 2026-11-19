package com.moneymong.moneymong.domain.repository.push

interface PushRepository {
    /** 현재 FCM 토큰. 실패 시 null */
    suspend fun getCurrentToken(): String?

    /** FCM 토큰을 폐기하고 새로 발급한다. 실패 시 null */
    suspend fun renewToken(): String?

    /** FCM 토큰 폐기를 요청만 한다 (대기·실패 처리 없음) */
    fun discardToken()

    suspend fun registerToken(token: String): Result<Unit>

    /** 현재 OS 알림 허용 여부를 마지막 보고값과 비교해 다를 때만 서버에 보고한다 */
    suspend fun reportNotificationPermission(): Result<Unit>

    /** 마지막 보고값을 초기화해 다음 보고가 반드시 전송되게 한다 */
    suspend fun resetReportedNotificationPermission()

    /** 알림 런타임 권한 요청이 필요한 OS인지 (Android 13 이상) */
    fun requiresRuntimePermission(): Boolean

    fun isNotificationEnabled(): Boolean

    suspend fun isPermissionPromptShown(): Boolean

    suspend fun markPermissionPromptShown()
}
