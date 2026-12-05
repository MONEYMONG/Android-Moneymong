package com.moneymong.moneymong.domain.usecase.user

import com.moneymong.moneymong.domain.usecase.push.FakePushRepository
import com.moneymong.moneymong.domain.usecase.push.FakeUserRepository
import com.moneymong.moneymong.domain.usecase.push.SyncPushTokenUseCase
import com.moneymong.moneymong.domain.usecase.push.loggedIn
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LogoutWithdrawalUseCaseTest {
    @Test
    fun `로그아웃 전에 서버에서 기기를 삭제하고 로그아웃 성공 후 토큰을 폐기한다`() = runBlocking {
        val push = FakePushRepository()
        val user = FakeUserRepository(onLogout = { push.calls += "logout" })
        LogoutUseCase(user, push, SyncPushTokenUseCase(loggedIn(), push))()
        assertEquals(listOf("unregister", "logout", "discard"), push.calls)
    }

    @Test
    fun `서버 기기 삭제에 실패해도 로그아웃 후 토큰을 폐기한다`() = runBlocking {
        val push = FakePushRepository(unregisterResult = Result.failure(Exception()))
        val user = FakeUserRepository(onLogout = { push.calls += "logout" })
        val result = LogoutUseCase(user, push, SyncPushTokenUseCase(loggedIn(), push))()
        assertTrue(result.isSuccess)
        assertEquals(listOf("unregister", "logout", "discard"), push.calls)
    }

    @Test
    fun `로그아웃 실패 시 현재 로그인 계정의 기기 등록을 복구한다`() = runBlocking {
        val push = FakePushRepository()
        val user = FakeUserRepository(
            logoutResult = Result.failure(Exception()),
            onLogout = { push.calls += "logout" },
        )
        val result = LogoutUseCase(user, push, SyncPushTokenUseCase(loggedIn(), push))()
        assertTrue(result.isFailure)
        assertEquals(listOf("unregister", "logout", "register:t1"), push.calls)
    }

    @Test
    fun `탈퇴 성공 시 토큰을 폐기한다`() = runBlocking {
        val push = FakePushRepository()
        WithdrawalUseCase(FakeUserRepository(withdrawalResult = Result.success(Unit)), push)()
        assertEquals(listOf("discard"), push.calls)
    }

    @Test
    fun `탈퇴 실패 시 폐기하지 않는다`() = runBlocking {
        val push = FakePushRepository()
        val result = WithdrawalUseCase(FakeUserRepository(withdrawalResult = Result.failure(Exception())), push)()
        assertTrue(result.isFailure)
        assertTrue(push.calls.isEmpty())
    }
}
