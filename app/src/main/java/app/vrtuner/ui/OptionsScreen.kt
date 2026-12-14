package app.vrtuner.ui

import app.vrtuner.core.tr
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.vrtuner.core.Options
import kotlin.math.roundToInt

@Composable
fun OptionsScreen(s: AppState, onStats: () -> Unit) {
    val o = s.data.collectAsState().value.options
    val paused by s.paused.collectAsState()
    val set: (Options) -> Unit = { n -> s.update { it.copy(options = n) } }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let(s::importBackup) }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(tr("Automatic"), style = H1)
        Text(tr("Features that work on their own while you play. Each one is turned on separately."), style = Muted)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Feature(Modifier.weight(1f), tr("Auto saver"), tr("On low battery it switches to Saver, and goes back to your profile when charging or after gaining 5 %."), o.autoSaver, { set(o.copy(autoSaver = it)) }) {
            LabeledSlider(tr("Turn on below"), "${o.saverPct} %", o.saverPct.toFloat(), 5f..50f, steps = 44) { set(o.copy(saverPct = it.roundToInt())) }
        }
        Feature(Modifier.weight(1f), tr("Heat guard"), tr("Steps down one level before the headset throttles itself, and goes back when the chip cools 3 °C."), o.thermalGuard, { set(o.copy(thermalGuard = it)) }) {
            LabeledSlider(tr("Chip limit"), "${o.thermalC} °C", o.thermalC.toFloat(), 60f..88f, steps = 27) { set(o.copy(thermalC = it.roundToInt())) }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Feature(Modifier.weight(1f), tr("Statistics"), tr("Records play time and battery used per hour for each game and profile. Stored only on the headset."), o.stats, { set(o.copy(stats = it)) }) {
            TextButton(onStats) { Text(tr("View statistics ›"), color = C.accent, fontWeight = FontWeight.SemiBold) }
        }
        Feature(Modifier.weight(1f), tr("Backup"), tr("Saves your profiles, assigned games and options to a file in the Downloads folder."), null, {}) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Secondary(tr("Export")) { s.exportBackup() }
                Secondary(tr("Import")) { importer.launch(arrayOf("application/json", "text/plain", "*/*")) }
            }
        }
    }
    Panel(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tr("App style"), style = H2)
                Text(tr("Only changes FrameTune's colors, not your games."), style = Muted)
            }
            Row(Modifier.weight(1.2f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Palettes.all.forEach { p -> Choice(tr(p.label), o.theme == p.id) { set(o.copy(theme = p.id)) } }
            }
        }
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(C.side).padding(horizontal = 22.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Dot(if (paused) C.amber else C.accent)
        Text(
            if (paused) tr("Service paused.") else tr("Service active · checks the open game every 2 s and stops while the screen is off."),
            style = Muted, modifier = Modifier.weight(1f),
        )
        if (paused) Primary(tr("Resume")) { s.resume() }
    }
}

/** `checked == null`: no switch. */
@Composable
private fun Feature(modifier: Modifier, title: String, desc: String, checked: Boolean?, onCheck: (Boolean) -> Unit, extra: @Composable () -> Unit) = Panel(modifier) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = H2); Text(desc, style = Muted)
        }
        checked?.let { Toggle(it, onCheck) }
    }
    if (checked != false) extra()
}
