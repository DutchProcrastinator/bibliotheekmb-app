package nl.dutchprocrastinator.bibliotheekmb.api

import org.json.JSONObject

data class Hold(
    val id: String,
    val title: String,
    val author: String?,
    val statusCode: String,
    val queuePosition: Int?,
    val ready: Boolean,
    val pickup: String?,
    val paused: Boolean,
) {
    val statusText get() = STATUS_NL[statusCode] ?: statusCode

    companion object {
        private val STATUS_NL = mapOf(
            "ACTIVE" to "In behandeling",
            "AVAILABLE" to "Klaar om af te halen",
            "IN_TRANSIT" to "Onderweg",
        )

        /** Parses the `/hold` response; ready items first, then by queue position (as in the CLI). */
        fun parseList(json: String): List<Hold> {
            val items = JSONObject(json).optJSONArray("items") ?: return emptyList()
            return (0 until items.length()).map { i ->
                val o = items.getJSONObject(i)
                val status = o.optString("holdStatus")
                Hold(
                    id = o.optString("id"),
                    title = o.optString("title", "?"),
                    author = o.optString("author").ifEmpty { null },
                    statusCode = status,
                    queuePosition = if (o.isNull("queuePosition")) null else o.optInt("queuePosition"),
                    ready = o.optBoolean("awaitingPickup") || status == "AVAILABLE",
                    pickup = o.optString("pickupLocationName").ifEmpty { null },
                    paused = o.optBoolean("isPaused"),
                )
            }.sortedWith(compareBy({ !it.ready }, { it.queuePosition ?: 9999 }))
        }
    }
}
