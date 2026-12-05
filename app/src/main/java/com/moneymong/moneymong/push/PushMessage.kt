package com.moneymong.moneymong.push

/** 서버가 FCM data 메시지로 보내는 알림 내용 */
data class PushMessage(
    val title: String,
    val body: String,
    val link: String?,
) {
    companion object {
        private const val KEY_TITLE = "title"
        private const val KEY_BODY = "body"
        private const val KEY_LINK = "link"
        private const val KEY_SCREEN = "screen"
        private const val KEY_AGENCY_ID = "agencyId"

        /** title 또는 body가 비어 있으면 표시하지 않으므로 null */
        fun from(data: Map<String, String>): PushMessage? {
            val title = data[KEY_TITLE]?.takeIf { it.isNotBlank() } ?: return null
            val body = data[KEY_BODY]?.takeIf { it.isNotBlank() } ?: return null
            val link = if (data[KEY_SCREEN] == "LEDGER") {
                data[KEY_AGENCY_ID]?.toIntOrNull()?.takeIf { it > 0 }?.let(PushRoutes::ledgerLink)
            } else {
                data[KEY_LINK]?.takeIf { it.isNotBlank() }
            }
            return PushMessage(title = title, body = body, link = link)
        }
    }
}
