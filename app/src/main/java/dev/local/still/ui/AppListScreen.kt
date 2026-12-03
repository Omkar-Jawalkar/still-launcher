package dev.local.still.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.local.still.domain.AppEntry
import dev.local.still.domain.AppFilter

@Composable
fun AppListScreen(vm: LauncherViewModel) {
    val apps by vm.apps.collectAsState()
    val s by vm.settings.collectAsState()
    var query by remember { mutableStateOf("") }
    var menuFor by remember { mutableStateOf<String?>(null) }
    var limitFor by remember { mutableStateOf<AppEntry?>(null) }
    val focus = remember { FocusRequester() }
    val look = LocalLook.current
    val shown = remember(apps, query, s.hidden) { AppFilter.filter(apps, query, s.hidden) }
    LaunchedEffect(Unit) { focus.requestFocus() }

    Column(Modifier.fillMaxSize().systemBarsPadding().imePadding().padding(horizontal = 32.dp)) {
        Box(Modifier.padding(top = 24.dp, bottom = 12.dp)) {
            if (query.isEmpty()) Text(look.searchHint, color = Faint, fontSize = 24.sp, fontWeight = look.bodyWeight)
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = TextStyle(color = Ink, fontSize = 24.sp, fontWeight = look.bodyWeight, fontFamily = look.font, letterSpacing = look.letterSpacing),
                cursorBrush = SolidColor(Ink),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { shown.firstOrNull()?.let { vm.requestOpen(it.packageName) } }),
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
            )
        }
        LazyColumn(Modifier.fillMaxSize()) {
            items(shown, key = { it.packageName }) { app ->
                Box {
                    val tags = buildList {
                        if (app.packageName in s.hidden) add("hidden")
                        s.limits[app.packageName]?.let { add("${it}m/day") }
                    }
                    TextItem(
                        look.label(app.label) + if (tags.isEmpty()) "" else "  · " + tags.joinToString(" · "),
                        size = 22.sp,
                        color = if (app.packageName in s.hidden) Dim else Ink,
                        onLongClick = { menuFor = app.packageName },
                    ) { vm.requestOpen(app.packageName) }
                    DropdownMenu(expanded = menuFor == app.packageName, onDismissRequest = { menuFor = null }) {
                        val p = app.packageName
                        fun item(t: String, a: () -> Unit) =
                            @Composable { DropdownMenuItem(text = { Text(t) }, onClick = { menuFor = null; a() }) }
                        item(if (p in s.favorites) "Remove from home" else "Add to home") { vm.edit { toggleFavorite(p) } }()
                        item(if (p in s.hidden) "Unhide" else "Hide") { vm.edit { toggleHidden(p) } }()
                        item(s.limits[p]?.let { "Daily limit: $it min" } ?: "Set daily limit") { limitFor = app }()
                        item(if (p in s.allowlist) "Block notifications" else "Allow notifications") { vm.edit { toggleAllowed(p) } }()
                        item("App info") { vm.openAppInfo(p) }()
                    }
                }
            }
        }
    }

    limitFor?.let { app -> LimitDialog(app.label, s.limits[app.packageName], { limitFor = null }) { m ->
        vm.edit { setLimit(app.packageName, m) }; limitFor = null
    } }
}

@Composable
fun LimitDialog(label: String, current: Int?, onDismiss: () -> Unit, onPick: (Int?) -> Unit) = AlertDialog(
    onDismissRequest = onDismiss,
    confirmButton = {},
    title = { Text("$label — daily limit") },
    text = {
        Column {
            listOf(null, 5, 15, 30, 60, 90).forEach { m ->
                TextItem((m?.let { "$it minutes" } ?: "No limit") + if (m == current) "  ✓" else "", size = 18.sp) { onPick(m) }
            }
        }
    },
)
