package nl.dutchprocrastinator.bibliotheekmb.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import nl.dutchprocrastinator.bibliotheekmb.api.Hold
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val NL = Locale.forLanguageTag("nl-NL")
private val DAY = DateTimeFormatter.ofPattern("EEEE d MMMM", NL)
private val DAY_YEAR = DateTimeFormatter.ofPattern("d MMM yyyy", NL)
private val TIME = DateTimeFormatter.ofPattern("HH:mm", NL)

@Composable
fun HoldsScreen(
    items: List<Hold>, updated: LocalTime, error: String?, refreshing: Boolean,
    onRefresh: () -> Unit, onLogout: () -> Unit, modifier: Modifier = Modifier,
) {
    PullToRefreshBox(isRefreshing = refreshing, onRefresh = onRefresh, modifier = modifier.fillMaxSize()) {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Reserveringen", style = MaterialTheme.typography.titleLarge)
                        val ready = items.count { it.ready }
                        Text(
                            "${items.size} totaal" + (if (ready > 0) ", $ready klaar" else "") +
                                " · bijgewerkt ${updated.format(TIME)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = onLogout) { Text("Uitloggen") }
                }
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
            }
            if (items.isEmpty()) item { EmptyState() }
            items(items, key = { it.id }) { HoldCard(it) }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Geen reserveringen", style = MaterialTheme.typography.titleMedium)
        Text(
            "Reserveer een boek in de bibliotheek-app of op de website; het verschijnt hier.\nTrek omlaag om te verversen.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun HoldCard(h: Hold) {
    val colors = if (h.ready) CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    else CardDefaults.cardColors()
    Card(colors = colors, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(h.title, style = MaterialTheme.typography.titleMedium)
            h.author?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            val line = buildString {
                append(h.statusText)
                if (!h.ready && h.queuePosition != null) append(" · plek ${h.queuePosition} in de rij")
                if (h.paused) append(" · gepauzeerd")
            }
            Text(line, fontWeight = FontWeight.SemiBold)
            if (h.ready && h.pickupBy != null) {
                Text("Ophalen uiterlijk ${pickupDay(h.pickupBy)}", fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary)
            }
            val details = listOfNotNull(
                h.pickup?.let { "Ophalen in $it" },
                h.placed?.let { "gereserveerd ${it.format(DAY_YEAR)}" },
            ).joinToString(" · ")
            if (details.isNotEmpty()) {
                Text(details.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun pickupDay(d: LocalDate): String {
    val days = ChronoUnit.DAYS.between(LocalDate.now(), d)
    return when {
        days == 0L -> "vandaag"
        days == 1L -> "morgen"
        else -> d.format(DAY)
    }
}
