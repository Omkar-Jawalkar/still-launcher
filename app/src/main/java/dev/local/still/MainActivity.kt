package dev.local.still

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.local.still.ui.AppListScreen
import dev.local.still.ui.GateScreen
import dev.local.still.ui.HeldScreen
import dev.local.still.ui.HomeScreen
import dev.local.still.ui.LauncherViewModel
import dev.local.still.ui.Screen
import dev.local.still.ui.SettingsScreen
import dev.local.still.ui.StillTheme

class MainActivity : ComponentActivity() {
    private val vm: LauncherViewModel by viewModels()
    private var resumeTick by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StillTheme {
                CompositionLocalProvider(LocalContentColor provides Color.White) {
                    Box(Modifier.fillMaxSize().background(Color.Black)) {
                        // Back always returns to Home; on Home it does nothing (we are the launcher).
                        BackHandler { vm.screen = Screen.Home }
                        when (val s = vm.screen) {
                            Screen.Home -> HomeScreen(vm)
                            Screen.Apps -> AppListScreen(vm)
                            Screen.Settings -> SettingsScreen(vm, resumeTick)
                            Screen.Held -> HeldScreen(vm)
                            is Screen.Gate -> GateScreen(vm, s) {
                                startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() { super.onResume(); resumeTick++ }

    /** Home button pressed while we're already on top. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) vm.screen = Screen.Home
    }
}
