package nl.dutchprocrastinator.bibliotheekmb.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import nl.dutchprocrastinator.bibliotheekmb.auth.Wise
import nl.dutchprocrastinator.bibliotheekmb.auth.WiseSession
import java.net.HttpURLConnection
import java.net.URL

class ApiException(val code: Int) : Exception("HTTP $code")

/** Calls the site's JSON API directly with the captured headers. */
object WiseApi {
    suspend fun holds(s: WiseSession): List<Hold> =
        Hold.parseList(get(s, "/restapi/patron/${s.patronId}/library/${Wise.LIBRARY}/hold?offset=0&limit=100&reservationType=STANDARD"))

    private suspend fun get(s: WiseSession, path: String): String = withContext(Dispatchers.IO) {
        val c = URL(Wise.SITE + path).openConnection() as HttpURLConnection
        try {
            c.setRequestProperty("wise_key", s.wiseKey)
            c.setRequestProperty("authorization", s.authorization)
            c.setRequestProperty("accept", "application/json")
            c.connectTimeout = 15_000
            c.readTimeout = 20_000
            if (c.responseCode >= 400) throw ApiException(c.responseCode)
            c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
    }
}
