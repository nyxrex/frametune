package app.vrtuner.ui

import app.vrtuner.core.I18n
import app.vrtuner.core.shown
import app.vrtuner.core.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

enum class Dest(val label: String) {
    HOME("Home"), EDITOR("Profiles"), AUTO("Automatic"), STATS("Statistics"), EXPERT("Expert"), CONNECTION("Connection")
}

@Composable
fun MainScreen(s: AppState) {
    var dest by remember { mutableStateOf(Dest.HOME) }
    var editId by remember { mutableStateOf<String?>(null) }
    val connected by s.connected.collectAsState()
    val msg by s.message.collectAsState()
    val theme = s.data.collectAsState().value.options.theme
    val lang = s.data.collectAsState().value.options.lang
    SideEffect { C.p = Palettes.of(theme); I18n.lang = lang }

    Row(Modifier.fillMaxSize().background(Brush.linearGradient(C.p.glow))) {
        Sidebar(dest, connected, onLang = { id -> s.update { it.copy(options = it.options.copy(lang = id)) } }) { dest = it }
        Box(Modifier.weight(1f).fillMaxHeight()) {
            Column(Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                StatusBar(s)
                when (dest) {
                    Dest.HOME -> HomeScreen(s, onEdit = { editId = it; dest = Dest.EDITOR })
                    Dest.EDITOR -> ProfileEditorScreen(s, editId) { editId = it }
                    Dest.AUTO -> OptionsScreen(s) { dest = Dest.STATS }
                    Dest.STATS -> StatsScreen(s)
                    Dest.EXPERT -> ExpertScreen(s)
                    Dest.CONNECTION -> ConnectionScreen(s)
                }
            }
            msg?.let { m ->
                LaunchedEffect(m) { delay(4000); s.message.value = null }
                Snackbar(Modifier.align(Alignment.BottomCenter).padding(24.dp), containerColor = C.navActive, contentColor = C.text,
                    action = { TextButton({ s.message.value = null }) { Text("OK", color = C.accent) } }) { Text(m) }
            }
        }
    }
}

@Composable
private fun Sidebar(dest: Dest, connected: Boolean, onLang: (String) -> Unit, onGo: (Dest) -> Unit) = Column(
    Modifier.width(232.dp).fillMaxHeight().background(C.side.copy(alpha = 0.85f)).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
) {
    Row(Modifier.padding(start = 8.dp, top = 8.dp, bottom = 20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        // Same as the app icon: white F on the violet-to-blue gradient.
        Image(
            painterResource(app.vrtuner.R.drawable.ic_launcher_foreground), null,
            Modifier.size(34.dp).clip(RoundedCornerShape(9.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF8B3DFF), Color(0xFF2F6BFF)), start = Offset(0f, Float.POSITIVE_INFINITY), end = Offset(Float.POSITIVE_INFINITY, 0f))),
        )
        Text("FrameTune", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = C.text)
    }
    Dest.entries.forEach { d ->
        val on = d == dest
        Row(
            Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(10.dp))
                .background(if (on) C.navActive else Color.Transparent)
                .clickable(role = Role.Tab) { onGo(d) }.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.size(width = 3.dp, height = 18.dp).background(if (on) C.accent else Color.Transparent))
            Text(tr(d.label), fontSize = 15.sp, color = if (on) C.text else C.muted, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium)
            if (d == Dest.CONNECTION && !connected) { Spacer(Modifier.weight(1f)); Dot(C.amber) }
        }
    }
    Spacer(Modifier.weight(1f))
    // Language picker always visible, each language written in itself.
    Box {
        var open by remember { mutableStateOf(false) }
        Secondary("🌐  " + I18n.LANGS.first { it.first == I18n.lang }.second, Modifier.fillMaxWidth(), color = C.muted) { open = true }
        DropdownMenu(open, { open = false }, containerColor = C.card) {
            I18n.LANGS.forEach { (id, name) -> DropdownMenuItem({ Text(name, fontWeight = if (id == I18n.lang) FontWeight.SemiBold else FontWeight.Normal) }, { open = false; onLang(id) }) }
        }
    }
}

@Composable
private fun StatusBar(s: AppState) {
    val live by s.live.collectAsState()
    val connected by s.connected.collectAsState()
    val active by s.active.collectAsState()
    val paused by s.paused.collectAsState()
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End), verticalAlignment = Alignment.CenterVertically) {
        live.device?.let {
            Pill(tr("Battery {0} %", it.batteryPct) + if (it.charging) " · " + tr("charging") else "")
            Pill("${it.socTempC.toInt()} °C")
        }
        Pill(if (connected) tr("Connected") else if (live.reconnecting) tr("Connecting…") else tr("Not connected"), if (connected) C.green else C.amber)
        Pill(if (paused) tr("Paused") else tr("Active: {0}", active?.shown ?: "—"), C.accent)
    }
}

@Composable
private fun Pill(text: String, dot: Color? = null) = Row(
    Modifier.clip(RoundedCornerShape(20.dp)).background(C.card).padding(horizontal = 14.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
) { dot?.let { Dot(it) }; Text(text, fontSize = 14.sp, color = C.text) }
