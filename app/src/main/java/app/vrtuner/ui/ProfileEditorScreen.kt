package app.vrtuner.ui

import app.vrtuner.core.shown
import app.vrtuner.core.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.vrtuner.core.Presets
import app.vrtuner.core.Profile
import app.vrtuner.core.Section
import app.vrtuner.core.SettingDef
import app.vrtuner.core.ValueType
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProfileEditorScreen(s: AppState, editId: String?, onSelect: (String?) -> Unit) {
    val data by s.data.collectAsState()
    val profiles = s.allProfiles(data)
    val start = profiles.firstOrNull { it.id == editId }
        ?: newProfile(profiles, profiles.first { it.id == Presets.DEFAULT_ID }.values)
    // The draft rules; editId only remembers the selection across screens.
    var draft by remember { mutableStateOf(start) }
    val pick: (Profile) -> Unit = { draft = it; onSelect(if (it.builtIn || profiles.any { p -> p.id == it.id }) it.id else null) }
    var confirmDelete by remember { mutableStateOf(false) }
    val saved = profiles.firstOrNull { it.id == draft.id }
    val editable = !draft.builtIn

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.weight(1f)) {
            Text(tr("Profiles"), style = Muted)
            if (editable) OutlinedTextField(
                draft.name, { draft = draft.copy(name = it.take(30)) }, singleLine = true, textStyle = H2,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = C.accent, unfocusedBorderColor = C.line),
            ) else Text(draft.shown, style = H1)
        }
        Secondary(tr("Duplicate")) { pick(newProfile(profiles, draft.values, tr("{0} (copy)", draft.shown))) }
        if (editable && saved != null) Secondary(tr("Delete"), color = C.red) { confirmDelete = true }
        if (editable) Primary(tr("Save"), enabled = draft != saved && draft.name.isNotBlank()) {
            s.saveProfile(draft); onSelect(draft.id); s.say(tr("Profile saved"))
        }
    }

    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        LazyColumn(Modifier.width(200.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            item { Text(tr("BUILT-IN"), style = Caps, modifier = Modifier.padding(4.dp)) }
            items(profiles.filter { it.builtIn }, key = { it.id }) { ProfileItem(it.shown, it.id == draft.id) { pick(it) } }
            item { Text(tr("YOURS"), style = Caps, modifier = Modifier.padding(start = 4.dp, top = 14.dp, bottom = 4.dp)) }
            items(profiles.filter { !it.builtIn }, key = { it.id }) { ProfileItem(it.name, it.id == draft.id) { pick(it) } }
            item { ProfileItem(tr("+ New profile"), saved == null, accent = true) { pick(newProfile(profiles, profiles.first { it.id == Presets.DEFAULT_ID }.values)) } }
        }

        val open = remember { mutableStateListOf(Section.PERFORMANCE, Section.QUALITY) }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!editable) item {
                Text(tr("Built-in profiles can't be changed. Press Duplicate to make your own from this one."), style = Muted)
            }
            items(Section.entries.toList()) { sec ->
                val defs = s.catalog.filter { it.section == sec && !it.expertOnly }
                Panel(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().clickable { if (sec in open) open.remove(sec) else open.add(sec) }, verticalAlignment = Alignment.CenterVertically) {
                        Text(tr(sec.label), style = H2, modifier = Modifier.weight(1f))
                        val changed = defs.count { it.key in draft.values }
                        Text(if (changed == 0) tr("no changes") else (if (changed == 1) tr("1 changed") else tr("{0} changed", changed)), style = Muted)
                        Text(if (sec in open) "  ▾" else "  ▸", style = Muted)
                    }
                    if (sec in open) defs.forEach { def ->
                        SettingRow(def, draft.values[def.key], editable) { v ->
                            draft = draft.copy(values = if (v == null) draft.values - def.key else draft.values + (def.key to v))
                        }
                    }
                }
            }
        }
    }

    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text(tr("Delete \"{0}\"?", draft.shown)) },
        text = { Text(tr("Games that used it will switch to the default profile.")) },
        confirmButton = { TextButton({ confirmDelete = false; s.deleteProfile(draft.id); pick(profiles.first { it.id == Presets.DEFAULT_ID }) }) { Text(tr("Delete"), color = C.red) } },
        dismissButton = { TextButton({ confirmDelete = false }) { Text(tr("Cancel"), color = C.muted) } },
        containerColor = C.card,
    )
}

private fun newProfile(all: List<Profile>, values: Map<String, String>, name: String? = null): Profile {
    val n = all.count { !it.builtIn } + 1
    return Profile("mio-${System.currentTimeMillis()}", name ?: tr("My profile {0}", n), false, values)
}

@Composable
private fun ProfileItem(name: String, selected: Boolean, accent: Boolean = false, onClick: () -> Unit) = Text(
    name,
    Modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(10.dp))
        .background(if (selected) C.navActive else Color.Transparent)
        .border(1.dp, if (selected) C.accent.copy(alpha = 0.4f) else Color.Transparent, RoundedCornerShape(10.dp))
        .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 11.dp),
    color = if (accent) C.accent else if (selected) C.text else C.muted,
    fontWeight = if (selected || accent) FontWeight.SemiBold else FontWeight.Normal,
)

@Composable
private fun SettingRow(def: SettingDef, value: String?, enabled: Boolean, onChange: (String?) -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(tr(def.label), style = Muted)
        if (def.needsLaunch) Badge(tr("launch from the app"))
    }
    if (def.help.isNotEmpty()) Text(tr(def.help), style = Muted.copy(fontSize = 12.sp, color = C.muted.copy(alpha = 0.75f)))
    val set: (String?) -> Unit = { if (enabled) onChange(it) }
    when (val t = def.type) {
        is ValueType.Choice -> Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Choice(tr("Keep"), value == null) { set(null) }
            t.options.forEach { o -> Choice(optionLabel(def.key, o), value == o) { set(o) } }
        }
        ValueType.Toggle -> Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Choice(tr("Keep"), value == null) { set(null) }
            Choice(tr("On"), value == "1") { set("1") }
            Choice(tr("Off"), value == "0") { set("0") }
        }
        is ValueType.IntRange -> RangeRow(value, t.min.toFloat(), t.max.toFloat(), set) { f ->
            val q = if (t.max - t.min > 20) 32 else 1
            ((f / q).roundToInt() * q).coerceIn(t.min, t.max).toString()
        }
        is ValueType.FloatRange -> RangeRow(value, t.min, t.max, set) { f -> String.format(Locale.US, "%.2f", f) }
    }
}

@Composable
private fun RangeRow(value: String?, min: Float, max: Float, set: (String?) -> Unit, fmt: (Float) -> String) = Column {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Choice(tr("Keep"), value == null) { set(null) }
        Choice(tr("Change"), value != null) { if (value == null) set(fmt((min + max) / 2)) }
    }
    if (value != null) LabeledSlider(tr("Value"), value, value.toFloatOrNull()?.coerceIn(min, max) ?: min, min..max) { set(fmt(it)) }
}

private fun optionLabel(key: String, o: String) = when {
    key == "msaaLevel" && o == "1" -> "Off"
    key == "msaaLevel" -> "$o×"
    key == "foveation.level" && o == "0" -> "Off"
    key == "refreshRate" -> "$o Hz"
    key == "colorScale" -> when (o) { "1.0,0.95,0.8" -> tr("Warm"); "1.0,0.9,0.65" -> tr("Very warm"); else -> tr("Cool") }
    key.startsWith("texture") -> "$o px"
    else -> o
}
