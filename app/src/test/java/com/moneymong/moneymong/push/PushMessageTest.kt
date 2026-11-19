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
