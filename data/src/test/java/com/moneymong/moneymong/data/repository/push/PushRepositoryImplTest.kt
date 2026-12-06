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
        override fun requestDeleteToken() { calls += "requestDelete" }
    }

    private class FakePermission : NotificationPermissionDataSource {
        override val requiresRuntimePermission: Boolean = true
        override fun isEnabled(): Boolean = false
    }

    private class FakeRemote : PushRemoteDataSource {
        val registrations = mutableListOf<Pair<String, String>>()
        val deletions = mutableListOf<String>()
        var registerResult: Result<Unit> = Result.success(Unit)

        override suspend fun registerDevice(deviceId: String, token: String): Result<Unit> {
            registrations += deviceId to token
            return registerResult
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
    fun `이미 등록에 성공한 토큰은 다시 보내지 않는다`() = runBlocking {
        val remote = FakeRemote()
        val repository = repo(remote = remote)
        repository.registerToken("token")
        repository.registerToken("token")
        assertEquals(listOf("installation-id" to "token"), remote.registrations)
    }

    @Test
    fun `등록에 실패한 토큰은 다음 요청에서 다시 보낸다`() = runBlocking {
        val remote = FakeRemote().apply { registerResult = Result.failure(IOException()) }
        val repository = repo(remote = remote)
        repository.registerToken("token")
        remote.registerResult = Result.success(Unit)
        repository.registerToken("token")
        assertEquals(2, remote.registrations.size)
    }

    @Test
    fun `기기 삭제나 토큰 폐기 후에는 같은 토큰도 다시 등록한다`() = runBlocking {
        val remote = FakeRemote()
        val repository = repo(remote = remote)
        repository.registerToken("token")
        repository.unregisterDevice()
        repository.registerToken("token")
        repository.discardToken()
        repository.registerToken("token")
        assertEquals(3, remote.registrations.size)
    }

    @Test
    fun `설치 ID를 읽지 못하면 서버 기기 삭제를 실패로 반환한다`() = runBlocking {
        val remote = FakeRemote()
        val result = repo(remote = remote, local = FakeLocal(deviceId = null)).unregisterDevice()
        assertTrue(result.isFailure)
        assertTrue(remote.deletions.isEmpty())
    }
}
