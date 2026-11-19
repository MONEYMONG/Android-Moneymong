package com.moneymong.moneymong.push

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.moneymong.moneymong.domain.usecase.push.IsLoggedInUseCase
import com.moneymong.moneymong.domain.usecase.push.RegisterPushTokenUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class MoneyMongMessagingService : FirebaseMessagingService() {

    @Inject lateinit var registerPushTokenUseCase: RegisterPushTokenUseCase
    @Inject lateinit var isLoggedInUseCase: IsLoggedInUseCase
    @Inject lateinit var pushNotificationPublisher: PushNotificationPublisher
    @Inject lateinit var foregroundPushBus: ForegroundPushBus

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        serviceScope.launch { registerPushTokenUseCase(token) }
    }

    // FCM 백그라운드 스레드에서 호출된다
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        val message = PushMessage.from(remoteMessage.data) ?: return
        // 로그아웃 상태 기기에는 표시하지 않는다 (토큰 폐기가 실패한 경우의 보조 장치)
        if (!runBlocking { isLoggedInUseCase() }) return

        val isForeground = ProcessLifecycleOwner.get().lifecycle.currentState
            .isAtLeast(Lifecycle.State.STARTED)
        // 포그라운드라도 배너를 띄울 화면이 없으면 시스템 알림으로 대체
        if (isForeground && foregroundPushBus.deliver(message)) return
        pushNotificationPublisher.show(message)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
