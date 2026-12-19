package nl.dutchprocrastinator.bibliotheekmb.api

import org.json.JSONObject
import java.time.LocalDate

data class Hold(
    val id: String,
    val title: String,
    val author: String?,
    val statusCode: String,
    val queuePosition: Int?,
    val ready: Boolean,
    val pickup: String?,
    val paused: Boolean,
    val placed: LocalDate?,
    /** Last pickup day for ready items; the field name is unconfirmed, so any expiry/pickup date is used. */
    val pickupBy: LocalDate?,
) {
    val statusText get() = STATUS_NL[statusCode] ?: statusCode

    companion object {
        private val STATUS_NL = mapOf(
            "ACTIVE" to "In behandeling",
            "AVAILABLE" to "Klaar om af te halen",
            "IN_TRANSIT" to "Onderweg",
            "IN_TRANSPORT" to "Onderweg", // what the API actually sends (seen 2026-12-19)
        )

        private fun day(s: String?): LocalDate? =
            runCatching { LocalDate.parse(s.orEmpty().take(10)) }.getOrNull()

        private fun pickupBy(o: JSONObject): LocalDate? = o.keys().asSequence()
            .filter { k -> k.lowercase().let { "expir" in it || ("pickup" in it && "date" in it) } }
            .firstNotNullOfOrNull { day(o.optString(it)) }

        /** Parses the `/hold` response; ready first, then in transit, then by queue position. */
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
                    placed = day(o.optString("holdPlacedDate")),
                    pickupBy = pickupBy(o),
                )
            }.sortedWith(compareBy({ !it.ready }, { it.statusText != "Onderweg" }, { it.queuePosition ?: 9999 }))
        }
    }
}
