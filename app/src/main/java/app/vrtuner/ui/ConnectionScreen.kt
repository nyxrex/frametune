package app.vrtuner.ui

import app.vrtuner.core.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ConnectionScreen(s: AppState) {
    val connected by s.connected.collectAsState()
    val live by s.live.collectAsState()
    val permission = s.shell.hasSetupPermission()

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(tr("Connection"), style = H1)
        Text(tr("FrameTune changes settings through your own headset's debugging. Nothing leaves it."), style = Muted)
    }
    Panel(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Box(Modifier.size(56.dp).clip(CircleShape).background(if (connected) Color(0xFF12304A) else C.amberBg), contentAlignment = Alignment.Center) {
                Text(if (connected) "✓" else "!", fontSize = 26.sp, color = if (connected) C.accent else C.amber, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f)) {
                Text(if (connected) tr("Connected") else if (live.reconnecting) tr("Connecting…") else tr("Not connected"), fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = C.text)
                Text(
                    if (connected) tr("Debugging on · 127.0.0.1 · reconnects by itself after a restart")
                    else if (permission) tr("Press Reconnect. If the \"Allow debugging\" or \"Always allow on this network\" prompt appears, accept it.")
                    else tr("Step 1 with the PC is still missing."),
                    style = Muted,
                )
            }
            Secondary(tr("Reconnect")) { s.reconnect() }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Step(Modifier.weight(1.3f), tr("STEP 1 · WITH A PC, ONCE"), permission, tr("Give the app permission")) {
            Text(tr("Connect the headset over USB and run:"), style = Muted)
            Text(
                "adb shell pm grant app.frametune android.permission.WRITE_SECURE_SETTINGS\nadb tcpip 5555",
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.side).padding(12.dp),
                fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = C.text,
            )
        }
        Step(Modifier.weight(1f), tr("STEP 2 · ON THE HEADSET"), connected, tr("Accept the prompts")) {
            Text(tr("\"Allow debugging?\" → tick always allow. And \"Always allow on this network\"."), style = Muted)
        }
        Step(Modifier.weight(1f), tr("AFTER A RESTART"), null, tr("Automatic")) {
            Text(tr("On startup, FrameTune turns wireless debugging back on and applies your profile. If the network prompt appears, accept it."), style = Muted)
        }
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(C.side).padding(horizontal = 22.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(tr("Wi-Fi must be on"), style = Body, fontWeight = FontWeight.SemiBold)
            Text(tr("No internet needed: the headset just has to be connected to a network."), style = Muted)
        }
    }
    Panel(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tr("Something wrong?"), style = H2)
                Text(tr("Creates a report with the version, your headset model and the app's latest messages. It's saved to Downloads; nothing is sent automatically."), style = Muted)
                if (app.vrtuner.core.Report.CONTACT.isNotEmpty()) Text(tr("Send it to {0} on Discord.", app.vrtuner.core.Report.CONTACT), style = Body, fontWeight = FontWeight.SemiBold)
            }
            Secondary(tr("Create report")) { s.makeReport() }
        }
    }
    val ctx = LocalContext.current
    val version = remember { runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull().orEmpty() }
    Text(
        "FrameTune $version · Apache 2.0 · " + tr("Not a Meta app. Use at your own risk.") + "\n" +
            tr("Uses libadb-android, Conscrypt, Jetpack Compose and kotlinx (Apache 2.0), and Bouncy Castle (MIT)."),
        style = Muted.copy(fontSize = 12.sp),
    )
}

/** `done == null`: automatic step. */
@Composable
private fun Step(modifier: Modifier, label: String, done: Boolean?, title: String, body: @Composable () -> Unit) = Panel(modifier) {
    Row {
        Text(label, style = Caps, modifier = Modifier.weight(1f))
        Text(when (done) { true -> tr("Done"); false -> tr("Pending"); null -> tr("Automatic") }, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            color = when (done) { true -> C.green; false -> C.amber; null -> C.accent })
    }
    Text(title, style = H2)
    body()
}
