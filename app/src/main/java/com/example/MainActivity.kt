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
import com.example.ui.theme.VTSolarTheme
import com.example.webview.flushPersistentCookies

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val initialTheme = SolarPreferencesRepository(this).getSavedThemeMode()
        applySystemBarAppearance(isLightShell = initialTheme.isLightShell)

        setContent {
            val monitorViewModel: MonitorViewModel = viewModel()
            val uiState by monitorViewModel.uiState.collectAsStateWithLifecycle()

            SideEffect {
                applySystemBarAppearance(isLightShell = uiState.themeMode.isLightShell)
            }

            VTSolarTheme(themeMode = uiState.themeMode) {
                SolarMonitorScreen(
                    viewModel = monitorViewModel,
                    onExitApp = { finish() },
                )
            }
        }
    }

    private fun applySystemBarAppearance(isLightShell: Boolean) {
        if (isLightShell) {
            val lightGrayArgb = Color.parseColor("#E0E5EC")
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.light(lightGrayArgb, lightGrayArgb),
                navigationBarStyle = SystemBarStyle.light(lightGrayArgb, lightGrayArgb),
            )
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = true
                isAppearanceLightNavigationBars = true
            }
        } else {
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

    override fun onStop() {
        super.onStop()
        flushPersistentCookies()
    }
}
