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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import dev.local.still.ui.Look
import dev.local.still.ui.Looks
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
            val settings by vm.settings.collectAsState()
            val look = Looks.getValue(settings.theme)
            LaunchedEffect(look) { applyWindowColors(look) }
            StillTheme(look) {
                run {
                    Box(Modifier.fillMaxSize().background(look.bg)) {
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

    @Suppress("DEPRECATION")
    private fun applyWindowColors(look: Look) {
        val argb = look.bg.toArgb()
        window.decorView.setBackgroundColor(argb)
        window.statusBarColor = argb
        window.navigationBarColor = argb
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = look.light
            isAppearanceLightNavigationBars = look.light
        }
    }

    override fun onResume() { super.onResume(); resumeTick++ }

    /** Home button pressed while we're already on top. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) vm.screen = Screen.Home
    }
}
