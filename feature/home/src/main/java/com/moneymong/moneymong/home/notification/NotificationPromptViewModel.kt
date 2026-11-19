package com.moneymong.moneymong.home.notification

import com.moneymong.moneymong.android.BaseViewModel
import com.moneymong.moneymong.domain.usecase.push.MarkNotificationPromptShownUseCase
import com.moneymong.moneymong.domain.usecase.push.ReportNotificationPermissionUseCase
import com.moneymong.moneymong.domain.usecase.push.ShouldShowNotificationPromptUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import org.orbitmvi.orbit.syntax.simple.intent
import org.orbitmvi.orbit.syntax.simple.postSideEffect
import org.orbitmvi.orbit.syntax.simple.reduce
import javax.inject.Inject

@HiltViewModel
class NotificationPromptViewModel @Inject constructor(
    private val shouldShowNotificationPromptUseCase: ShouldShowNotificationPromptUseCase,
    private val markNotificationPromptShownUseCase: MarkNotificationPromptShownUseCase,
    private val reportNotificationPermissionUseCase: ReportNotificationPermissionUseCase,
) : BaseViewModel<NotificationPromptState, NotificationPromptSideEffect>(NotificationPromptState()) {

    fun checkPrompt() = intent {
        if (state.visible || !shouldShowNotificationPromptUseCase()) return@intent
        // 띄우는 시점에 저장해 홈 진입이 반복돼도 두 번 뜨지 않게 한다
        markNotificationPromptShownUseCase()
        reduce { state.copy(visible = true) }
    }

    fun onAllowClick() = intent {
        reduce { state.copy(visible = false) }
        postSideEffect(NotificationPromptSideEffect.RequestPermission)
    }

    fun onDismiss() = intent {
        reduce { state.copy(visible = false) }
    }

    fun onPermissionResult() = intent {
        reportNotificationPermissionUseCase()
    }
}
