package com.moneymong.moneymong.data.datasource.push

interface FcmTokenDataSource {
    /** 실패 시 null */
    suspend fun getToken(): String?

    /** 폐기 완료까지 대기한다. 실패는 무시한다. */
    suspend fun deleteToken()

    /** 폐기 요청만 하고 대기하지 않는다. */
    fun requestDeleteToken()
}
