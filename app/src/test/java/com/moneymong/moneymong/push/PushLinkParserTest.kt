package com.moneymong.moneymong.push

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PushLinkParserTest {
    private val parser = PushLinkParser(
        mapOf("ledger/detail" to { params -> params["id"]?.let { "ledger_detail/$it" } })
    )

    @Test
    fun `null 또는 공백 링크는 null`() {
        assertNull(parser.parse(null))
        assertNull(parser.parse(" "))
    }

    @Test
    fun `다른 스킴은 null`() {
        assertNull(parser.parse("https://ledger/detail?id=1"))
    }

    @Test
    fun `스킴은 대소문자를 무시한다`() {
        assertEquals("ledger_detail/1", parser.parse("MoneyMong://ledger/detail?id=1"))
    }

    @Test
    fun `등록되지 않은 경로는 null`() {
        assertNull(parser.parse("moneymong://unknown/path"))
    }

    @Test
    fun `등록된 경로는 파라미터로 route를 만든다`() {
        assertEquals("ledger_detail/123", parser.parse("moneymong://ledger/detail?id=123"))
    }

    @Test
    fun `끝 슬래시는 무시한다`() {
        assertEquals("ledger_detail/1", parser.parse("moneymong://ledger/detail/?id=1"))
    }

    @Test
    fun `필수 파라미터가 없으면 null`() {
        assertNull(parser.parse("moneymong://ledger/detail"))
    }

    @Test
    fun `퍼센트 인코딩된 값은 디코딩한다`() {
        val nameParser = PushLinkParser(mapOf("ledger/detail" to { params -> params["name"] }))
        assertEquals("장부", nameParser.parse("moneymong://ledger/detail?name=%EC%9E%A5%EB%B6%80"))
    }

    @Test
    fun `형식이 깨진 링크는 null`() {
        assertNull(parser.parse("moneymong://ledger/detail?id=%"))
        assertNull(parser.parse("::::"))
    }

    @Test
    fun `장부 상세는 알림 이동 경로에 등록되지 않았다`() {
        assertNull(PushLinkParser().parse("moneymong://ledger/detail?id=1"))
    }
}
