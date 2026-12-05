package com.moneymong.moneymong.data.repository.push

import com.moneymong.moneymong.data.datasource.push.FcmTokenDataSource
import com.moneymong.moneymong.data.datasource.push.NotificationPermissionDataSource
import com.moneymong.moneymong.data.datasource.push.PushLocalDataSource
import com.moneymong.moneymong.data.datasource.push.PushRemoteDataSource
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class PushRepositoryImplTest {

    private class FakeFcm(val token: String? = "new") : FcmTokenDataSource {
        val calls = mutableListOf<String>()
        override suspend fun getToken(): String? = token.also { calls += "get" }
        override suspend fun deleteToken() { calls += "delete" }
        override fun requestDeleteToken() { calls += "requestDelete" }
    }

    private class FakePermission : NotificationPermissionDataSource {
        override val requiresRuntimePermission: Boolean = true
        override fun isEnabled(): Boolean = false
    }

    private class FakeRemote : PushRemoteDataSource {
        val registrations = mutableListOf<Pair<String, String>>()
        val deletions = mutableListOf<String>()

        override suspend fun registerDevice(deviceId: String, token: String): Result<Unit> {
            registrations += deviceId to token
            return Result.success(Unit)
        }

        override suspend fun unregisterDevice(deviceId: String): Result<Unit> {
            deletions += deviceId
            return Result.success(Unit)
        }
    }

    private class FakeLocal(private val deviceId: String? = "installation-id") : PushLocalDataSource {
        var shown = false
        override suspend fun getOrCreateDeviceId(): String = deviceId ?: throw IOException()
        override suspend fun isPermissionPromptShown(): Boolean = shown
        override suspend fun markPermissionPromptShown() { shown = true }
    }

    private fun repo(
        fcm: FakeFcm = FakeFcm(),
        remote: FakeRemote = FakeRemote(),
        local: FakeLocal = FakeLocal(),
    ) = PushRepositoryImpl(fcm, FakePermission(), remote, local)

    @Test
    fun `토큰 갱신과 기기 삭제에 같은 설치 ID를 사용한다`() = runBlocking {
        val remote = FakeRemote()
        val repository = repo(remote = remote)
        repository.registerToken("old-token")
        repository.registerToken("new-token")
        repository.unregisterDevice()
        assertEquals(
            listOf("installation-id" to "old-token", "installation-id" to "new-token"),
            remote.registrations,
        )
        assertEquals(listOf("installation-id"), remote.deletions)
    }

    @Test
    fun `설치 ID를 읽지 못하면 서버 기기 삭제를 실패로 반환한다`() = runBlocking {
        val remote = FakeRemote()
        val result = repo(remote = remote, local = FakeLocal(deviceId = null)).unregisterDevice()
        assertTrue(result.isFailure)
        assertTrue(remote.deletions.isEmpty())
    }

    @Test
    fun `renewToken은 폐기 후 새 토큰을 반환한다`() = runBlocking {
        val fcm = FakeFcm(token = "new")
        val token = repo(fcm = fcm).renewToken()
        assertEquals(listOf("delete", "get"), fcm.calls)
        assertEquals("new", token)
    }
}
