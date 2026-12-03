package dev.local.still.ui

import android.content.Intent
import android.provider.AlarmClock
import android.text.format.DateFormat
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(vm: LauncherViewModel) {
    val ctx = LocalContext.current
    val settings by vm.settings.collectAsState()
    val apps by vm.apps.collectAsState()
    val held by vm.held.collectAsState()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) { now = System.currentTimeMillis(); delay(60_000 - now % 60_000) }
    }
    val timePattern = if (DateFormat.is24HourFormat(ctx)) "HH:mm" else "h:mm"
    val favorites = remember(apps, settings.favorites) {
        val installed = apps.mapTo(HashSet()) { it.packageName }
        settings.favorites.filter { it in installed }
    }
    val timeFmt = remember(timePattern) { SimpleDateFormat(timePattern, Locale.getDefault()) }
    val dateFmt = remember { SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()) }

    Column(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var drag = 0f
                detectVerticalDragGestures(
                    onDragStart = { drag = 0f },
                    onDragEnd = { if (drag < -120f) vm.screen = Screen.Apps },
                ) { _, dy -> drag += dy }
            }
            .pointerInput(Unit) { detectTapGestures(onLongPress = { vm.screen = Screen.Settings }) }
            .systemBarsPadding()
            .padding(horizontal = 32.dp),
    ) {
        Spacer(Modifier.height(40.dp))
        TextItem(timeFmt.format(Date(now)), size = 72.sp, weight = FontWeight.Thin) {
            runCatching { ctx.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
        Text(dateFmt.format(Date(now)), color = Dim, fontSize = 18.sp)
        if (held.isNotEmpty()) {
            TextItem("${held.size} held notification${if (held.size == 1) "" else "s"}", size = 16.sp, color = Dim) {
                vm.screen = Screen.Held
            }
        }
        Spacer(Modifier.weight(1f))
        if (favorites.isEmpty()) {
            Text("Long-press any app in the list\nto add it here.", color = Faint, fontSize = 16.sp)
        }
        favorites.forEach { pkg -> TextItem(vm.label(pkg), size = 30.sp) { vm.requestOpen(pkg) } }
        Spacer(Modifier.weight(1f))
        TextItem("all apps", size = 16.sp, color = Faint, modifier = Modifier.padding(bottom = 12.dp)) {
            vm.screen = Screen.Apps
        }
    }
}
