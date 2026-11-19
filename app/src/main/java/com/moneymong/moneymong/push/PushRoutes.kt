package com.moneymong.moneymong.push

/** 링크 파라미터로 앱 내 이동 route를 만든다. 필요한 파라미터가 없으면 null(= 앱만 열기). */
typealias PushRouteBuilder = (params: Map<String, String>) -> String?

object PushRoutes {
    /** 서버와 약속한 알림 링크 스킴. 바뀌면 여기만 수정한다. */
    const val PUSH_LINK_SCHEME = "moneymong"

    /**
     * 알림 링크 경로 → 앱 내 route.
     * 1차에는 등록된 경로가 없어 모든 알림이 "앱만 열기"로 동작한다.
     * 추가 예: "ledger/detail" to { params -> params["id"]?.let { "ledger_detail/$it" } }
     * 링크로는 화면 이동만 한다. 가입·삭제 같은 동작을 실행하는 경로는 등록하지 않는다.
     */
    val registry: Map<String, PushRouteBuilder> = emptyMap()
}
