package dev.local.still.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HeldScreen(vm: LauncherViewModel) {
    val held by vm.held.collectAsState()
    val fmt = SimpleDateFormat("EEE HH:mm", Locale.getDefault())
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 32.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 24.dp)) {
            Text("Held", fontSize = 32.sp, fontWeight = LocalLook.current.clockWeight, modifier = Modifier.weight(1f))
            if (held.isNotEmpty()) Text("clear all", color = Dim, fontSize = 16.sp,
                modifier = Modifier.clickable { vm.clearHeld() }.padding(12.dp))
        }
        if (held.isEmpty()) Text("Nothing held.", color = Faint, fontSize = 18.sp, modifier = Modifier.padding(top = 24.dp))
        LazyColumn(Modifier.fillMaxSize()) {
            items(held, key = { it.key + it.time }) { n ->
                Column(Modifier.fillMaxWidth().clickable { vm.requestOpen(n.pkg) }.padding(vertical = 12.dp)) {
                    Text("${vm.label(n.pkg)} · ${fmt.format(Date(n.time))}", color = Faint, fontSize = 13.sp)
                    if (n.title.isNotBlank()) Text(n.title, fontSize = 18.sp)
                    if (n.text.isNotBlank()) Text(n.text, color = Dim, fontSize = 15.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
