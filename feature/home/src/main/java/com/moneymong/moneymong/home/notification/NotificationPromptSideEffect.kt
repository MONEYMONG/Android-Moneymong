package com.moneymong.moneymong.home.notification

import com.moneymong.moneymong.android.SideEffect

sealed interface NotificationPromptSideEffect : SideEffect {
    object RequestPermission : NotificationPromptSideEffect
}
