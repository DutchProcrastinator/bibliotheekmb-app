package nl.dutchprocrastinator.bibliotheekmb

import nl.dutchprocrastinator.bibliotheekmb.api.Hold
import nl.dutchprocrastinator.bibliotheekmb.auth.Wise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HoldParseTest {
    @Test
    fun readyFirstThenByQueuePosition() {
        val json = """{"items":[
          {"id":"1","title":"B","holdStatus":"ACTIVE","queuePosition":7},
          {"id":"2","title":"A","holdStatus":"ACTIVE","queuePosition":2,"author":"X"},
          {"id":"3","title":"C","holdStatus":"AVAILABLE","queuePosition":null,"pickupLocationName":"Centrum"}
        ]}"""
        val holds = Hold.parseList(json)
        assertEquals(listOf("3", "2", "1"), holds.map { it.id })
        assertTrue(holds[0].ready)
        assertNull(holds[0].queuePosition)
        assertEquals("Klaar om af te halen", holds[0].statusText)
        assertEquals(2, holds[1].queuePosition)
    }

    @Test
    fun datesAndTransportStatus() {
        val json = """{"items":[
          {"id":"1","title":"A","holdStatus":"IN_TRANSPORT","holdPlacedDate":"2026-12-14"},
          {"id":"2","title":"B","holdStatus":"AVAILABLE","awaitingPickup":true,"pickupExpiryDate":"2026-12-28T00:00:00"}
        ]}"""
        val (ready, transit) = Hold.parseList(json)
        assertEquals("Onderweg", transit.statusText)
        assertEquals(LocalDate.of(2026, 12, 14), transit.placed)
        assertNull(transit.pickupBy)
        assertEquals(LocalDate.of(2026, 12, 28), ready.pickupBy)
        assertNull(ready.placed)
    }

    @Test
    fun patronIdFromApiUrl() {
        val id = "0123456789abcdef0123456789abcdef"
        assertEquals(id, Wise.patronFromUrl("https://x/restapi/patron/$id/library/I055/hold"))
        assertNull(Wise.patronFromUrl("https://x/restapi/branch/0"))
    }
}
