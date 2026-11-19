package com.moneymong.moneymong.home.notification

import com.moneymong.moneymong.android.BaseViewModel
import com.moneymong.moneymong.domain.usecase.push.MarkNotificationPromptShownUseCase
import com.moneymong.moneymong.domain.usecase.push.ReportNotificationPermissionUseCase
import com.moneymong.moneymong.domain.usecase.push.ShouldShowNotificationPromptUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import org.orbitmvi.orbit.syntax.simple.intent
import org.orbitmvi.orbit.syntax.simple.postSideEffect
import javax.inject.Inject

@HiltViewModel
class NotificationPromptViewModel @Inject constructor(
    private val shouldShowNotificationPromptUseCase: ShouldShowNotificationPromptUseCase,
    private val markNotificationPromptShownUseCase: MarkNotificationPromptShownUseCase,
    private val reportNotificationPermissionUseCase: ReportNotificationPermissionUseCase,
) : BaseViewModel<NotificationPromptState, NotificationPromptSideEffect>(NotificationPromptState) {

    fun checkPrompt() = intent {
        if (!shouldShowNotificationPromptUseCase()) return@intent
        // 요청 시점에 저장해 홈 진입이 반복돼도 두 번 묻지 않게 한다
        markNotificationPromptShownUseCase()
        postSideEffect(NotificationPromptSideEffect.RequestPermission)
    }

    fun onPermissionResult() = intent {
        reportNotificationPermissionUseCase()
    }
}
