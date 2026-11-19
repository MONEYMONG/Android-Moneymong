package com.moneymong.moneymong.push

import java.net.URI
import java.net.URLDecoder

/** 알림 링크를 앱 내 route로 바꾼다. 등록되지 않았거나 잘못된 링크는 null(= 앱만 열기). */
class PushLinkParser(
    private val routes: Map<String, PushRouteBuilder> = PushRoutes.registry,
) {
    fun parse(link: String?): String? {
        if (link.isNullOrBlank()) return null
        return runCatching {
            val uri = URI(link.trim())
            if (!uri.scheme.equals(PushRoutes.PUSH_LINK_SCHEME, ignoreCase = true)) return null
            val key = ((uri.authority ?: "") + (uri.path ?: "")).trimEnd('/')
            val builder = routes[key] ?: return null
            builder(parseQuery(uri.rawQuery))
        }.getOrNull()
    }

    private fun parseQuery(rawQuery: String?): Map<String, String> {
        if (rawQuery.isNullOrEmpty()) return emptyMap()
        return rawQuery.split("&")
            .filter { it.isNotEmpty() }
            .associate { pair ->
                val name = pair.substringBefore("=")
                val value = pair.substringAfter("=", missingDelimiterValue = "")
                decode(name) to decode(value)
            }
    }

    private fun decode(value: String): String = URLDecoder.decode(value, "UTF-8")
}
