package com.moneymong.moneymong.domain.usecase.push

import com.moneymong.moneymong.domain.repository.push.PushRepository
import javax.inject.Inject

/** 로그인 상태일 때만 OS 알림 허용 여부를 서버에 보고한다 (통계용). */
class ReportNotificationPermissionUseCase @Inject constructor(
    private val isLoggedIn: IsLoggedInUseCase,
    private val pushRepository: PushRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        if (!isLoggedIn()) return Result.success(Unit)
        return pushRepository.reportNotificationPermission()
    }
}
