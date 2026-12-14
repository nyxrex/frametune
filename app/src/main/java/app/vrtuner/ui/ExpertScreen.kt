package app.vrtuner.ui

import app.vrtuner.core.tr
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
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import app.vrtuner.core.Commands
import kotlinx.coroutines.launch

private var warned = false

@Composable
fun ExpertScreen(s: AppState) {
    val keys by s.expertKeys.collectAsState()
    val connected by s.connected.collectAsState()
    val data by s.data.collectAsState()
    var showWarning by remember { mutableStateOf(!warned) }
    var query by rememberSaveable { mutableStateOf("") }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(connected) { if (connected) s.loadExpertKeys() }

    Row(verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(tr("Expert mode"), style = H1)
            Text(keys?.let { tr("{0} hidden settings of your headset's graphics system.", it.size) } ?: tr("Reading settings…"), style = Muted)
        }
        OutlinedTextField(query, { query = it }, Modifier.width(380.dp), singleLine = true, placeholder = { Text(tr("Search setting"), color = C.faint) },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = C.accent, unfocusedBorderColor = C.line))
    }
    Text(
        tr("These settings are undocumented. Everything resets when you restart the headset, and Guardian is blocked."),
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF221B10)).border(1.dp, Color(0xFF4A3818), RoundedCornerShape(12.dp)).padding(14.dp),
        color = Color(0xFFFFD99A),
    )

    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        val shown = keys.orEmpty().filter { query.isBlank() || it.contains(query, ignoreCase = true) }
        Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(16.dp)).background(C.card).border(1.dp, C.line, RoundedCornerShape(16.dp)).padding(8.dp)) {
            if (!connected && keys == null) Text(tr("Connect first (Connection screen)."), style = Muted, modifier = Modifier.padding(12.dp))
            LazyColumn {
                items(shown, key = { it }) { k ->
                    Text(k, Modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(10.dp))
                        .background(if (k == selected) C.navActive else Color.Transparent)
                        .clickable { selected = k }.padding(horizontal = 14.dp, vertical = 12.dp),
                        fontFamily = FontFamily.Monospace, color = if (k == selected) C.text else C.muted, maxLines = 1)
                }
            }
        }
        selected?.let { Editor(s, it, data.customProfiles.map { p -> p.id to p.name }) }
            ?: Panel(Modifier.width(380.dp)) { Text(tr("Pick a setting from the list."), style = Muted) }
    }

    if (showWarning) AlertDialog(
        onDismissRequest = {},
        title = { Text(tr("Before you continue")) },
        text = { Text(tr("Here you can change internal settings without limits. An odd value can make a game look bad or run worse. Nothing is permanent: restart the headset and everything goes back to how it was.")) },
        confirmButton = { TextButton({ warned = true; showWarning = false }) { Text(tr("Got it"), color = C.accent) } },
        containerColor = C.card,
    )
}

@Composable
private fun Editor(s: AppState, key: String, customProfiles: List<Pair<String, String>>) = Panel(Modifier.width(380.dp)) {
    val scope = rememberCoroutineScope()
    var current by remember(key) { mutableStateOf<String?>(null) }
    var value by remember(key) { mutableStateOf("") }
    var error by remember(key) { mutableStateOf<String?>(null) }
    var menu by remember { mutableStateOf(false) }
    LaunchedEffect(key) { current = s.getprop(key); value = current.orEmpty() }

    Text(tr("SELECTED SETTING"), style = Caps)
    Text("debug.oculus.$key", style = H2, fontFamily = FontFamily.Monospace)
    Row { Text(tr("Current value"), style = Muted, modifier = Modifier.weight(1f)); Text(current?.ifEmpty { tr("no value") } ?: "…", style = Body) }
    OutlinedTextField(value, { value = it; error = null }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(tr("New value")) },
        isError = error != null, supportingText = { Text(error ?: tr("Letters, numbers and . , : - _ only (max. 64).")) },
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = C.accent, unfocusedBorderColor = C.line))
    fun write(v: String?) = scope.launch {
        if (v != null && !Commands.isSafeValue(v)) { error = tr("Value not allowed"); return@launch }
        if (s.setExpert(key, v)) { current = s.getprop(key); s.say(tr("Applied")) } else s.say(tr("Couldn't apply it. Are you connected?"))
    }
    Primary(tr("Apply"), Modifier.fillMaxWidth(), enabled = value.isNotEmpty()) { write(value) }
    Secondary(tr("Clear value"), Modifier.fillMaxWidth()) { write(null) }
    Box {
        TextButton({ menu = true }, enabled = customProfiles.isNotEmpty() && Commands.isSafeValue(value) && value.isNotEmpty()) {
            Text(if (customProfiles.isEmpty()) tr("Create your own profile to save settings") else tr("Add to a profile"), color = C.accent)
        }
        DropdownMenu(menu, { menu = false }, containerColor = C.card) {
            customProfiles.forEach { (id, name) ->
                DropdownMenuItem({ Text(name) }, {
                    menu = false
                    s.data.value.customProfiles.firstOrNull { it.id == id }?.let { p -> s.saveProfile(p.copy(values = p.values + (key to value))) }
                    s.say(tr("Added to {0}", name))
                })
            }
        }
    }
}
