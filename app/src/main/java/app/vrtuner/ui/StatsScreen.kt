package app.vrtuner.ui

import app.vrtuner.core.shown
import app.vrtuner.core.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.vrtuner.core.Session
import app.vrtuner.core.Stats

@Composable
fun StatsScreen(s: AppState) {
    val data by s.data.collectAsState()
    val games by s.games.collectAsState()
    var days by remember { mutableIntStateOf(7) }
    var sessions by remember { mutableStateOf<List<Session>>(emptyList()) }
    LaunchedEffect(days) { sessions = s.statsDb.since(if (days == 0) 0 else System.currentTimeMillis() - days * 86_400_000L) }
    val names = games.associate { it.pkg to it.name }
    val profileNames = s.allProfiles(data).associate { it.id to it.shown }

    Row(verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(tr("Statistics"), style = H1)
            Text(tr("Battery used per hour of play, not counting time spent charging."), style = Muted)
        }
        Row(Modifier.width(300.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(7 to tr("7 days"), 30 to tr("30 days"), 0 to tr("All")).forEach { (d, l) -> Choice(l, days == d) { days = d } }
        }
    }

    if (!data.options.stats) Text(tr("Statistics are off. Turn them on in Automatic."), style = Muted)
    val byProfile = sessions.groupBy { it.profileId }.mapValues { Stats.drainPerHour(it.value) }.filterValues { it != null }
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Total(Modifier.weight(1f), tr("Play time"), Stats.minutes(sessions).let { "${it / 60} h ${it % 60} min" })
        Total(Modifier.weight(1f), tr("Average drain"), Stats.drainPerHour(sessions)?.let { "${it.toInt()} % / h" } ?: "—")
        Total(Modifier.weight(1f), tr("Most efficient profile"), byProfile.minByOrNull { it.value!! }?.key?.let { profileNames[it] ?: it } ?: "—")
    }

    Panel(Modifier.fillMaxWidth()) {
        Text(tr("BY GAME AND PROFILE"), style = Caps)
        val rows = sessions.groupBy { it.pkg to it.profileId }.map { (k, v) -> Triple(k, Stats.minutes(v), Stats.drainPerHour(v)) }
            .sortedByDescending { it.second }
        if (rows.isEmpty()) Text(tr("No sessions recorded in this period yet."), style = Muted)
        val maxDrain = rows.mapNotNull { it.third }.maxOrNull() ?: 1.0
        LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            items(rows) { (k, mins, drain) ->
                Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(names[k.first] ?: k.first, style = Body, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(0.28f))
                    Text(profileNames[k.second] ?: k.second, style = Muted, modifier = Modifier.weight(0.2f))
                    Text("${mins / 60}:${(mins % 60).toString().padStart(2, '0')}", style = Muted, modifier = Modifier.weight(0.12f))
                    Row(Modifier.weight(0.4f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(5.dp)).background(C.side)) {
                            drain?.let { Box(Modifier.fillMaxWidth((it / maxDrain).toFloat().coerceIn(0.02f, 1f)).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(C.accent)) }
                        }
                        Text(drain?.let { "${it.toInt()} %" } ?: "—", style = Body, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(52.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun Total(modifier: Modifier, label: String, value: String) = Panel(modifier) {
    Text(label, style = Muted)
    Text(value, fontSize = 30.sp, fontWeight = FontWeight.SemiBold, color = C.text, modifier = Modifier.padding(top = 2.dp))
}
