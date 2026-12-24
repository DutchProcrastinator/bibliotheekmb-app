package nl.dutchprocrastinator.bibliotheekmb.auth

import nl.dutchprocrastinator.bibliotheekmb.BuildConfig

/** Headers the site's own web app sends to /restapi/, captured during login. Kept in memory only. */
data class WiseSession(
    val wiseKey: String,
    val authorization: String,
    val patronId: String,
    val createdAt: Long = System.currentTimeMillis(),
) {
    /** Access tokens live 5 minutes; treat them as stale a bit earlier. */
    val isFresh get() = System.currentTimeMillis() - createdAt < 4 * 60_000

    override fun toString() = "WiseSession(<redacted>)" // never leak tokens into logs
}

object Wise {
    const val SITE = "https://middenbrabant.hostedwise.nl"
    const val BRANCH = BuildConfig.LIBRARY_BRANCH // from local.properties; the holds list is the same for any branch
    const val LIBRARY = "I055"
    const val HOLDS_PAGE = "$SITE/wise-apps/opac/branch/$BRANCH/my-account/my-holds/physical-materials/STANDARD"
    private val PATRON = Regex("/restapi/patron/([0-9a-f]{32})/")

    fun patronFromUrl(url: String): String? = PATRON.find(url)?.groupValues?.get(1)
}
