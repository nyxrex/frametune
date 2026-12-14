package app.vrtuner.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** A complete app style. `glow`: background gradient. */
data class Palette(
    val id: String, val label: String,
    val bg: Color, val side: Color, val card: Color, val line: Color, val lineSoft: Color, val navActive: Color,
    val text: Color, val muted: Color, val faint: Color, val accent: Color, val onAccent: Color, val glow: List<Color>,
)

object Palettes {
    /** Matches the icon: violet to blue. */
    val FRAMETUNE = Palette(
        "frametune", "FrameTune",
        bg = Color(0xFF0E0B1F), side = Color(0xFF130F2A), card = Color(0xFF1A1538), line = Color(0xFF2C2656), lineSoft = Color(0xFF251F4A),
        navActive = Color(0xFF2A2160), text = Color(0xFFECEBFF), muted = Color(0xFFB0ACD6), faint = Color(0xFF8F8AB8),
        accent = Color(0xFF8C7CFF), onAccent = Color(0xFF0D0A22), glow = listOf(Color(0xFF1B1140), Color(0xFF0B1233)),
    )
    val AZUL = Palette(
        "azul", "Dark blue",
        bg = Color(0xFF0E1116), side = Color(0xFF12161C), card = Color(0xFF171B22), line = Color(0xFF262C36), lineSoft = Color(0xFF222833),
        navActive = Color(0xFF1C2633), text = Color(0xFFE8ECF2), muted = Color(0xFFA9B3C1), faint = Color(0xFF8A95A5),
        accent = Color(0xFF4CC2FF), onAccent = Color(0xFF071019), glow = listOf(Color(0xFF0E1116), Color(0xFF0E1116)),
    )
    /** Pure black with a violet accent. */
    val OLED = Palette(
        "oled", "Black",
        bg = Color(0xFF000000), side = Color(0xFF070707), card = Color(0xFF101010), line = Color(0xFF242424), lineSoft = Color(0xFF1A1A1A),
        navActive = Color(0xFF1C1A26), text = Color(0xFFF2F2F2), muted = Color(0xFFA8A8A8), faint = Color(0xFF8A8A8A),
        accent = Color(0xFFA78BFF), onAccent = Color(0xFF10081F), glow = listOf(Color(0xFF000000), Color(0xFF000000)),
    )
    val all = listOf(FRAMETUNE, AZUL, OLED)
    fun of(id: String) = all.firstOrNull { it.id == id } ?: FRAMETUNE
}

/** Colors of the active style; changing `p` redraws the UI. */
object C {
    var p by mutableStateOf(Palettes.FRAMETUNE)
    val bg get() = p.bg
    val side get() = p.side
    val card get() = p.card
    val line get() = p.line
    val lineSoft get() = p.lineSoft
    val navActive get() = p.navActive
    val text get() = p.text
    val muted get() = p.muted
    val faint get() = p.faint
    val accent get() = p.accent
    val onAccent get() = p.onAccent
    val amber = Color(0xFFFFB547)
    val amberBg = Color(0xFF2A2213)
    val amberText = Color(0xFFFFCF7A)
    val green = Color(0xFF7BE0A7)
    val red = Color(0xFFFF7A7A)
}

@Composable
fun AppTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = darkColorScheme(
        primary = C.accent, onPrimary = C.onAccent, background = C.bg, surface = C.card,
        onSurface = C.text, onBackground = C.text, outline = C.line, error = C.red,
    ),
    content = content,
)

val H1: TextStyle get() = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.SemiBold, color = C.text)
val H2: TextStyle get() = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = C.text)
val Body: TextStyle get() = TextStyle(fontSize = 15.sp, color = C.text)
val Muted: TextStyle get() = TextStyle(fontSize = 14.sp, color = C.muted)
val Caps: TextStyle get() = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = C.faint, letterSpacing = 0.7.sp)

@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) = Column(
    modifier.clip(RoundedCornerShape(16.dp)).background(C.card).border(1.dp, C.line, RoundedCornerShape(16.dp)).padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    content = content,
)

@Composable
fun Primary(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) = Button(
    onClick, modifier.heightIn(min = 44.dp), enabled = enabled, shape = RoundedCornerShape(10.dp),
    colors = ButtonDefaults.buttonColors(containerColor = C.accent, contentColor = C.onAccent),
) { Text(text, fontWeight = FontWeight.SemiBold) }

@Composable
fun Secondary(text: String, modifier: Modifier = Modifier, color: Color = C.text, enabled: Boolean = true, onClick: () -> Unit) = OutlinedButton(
    onClick, modifier.heightIn(min = 44.dp), enabled = enabled, shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, C.line), colors = ButtonDefaults.outlinedButtonColors(containerColor = C.side, contentColor = color),
) { Text(text, fontWeight = FontWeight.SemiBold) }

/** A button in a row of mutually exclusive options. */
@Composable
fun RowScope.Choice(label: String, selected: Boolean, weight: Boolean = true, onClick: () -> Unit) = Box(
    (if (weight) Modifier.weight(1f) else Modifier.widthIn(min = 52.dp))
        .heightIn(min = 38.dp).clip(RoundedCornerShape(8.dp))
        .background(if (selected) C.accent else C.side)
        .border(1.dp, if (selected) C.accent else C.line, RoundedCornerShape(8.dp))
        .clickable(role = Role.RadioButton, onClick = onClick).padding(horizontal = 10.dp),
    contentAlignment = Alignment.Center,
) { Text(label, fontSize = 14.sp, color = if (selected) C.onAccent else C.muted, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) }

@Composable
fun Badge(text: String, fg: Color = C.amberText, bg: Color = C.amberBg) =
    Text(text, Modifier.clip(RoundedCornerShape(10.dp)).background(bg).padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 11.sp, color = fg, fontWeight = FontWeight.SemiBold)

@Composable
fun Dot(color: Color) = Box(Modifier.size(10.dp).clip(CircleShape).background(color))

@Composable
fun Toggle(checked: Boolean, onChange: (Boolean) -> Unit) = Switch(
    checked, onChange,
    colors = SwitchDefaults.colors(checkedTrackColor = C.accent, checkedThumbColor = C.onAccent, uncheckedTrackColor = C.side, uncheckedBorderColor = C.line),
)

@Composable
fun LabeledSlider(label: String, valueText: String, value: Float, range: ClosedFloatingPointRange<Float>, steps: Int = 0, onChange: (Float) -> Unit) = Column {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = Muted); Text(valueText, style = Body, fontWeight = FontWeight.SemiBold)
    }
    Slider(value, onChange, valueRange = range, steps = steps,
        colors = SliderDefaults.colors(thumbColor = C.accent, activeTrackColor = C.accent, inactiveTrackColor = C.side))
}
