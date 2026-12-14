package app.vrtuner.ui

import app.vrtuner.core.shown
import app.vrtuner.core.tr
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vrtuner.service.Game

@Composable
fun HomeScreen(s: AppState, onEdit: (String?) -> Unit) {
    val data by s.data.collectAsState()
    val games by s.games.collectAsState()
    val paused by s.paused.collectAsState()
    var confirmReset by remember { mutableStateOf(false) }
    val profiles = s.allProfiles(data)

    Text(tr("Home"), style = H1)
    if (paused) Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(C.amberBg).padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(tr("FrameTune is paused: no profile is applied."), color = C.amberText, modifier = Modifier.weight(1f))
        Primary(tr("Resume")) { s.resume() }
    }

    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Panel(Modifier.width(360.dp)) {
            Text(tr("Default profile"), style = H2)
            Text(tr("Used in Home and in games with no profile assigned."), style = Muted)
            profiles.forEach { p ->
                val on = p.id == data.defaultProfileId
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(RoundedCornerShape(12.dp))
                        .background(if (on) C.navActive else C.side)
                        .border(1.dp, if (on) C.accent else C.line, RoundedCornerShape(12.dp))
                        .clickable { s.update { it.copy(defaultProfileId = p.id) } }.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(p.shown, style = Body, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    p.values["refreshRate"]?.let { Text("$it Hz", style = Muted) }
                }
            }
            Secondary(tr("Create your own profile"), Modifier.fillMaxWidth(), color = C.accent) { onEdit(null) }
            Secondary(tr("Factory reset"), Modifier.fillMaxWidth(), color = C.muted) { confirmReset = true }
        }

        Panel(Modifier.weight(1f).fillMaxHeight()) {
            var query by remember { mutableStateOf("") }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Your games") + " · ${games.size}", style = H2, modifier = Modifier.weight(1f))
                OutlinedTextField(
                    query, { query = it }, Modifier.width(260.dp), singleLine = true,
                    placeholder = { Text(tr("Search game"), color = C.faint) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = C.accent, unfocusedBorderColor = C.line),
                )
            }
            val shown = games.filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }
            if (games.isEmpty()) Text(tr("No installed games found."), style = Muted)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(shown, key = { it.pkg }) { g ->
                    GameRow(g, data.assignments[g.pkg]?.let { id -> profiles.firstOrNull { it.id == id } }?.shown,
                        profiles.map { it.id to it.shown },
                        onAssign = { id -> s.update { d -> d.copy(assignments = if (id == null) d.assignments - g.pkg else d.assignments + (g.pkg to id)) } },
                        onPlay = { s.play(g.pkg) })
                }
            }
        }
    }

    if (confirmReset) AlertDialog(
        onDismissRequest = { confirmReset = false },
        title = { Text(tr("Factory reset?")) },
        text = { Text(tr("Removes every setting FrameTune applied and pauses it. Your profiles are kept.")) },
        confirmButton = { TextButton({ confirmReset = false; s.factoryReset() }) { Text(tr("Reset"), color = C.accent) } },
        dismissButton = { TextButton({ confirmReset = false }) { Text(tr("Cancel"), color = C.muted) } },
        containerColor = C.card,
    )
}

@Composable
private fun GameRow(g: Game, assigned: String?, options: List<Pair<String, String>>, onAssign: (String?) -> Unit, onPlay: () -> Unit) = Row(
    Modifier.fillMaxWidth().height(60.dp).clip(RoundedCornerShape(12.dp)).background(C.side).padding(horizontal = 12.dp),
    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
) {
    val icon = remember(g.pkg) { g.icon?.toImage() }
    Box(Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(C.card)) { icon?.let { Image(it, null, Modifier.size(40.dp)) } }
    Text(g.name, style = Body, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
    Box {
        var open by remember { mutableStateOf(false) }
        Secondary(assigned ?: tr("Default"), Modifier.width(170.dp), color = if (assigned != null) C.accent else C.muted) { open = true }
        DropdownMenu(open, { open = false }, containerColor = C.card) {
            DropdownMenuItem({ Text(tr("Default")) }, { open = false; onAssign(null) })
            options.forEach { (id, name) -> DropdownMenuItem({ Text(name) }, { open = false; onAssign(id) }) }
        }
    }
    Primary(tr("Play"), Modifier.width(96.dp), onClick = onPlay)
}

private fun Drawable.toImage(px: Int = 96): ImageBitmap {
    val b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
    setBounds(0, 0, px, px); draw(Canvas(b))
    return b.asImageBitmap()
}

