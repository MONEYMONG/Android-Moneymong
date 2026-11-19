package com.moneymong.moneymong.data.repository.push

import com.moneymong.moneymong.data.datasource.push.FcmTokenDataSource
import com.moneymong.moneymong.data.datasource.push.NotificationPermissionDataSource
import com.moneymong.moneymong.data.datasource.push.PushLocalDataSource
import com.moneymong.moneymong.data.datasource.push.PushRemoteDataSource
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PushRepositoryImplTest {

    private class FakeFcm(val token: String? = "new") : FcmTokenDataSource {
        val calls = mutableListOf<String>()
        override suspend fun getToken(): String? = token.also { calls += "get" }
        override suspend fun deleteToken() { calls += "delete" }
        override fun requestDeleteToken() { calls += "requestDelete" }
    }

    private class FakePermission(var enabled: Boolean) : NotificationPermissionDataSource {
        override val requiresRuntimePermission: Boolean = true
        override fun isEnabled(): Boolean = enabled
    }

    private class FakeRemote(var reportResult: Result<Unit> = Result.success(Unit)) : PushRemoteDataSource {
        val reported = mutableListOf<Boolean>()
        override suspend fun registerToken(token: String): Result<Unit> = Result.success(Unit)
        override suspend fun reportNotificationPermission(enabled: Boolean): Result<Unit> {
            reported += enabled
            return reportResult
        }
    }

    private class FakeLocal(var last: Boolean? = null) : PushLocalDataSource {
        var shown = false
        override suspend fun getLastReportedPermission(): Boolean? = last
        override suspend fun setLastReportedPermission(enabled: Boolean?) { last = enabled }
        override suspend fun isPermissionPromptShown(): Boolean = shown
        override suspend fun markPermissionPromptShown() { shown = true }
    }

    private fun repo(
        fcm: FakeFcm = FakeFcm(),
        permission: FakePermission = FakePermission(true),
        remote: FakeRemote = FakeRemote(),
        local: FakeLocal = FakeLocal(),
    ) = PushRepositoryImpl(fcm, permission, remote, local)

    @Test
    fun `마지막 값이 없으면 보고하고 저장한다`() = runBlocking {
        val remote = FakeRemote(); val local = FakeLocal(last = null)
        repo(permission = FakePermission(true), remote = remote, local = local).reportNotificationPermission()
        assertEquals(listOf(true), remote.reported)
        assertEquals(true, local.last)
    }

    @Test
    fun `마지막 값과 같으면 보고하지 않는다`() = runBlocking {
        val remote = FakeRemote()
        val result = repo(permission = FakePermission(true), remote = remote, local = FakeLocal(last = true))
            .reportNotificationPermission()
        assertTrue(remote.reported.isEmpty())
        assertTrue(result.isSuccess)
    }

    @Test
    fun `값이 바뀌면 보고하고 갱신한다`() = runBlocking {
        val remote = FakeRemote(); val local = FakeLocal(last = true)
        repo(permission = FakePermission(false), remote = remote, local = local).reportNotificationPermission()
        assertEquals(listOf(false), remote.reported)
        assertEquals(false, local.last)
    }

    @Test
    fun `보고 실패면 마지막 값을 바꾸지 않는다`() = runBlocking {
        val local = FakeLocal(last = null)
        val result = repo(remote = FakeRemote(Result.failure(Exception())), local = local)
            .reportNotificationPermission()
        assertNull(local.last)
        assertTrue(result.isFailure)
    }

    @Test
    fun `초기화하면 같은 값도 다시 보고한다`() = runBlocking {
        val remote = FakeRemote(); val local = FakeLocal(last = true)
        val repository = repo(permission = FakePermission(true), remote = remote, local = local)
        repository.resetReportedNotificationPermission()
        repository.reportNotificationPermission()
        assertEquals(listOf(true), remote.reported)
    }

    @Test
    fun `renewToken은 폐기 후 새 토큰을 반환한다`() = runBlocking {
        val fcm = FakeFcm(token = "new")
        val token = repo(fcm = fcm).renewToken()
        assertEquals(listOf("delete", "get"), fcm.calls)
        assertEquals("new", token)
    }
}
