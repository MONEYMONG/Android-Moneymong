package com.moneymong.moneymong.network.api

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.moneymong.moneymong.model.push.RegisterDeviceTokenRequest
import com.moneymong.moneymong.model.sign.RefreshTokenRequest
import com.moneymong.moneymong.network.adapter.ResultCallAdapterFactory
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PushApiTest {
    private lateinit var request: Request
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://example.test/")
        .client(OkHttpClient.Builder().addInterceptor { chain ->
            request = chain.request()
            Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body("".toResponseBody())
                .build()
        }.build())
        .addConverterFactory(GsonConverterFactory.create())
        .addCallAdapterFactory(ResultCallAdapterFactory.create())
        .build()

    @Test
    fun `기기를 등록하고 빈 200 응답을 처리한다`() = runBlocking {
        val api = retrofit.create(PushApi::class.java)
        val result = api.registerDevice(RegisterDeviceTokenRequest("installation-id", "fcm-token", "ANDROID"))

        assertTrue(result.isSuccess)
        assertEquals("PUT", request.method)
        assertEquals("/api/v1/notifications/devices", request.url.encodedPath)
        assertBody("""{"deviceId":"installation-id","token":"fcm-token","platform":"ANDROID"}""")
    }

    @Test
    fun `설치 ID로 기기를 삭제하고 빈 200 응답을 처리한다`() = runBlocking {
        val api = retrofit.create(PushApi::class.java)
        val result = api.unregisterDevice("installation-id")

        assertTrue(result.isSuccess)
        assertEquals("DELETE", request.method)
        assertEquals("/api/v1/notifications/devices/installation-id", request.url.encodedPath)
    }

    @Test
    fun `로그아웃 요청을 refreshToken 필드가 있는 JSON으로 보낸다`() = runBlocking {
        val api = retrofit.create(UserApi::class.java)
        val result = api.logout(RefreshTokenRequest("refresh-token"))

        assertTrue(result.isSuccess)
        assertEquals("DELETE", request.method)
        assertEquals("/api/v1/tokens", request.url.encodedPath)
        assertBody("""{"refreshToken":"refresh-token"}""")
    }

    private fun assertBody(expected: String) {
        val buffer = Buffer()
        checkNotNull(request.body).writeTo(buffer)
        val gson = Gson()
        assertEquals(
            gson.fromJson(expected, JsonObject::class.java),
            gson.fromJson(buffer.readUtf8(), JsonObject::class.java),
        )
    }
}
