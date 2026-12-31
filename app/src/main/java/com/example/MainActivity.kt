package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.SolarPreferencesRepository
import com.example.ui.MonitorViewModel
import com.example.ui.SolarMonitorScreen
import com.example.ui.theme.SolarThemeMode
import com.example.ui.theme.VTSolarTheme
import com.example.webview.flushPersistentCookies
import java.io.File

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Remove stale/unsigned Chromium variations seed files before WebView initializes
        // (strictly preserves Default/Cookies & Local Storage for persistent portal login).
        clearInvalidWebViewVariationsSeed()

        val initialTheme = SolarPreferencesRepository(this).getSavedThemeMode()
        applySystemBarAppearance(themeMode = initialTheme)

        setContent {
            val monitorViewModel: MonitorViewModel = viewModel()
            val uiState by monitorViewModel.uiState.collectAsStateWithLifecycle()

            SideEffect {
                applySystemBarAppearance(themeMode = uiState.themeMode)
            }

            VTSolarTheme(themeMode = uiState.themeMode) {
                SolarMonitorScreen(
                    viewModel = monitorViewModel,
                    onExitApp = { finish() },
                )
            }
        }
    }

    private fun applySystemBarAppearance(themeMode: SolarThemeMode) {
        when (themeMode) {
            SolarThemeMode.ICE_SKY_BLUE_3D -> {
                val iceSkyArgb = Color.parseColor("#EBF8FF")
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.light(iceSkyArgb, iceSkyArgb),
                    navigationBarStyle = SystemBarStyle.light(iceSkyArgb, iceSkyArgb),
                )
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = true
                    isAppearanceLightNavigationBars = true
                }
            }
            SolarThemeMode.LIGHT_NEUMORPHISM -> {
                val lightGrayArgb = Color.parseColor("#E0E5EC")
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.light(lightGrayArgb, lightGrayArgb),
                    navigationBarStyle = SystemBarStyle.light(lightGrayArgb, lightGrayArgb),
                )
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = true
                    isAppearanceLightNavigationBars = true
                }
            }
            SolarThemeMode.ASH_GRAY_3D, SolarThemeMode.ORIGINAL_WEB -> {
                val ashGrayArgb = Color.parseColor("#32363D")
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(ashGrayArgb),
                    navigationBarStyle = SystemBarStyle.dark(ashGrayArgb),
                )
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        flushPersistentCookies()
    }

    private fun clearInvalidWebViewVariationsSeed() {
        runCatching {
            val webViewDir = getDir("webview", MODE_PRIVATE)
            listOf("variations_seed", "variations_seed_new").forEach { fileName ->
                val seedFile = File(webViewDir, fileName)
                if (seedFile.exists() && seedFile.isFile) {
                    seedFile.delete()
                }
            }
        }
    }
}
