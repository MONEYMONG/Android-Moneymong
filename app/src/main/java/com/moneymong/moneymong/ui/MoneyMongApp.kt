package com.moneymong.moneymong.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.moneymong.moneymong.home.HomeScreen
import com.moneymong.moneymong.push.PushMessage

@Composable
fun MoneyMongApp(
    expired: Boolean,
    onChangeExpired: (Boolean) -> Unit,
    inviteCode: String?,
    inviteJoinFinished: Boolean,
    joinAgency: () -> Unit,
    bannerMessage: PushMessage?,
    onBannerDismiss: () -> Unit,
) {
    Box {
        HomeScreen(
            expired = expired,
            onChangeExpired = onChangeExpired,
            inviteCode = inviteCode,
            inviteJoinFinished = inviteJoinFinished,
            joinAgency = joinAgency
        )
        PushBanner(
            modifier = Modifier.align(Alignment.TopCenter),
            message = bannerMessage,
            onDismiss = onBannerDismiss,
        )
    }
}
