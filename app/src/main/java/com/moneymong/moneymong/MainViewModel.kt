package com.moneymong.moneymong

import com.moneymong.moneymong.android.BaseViewModel
import com.moneymong.moneymong.common.error.HttpError
import com.moneymong.moneymong.domain.usecase.agency.AgencyJoinUseCase
import com.moneymong.moneymong.domain.usecase.agency.SaveAgencyIdUseCase
import com.moneymong.moneymong.domain.usecase.push.DiscardPushTokenUseCase
import com.moneymong.moneymong.domain.usecase.push.ReportNotificationPermissionUseCase
import com.moneymong.moneymong.domain.usecase.push.SyncPushTokenUseCase
import com.moneymong.moneymong.domain.usecase.version.CheckVersionUpdateUseCase
import com.moneymong.moneymong.invite.InviteDeepLink
import com.moneymong.moneymong.model.agency.AgencyJoinRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import org.orbitmvi.orbit.syntax.simple.intent
import org.orbitmvi.orbit.syntax.simple.reduce
import javax.inject.Inject


@HiltViewModel
class MainViewModel @Inject constructor(
    val checkVersionUpdateUseCase: CheckVersionUpdateUseCase,
    private val agencyJoinUseCase: AgencyJoinUseCase,
    private val saveAgencyIdUseCase: SaveAgencyIdUseCase,
    private val syncPushTokenUseCase: SyncPushTokenUseCase,
    private val reportNotificationPermissionUseCase: ReportNotificationPermissionUseCase,
    private val discardPushTokenUseCase: DiscardPushTokenUseCase,
) : BaseViewModel<MainState, MainSideEffect>(MainState()) {

    // 앱 실행마다 FCM 토큰 등록 (기존 사용자·이전 등록 실패·갱신 누락 복구). 결과는 무시하고 다음 실행에 재시도된다.
    fun onAppLaunched() = intent { syncPushTokenUseCase() }

    // 포그라운드 진입 시 OS 알림 허용 여부가 바뀌었으면 보고 (통계용)
    fun onAppForeground() = intent { reportNotificationPermissionUseCase() }

    // 세션 만료 시 FCM 토큰 폐기
    fun onSessionExpired() = intent { discardPushTokenUseCase() }

    fun checkShouldUpdate(version: String) = intent {
        checkVersionUpdateUseCase(version = version)
            .onSuccess { reduce { state.copy(shouldUpdate = false) } }
            .onFailure { reduce { state.copy(shouldUpdate = it.message?.contains("업데이트") == true) } }
    }

    fun joinByInviteCode() = intent {
        val invite = state.pendingInvite ?: return@intent
        val inviteAgencyId = invite.agencyId
        val inviteCode = invite.code

        agencyJoinUseCase(AgencyJoinRequest(invitationCode = inviteCode))
            .onSuccess { response ->
                if (response.certified) saveAgencyIdUseCase(response.agencyId)
                reduce { state.copy(pendingInvite = null, inviteJoinFinished = true) }
            }.onFailure { e ->
                val alreadyJoined =
                    (e as? HttpError.BadRequestError)?.errorCode == ALREADY_JOINED_ERROR_CODE
                if (alreadyJoined) { saveAgencyIdUseCase(inviteAgencyId) }

                reduce {
                    state.copy(
                        pendingInvite = null,
                        inviteJoinFinished = true,
                        inviteJoinErrorMessage = e.message ?: "초대 링크로 가입하지 못했어요",
                    )
                }
            }

    }

    fun onInviteJoinErrorConfirmed() = intent {
        reduce { state.copy(inviteJoinErrorMessage = "") }
    }

    // 알림 탭으로 받은 이동 경로. 로그인 판정이 끝난 뒤 HomeScreen에서 소비한다.
    fun onPushRouteReceived(route: String) = intent {
        reduce { state.copy(pendingPushRoute = route) }
    }

    fun onPushRouteConsumed() = intent {
        reduce { state.copy(pendingPushRoute = null) }
    }

    fun onInviteCodeReceived(invite: InviteDeepLink) = intent {
        reduce { state.copy(pendingInvite = invite, inviteJoinFinished = false) }
    }

    private companion object {
        private const val ALREADY_JOINED_ERROR_CODE = "AGENCY-USER-004"
    }
}