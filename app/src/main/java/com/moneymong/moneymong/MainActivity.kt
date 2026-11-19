package com.moneymong.moneymong

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.moneymong.moneymong.analytics.AnalyticsTracker
import com.moneymong.moneymong.analytics.LocalAnalyticsTracker
import com.moneymong.moneymong.design_system.error.ErrorDialog
import com.moneymong.moneymong.design_system.theme.MMTheme
import com.moneymong.moneymong.domain.repository.token.TokenRepository
import com.moneymong.moneymong.invite.InviteDeepLinkParser
import com.moneymong.moneymong.push.ForegroundPushBus
import com.moneymong.moneymong.push.PushLinkParser
import com.moneymong.moneymong.push.PushMessage
import com.moneymong.moneymong.push.PushNotificationPublisher
import com.moneymong.moneymong.ui.MoneyMongApp
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import org.orbitmvi.orbit.compose.collectAsState
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    @Inject
    lateinit var tokenRepository: TokenRepository

    @Inject
    lateinit var analyticsTracker: AnalyticsTracker

    @Inject
    lateinit var foregroundPushBus: ForegroundPushBus

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            navigationBarStyle = SystemBarStyle.auto(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
        ).also {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
        }

        setContent {
            val context = LocalContext.current
            val state by viewModel.collectAsState()
            var expired by remember { mutableStateOf(false) }
            var bannerMessage by remember { mutableStateOf<PushMessage?>(null) }

            // MainActivity가 화면에 보일 때만 구독한다. 다른 화면(카카오 로그인 등)이 위에 있으면
            // 구독자가 없어 서비스가 시스템 알림으로 대신 표시한다.
            val lifecycleOwner = LocalLifecycleOwner.current
            LaunchedEffect(lifecycleOwner) {
                lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    foregroundPushBus.messages.collect { bannerMessage = it }
                }
            }

            // 새 알림이 오면 키가 바뀌어 타이머가 다시 시작된다 (내용 교체)
            LaunchedEffect(bannerMessage) {
                if (bannerMessage != null) {
                    delay(BANNER_DURATION_MILLIS)
                    bannerMessage = null
                }
            }

            LaunchedEffect(Unit) {
                tokenRepository.tokenUpdateFailed.collect { isExpired ->
                    expired = isExpired
                    if (isExpired) viewModel.onSessionExpired()
                }
            }

            val shouldUpdate = state.shouldUpdate
            LifecycleStartEffect(key1 = Unit, effects = {
                viewModel.checkShouldUpdate(version = BuildConfig.VERSION_NAME)
                viewModel.onAppForeground()
                onStopOrDispose { }
            })

            CompositionLocalProvider(LocalAnalyticsTracker provides analyticsTracker) {
                MMTheme {
                    if (shouldUpdate) {
                        ErrorDialog(
                            message = "안정적인 머니몽 사용을 위해\n최신 버전으로 업데이트가 필요해요!",
                            confirmText = "업데이트",
                            onConfirm = {
                                val playStoreUrl =
                                    "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}"
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    data = playStoreUrl.toUri()
                                    setPackage("com.android.vending")
                                }
                                context.startActivity(intent)
                            }
                        )
                    }

                    if (state.inviteJoinErrorMessage.isNotEmpty()) {
                        ErrorDialog(
                            message = state.inviteJoinErrorMessage,
                            onConfirm = viewModel::onInviteJoinErrorConfirmed,
                        )
                    }

                    MoneyMongApp(
                        expired = expired,
                        onChangeExpired = { expired = false },
                        inviteCode = state.pendingInvite?.code,
                        inviteJoinFinished = state.inviteJoinFinished,
                        joinAgency = viewModel::joinByInviteCode,
                        pushRoute = state.pendingPushRoute,
                        onPushRouteConsumed = viewModel::onPushRouteConsumed,
                        bannerMessage = bannerMessage,
                        onBannerDismiss = { bannerMessage = null },
                    )
                }
            }
        }

        if (savedInstanceState == null) {
            viewModel.onAppLaunched()
            handleInviteIntent(intent)
            handlePushIntent(intent)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleInviteIntent(intent)
        handlePushIntent(intent)
    }

    private fun handlePushIntent(intent: Intent) {
        val link = intent.getStringExtra(PushNotificationPublisher.EXTRA_PUSH_LINK) ?: return
        // 액티비티가 다시 만들어져도 같은 링크를 또 처리하지 않도록 바로 지운다
        intent.removeExtra(PushNotificationPublisher.EXTRA_PUSH_LINK)
        // 등록되지 않은 링크면 아무것도 하지 않는다 (= 앱만 열기)
        PushLinkParser().parse(link)?.let(viewModel::onPushRouteReceived)
    }

    private fun handleInviteIntent(intent: Intent) {
        val code = InviteDeepLinkParser.parse(intent.data) ?: return

        viewModel.onInviteCodeReceived(code)
    }

    private companion object {
        const val BANNER_DURATION_MILLIS = 3_500L
    }
}
