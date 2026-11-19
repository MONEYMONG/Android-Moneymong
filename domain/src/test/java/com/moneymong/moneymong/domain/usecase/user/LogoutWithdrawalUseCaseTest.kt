package com.moneymong.moneymong.domain.usecase.user

import com.moneymong.moneymong.domain.usecase.push.FakePushRepository
import com.moneymong.moneymong.domain.usecase.push.FakeUserRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LogoutWithdrawalUseCaseTest {
    @Test
    fun `로그아웃 성공 시 토큰을 폐기한다`() = runBlocking {
        val push = FakePushRepository()
        LogoutUseCase(FakeUserRepository(logoutResult = Result.success(Unit)), push)()
        assertEquals(listOf("discard"), push.calls)
    }

    @Test
    fun `로그아웃 실패 시 폐기하지 않는다`() = runBlocking {
        val push = FakePushRepository()
        val result = LogoutUseCase(FakeUserRepository(logoutResult = Result.failure(Exception())), push)()
        assertTrue(result.isFailure)
        assertTrue(push.calls.isEmpty())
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
