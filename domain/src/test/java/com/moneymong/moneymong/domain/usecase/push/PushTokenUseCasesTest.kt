package com.moneymong.moneymong.domain.usecase.push

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncPushTokenUseCaseTest {
    @Test
    fun `로그인 안 됨이면 등록하지 않는다`() = runBlocking {
        val push = FakePushRepository()
        SyncPushTokenUseCase(loggedIn(null), push)()
        assertTrue(push.calls.isEmpty())
    }

    @Test
    fun `accessToken이 빈 문자열이면 로그인 안 됨`() = runBlocking {
        val push = FakePushRepository()
        SyncPushTokenUseCase(loggedIn(""), push)()
        assertTrue(push.calls.isEmpty())
    }

    @Test
    fun `로그인 상태면 현재 토큰을 등록한다`() = runBlocking {
        val push = FakePushRepository(current = "t1")
        SyncPushTokenUseCase(loggedIn(), push)()
        assertEquals(listOf("register:t1"), push.calls)
    }

    @Test
    fun `토큰 조회 실패면 실패를 반환한다`() = runBlocking {
        val push = FakePushRepository(current = null)
        val result = SyncPushTokenUseCase(loggedIn(), push)()
        assertTrue(result.isFailure)
        assertTrue(push.calls.isEmpty())
    }
}

class RegisterPushTokenUseCaseTest {
    @Test
    fun `로그인 안 됨이면 등록하지 않는다`() = runBlocking {
        val push = FakePushRepository()
        RegisterPushTokenUseCase(loggedIn(null), push)("x")
        assertTrue(push.calls.isEmpty())
    }

    @Test
    fun `로그인 상태면 전달받은 토큰을 등록한다`() = runBlocking {
        val push = FakePushRepository()
        RegisterPushTokenUseCase(loggedIn(), push)("x")
        assertEquals(listOf("register:x"), push.calls)
    }
}

class ReportNotificationPermissionUseCaseTest {
    @Test
    fun `로그인 안 됨이면 보고하지 않는다`() = runBlocking {
        val push = FakePushRepository()
        ReportNotificationPermissionUseCase(loggedIn(null), push)()
        assertTrue(push.calls.isEmpty())
    }

    @Test
    fun `로그인 상태면 보고를 요청한다`() = runBlocking {
        val push = FakePushRepository()
        ReportNotificationPermissionUseCase(loggedIn(), push)()
        assertEquals(listOf("report"), push.calls)
    }
}

class RenewPushTokenUseCaseTest {
    @Test
    fun `기준값 초기화 후 새 토큰 등록, 그다음 보고`() = runBlocking {
        val push = FakePushRepository(renewed = "t2")
        RenewPushTokenUseCase(push)()
        assertEquals(listOf("reset", "register:t2", "report"), push.calls)
    }

    @Test
    fun `새 토큰 발급 실패여도 보고한다`() = runBlocking {
        val push = FakePushRepository(renewed = null)
        RenewPushTokenUseCase(push)()
        assertEquals(listOf("reset", "report"), push.calls)
    }
}

class ShouldShowNotificationPromptUseCaseTest {
    @Test
    fun `런타임 권한이 필요 없으면 false`() = runBlocking {
        assertEquals(false, ShouldShowNotificationPromptUseCase(FakePushRepository(requiresRuntime = false))())
    }

    @Test
    fun `이미 안내했으면 false`() = runBlocking {
        assertEquals(false, ShouldShowNotificationPromptUseCase(FakePushRepository(promptShown = true))())
    }

    @Test
    fun `이미 허용돼 있으면 false`() = runBlocking {
        assertEquals(false, ShouldShowNotificationPromptUseCase(FakePushRepository(enabled = true))())
    }

    @Test
    fun `조건을 모두 만족하면 true`() = runBlocking {
        assertEquals(true, ShouldShowNotificationPromptUseCase(FakePushRepository())())
    }
}
