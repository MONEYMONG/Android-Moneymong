package com.moneymong.moneymong.data.datasource.push

import com.google.android.gms.tasks.Task
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

class FcmTokenDataSourceImpl @Inject constructor() : FcmTokenDataSource {

    private val messaging: FirebaseMessaging
        get() = FirebaseMessaging.getInstance()

    override suspend fun getToken(): String? =
        messaging.token.awaitOrNull()?.takeIf { it.isNotBlank() }

    override suspend fun deleteToken() {
        messaging.deleteToken().awaitOrNull()
    }

    override fun requestDeleteToken() {
        runCatching { messaging.deleteToken() }
    }

    /** 성공 시 결과, 실패·취소 시 null */
    private suspend fun <T> Task<T>.awaitOrNull(): T? = suspendCancellableCoroutine { continuation ->
        addOnCompleteListener { task ->
            continuation.resume(if (task.isSuccessful) task.result else null)
        }
    }
}
