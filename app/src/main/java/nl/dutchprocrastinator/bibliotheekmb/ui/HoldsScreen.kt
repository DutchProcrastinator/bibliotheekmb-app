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
import androidx.compose.ui.unit.dp
import nl.dutchprocrastinator.bibliotheekmb.api.Hold

@Composable
fun HoldsScreen(
    items: List<Hold>, error: String?, refreshing: Boolean,
    onRefresh: () -> Unit, onLogout: () -> Unit, modifier: Modifier = Modifier,
) {
    PullToRefreshBox(isRefreshing = refreshing, onRefresh = onRefresh, modifier = modifier.fillMaxSize()) {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Reserveringen (${items.size}, ${items.count { it.ready }} klaar)",
                        style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onLogout) { Text("Uitloggen") }
                }
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
            }
            items(items, key = { it.id }) { HoldCard(it) }
        }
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
            h.pickup?.let { Text("Ophalen: $it", style = MaterialTheme.typography.bodySmall) }
        }
    }
}
