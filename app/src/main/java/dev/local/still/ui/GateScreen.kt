package dev.local.still.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.local.still.domain.LimitDecision
import kotlinx.coroutines.delay

@Composable
fun GateScreen(vm: LauncherViewModel, gate: Screen.Gate, openUsageSettings: () -> Unit) {
    val blocked = gate.decision is LimitDecision.Blocked
    val look = LocalLook.current
    var wait by remember(gate) { mutableIntStateOf(if (blocked) 10 else 5) }
    LaunchedEffect(gate) { while (wait > 0) { delay(1000); wait-- } }

    Column(Modifier.fillMaxSize().systemBarsPadding().padding(32.dp)) {
        Spacer(Modifier.weight(1f))
        Text(if (blocked) look.blockTitle else look.pauseTitle, fontSize = 44.sp, fontWeight = look.clockWeight, color = if (blocked) Accent else Ink, style = LocalTextStyle.current.merge(glowStyle()))
        Spacer(Modifier.height(16.dp))
        when (val d = gate.decision) {
            is LimitDecision.Blocked -> Text("${gate.label}: ${d.usedMinutes} of ${d.limitMinutes} min used today.", color = Dim, fontSize = 18.sp)
            is LimitDecision.Pause -> if (d.usedMinutes != null)
                Text("${gate.label}: ${d.usedMinutes} of ${d.limitMinutes} min used today.", color = Dim, fontSize = 18.sp)
            else TextItem("Usage access is off, so time can't be counted. Tap to turn it on.", size = 16.sp, color = Dim, onClick = openUsageSettings)
            LimitDecision.Allow -> {}
        }
        Spacer(Modifier.height(40.dp))
        Text(if (wait > 0) "$wait" else "", fontSize = 64.sp, fontWeight = look.clockWeight, color = Faint)
        Spacer(Modifier.weight(1f))
        if (wait == 0) {
            if (blocked) TextItem("1 more minute", size = 20.sp, color = Dim) { vm.openOneMoreMinute(gate.pkg) }
            else TextItem("open ${gate.label}", size = 24.sp) { vm.launchNow(gate.pkg) }
        }
        TextItem(if (blocked) "close" else "not now", size = 24.sp) { vm.screen = Screen.Home }
    }
}
