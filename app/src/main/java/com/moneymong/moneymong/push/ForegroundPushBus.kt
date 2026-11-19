package com.moneymong.moneymong.push

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/** 포그라운드에서 받은 알림을 앱 내 배너로 전달한다. */
@Singleton
class ForegroundPushBus @Inject constructor() {
    private val _messages = MutableSharedFlow<PushMessage>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val messages: SharedFlow<PushMessage> = _messages.asSharedFlow()

    /** 배너를 띄울 화면이 구독 중일 때만 전달한다. 구독자가 없으면 false (호출 측이 시스템 알림으로 대체). */
    fun deliver(message: PushMessage): Boolean {
        if (_messages.subscriptionCount.value == 0) return false
        return _messages.tryEmit(message)
    }
}
