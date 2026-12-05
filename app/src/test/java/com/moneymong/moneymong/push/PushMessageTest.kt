package com.moneymong.moneymong.push

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PushMessageTest {
    @Test
    fun `title과 body가 있으면 메시지를 만든다`() {
        assertEquals(PushMessage("T", "B", null), PushMessage.from(mapOf("title" to "T", "body" to "B")))
    }

    @Test
    fun `link가 있으면 담는다`() {
        val message = PushMessage.from(mapOf("title" to "T", "body" to "B", "link" to "moneymong://x"))
        assertEquals("moneymong://x", message?.link)
    }

    @Test
    fun `LEDGER 알림을 해당 소속의 장부 경로로 변환한다`() {
        val message = PushMessage.from(
            mapOf("title" to "T", "body" to "B", "screen" to "LEDGER", "agencyId" to "81"),
        )
        assertEquals("ledger_route/false?agencyId=81", PushLinkParser().parse(message?.link))
    }

    @Test
    fun `알 수 없는 화면이나 유효하지 않은 소속 ID는 앱만 연다`() {
        val content = mapOf("title" to "T", "body" to "B")
        assertNull(PushMessage.from(content + ("screen" to "UNKNOWN"))?.link)
        assertNull(PushMessage.from(content + mapOf("screen" to "LEDGER", "agencyId" to "-1"))?.link)
        assertNull(PushMessage.from(content + ("screen" to "LEDGER"))?.link)
    }

    @Test
    fun `title이 없으면 null`() {
        assertNull(PushMessage.from(mapOf("body" to "B")))
    }

    @Test
    fun `body가 공백이면 null`() {
        assertNull(PushMessage.from(mapOf("title" to "T", "body" to "  ")))
    }

    @Test
    fun `link가 공백이면 null 링크`() {
        assertNull(PushMessage.from(mapOf("title" to "T", "body" to "B", "link" to " "))?.link)
    }
}
