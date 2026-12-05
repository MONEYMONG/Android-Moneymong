package com.moneymong.moneymong.push

import com.moneymong.moneymong.ledger.navigation.ledgerRouteForAgency

/** 링크 파라미터로 앱 내 이동 route를 만든다. 필요한 파라미터가 없으면 null(= 앱만 열기). */
typealias PushRouteBuilder = (params: Map<String, String>) -> String?

object PushRoutes {
    const val PUSH_LINK_SCHEME = "moneymong"

    fun ledgerLink(agencyId: Int): String = "$PUSH_LINK_SCHEME://ledger?agencyId=$agencyId"

    val registry: Map<String, PushRouteBuilder> = mapOf(
        "ledger" to { params ->
            params["agencyId"]?.toIntOrNull()?.takeIf { it > 0 }?.let(::ledgerRouteForAgency)
        },
    )
}
