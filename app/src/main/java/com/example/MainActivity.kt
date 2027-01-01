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
import com.example.ai.SolarSystemPage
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
        applySystemBarAppearance(
            themeMode = initialTheme,
            activeSystemPage = SolarSystemPage.MANH_QUAN,
        )

        setContent {
            val monitorViewModel: MonitorViewModel = viewModel()
            val uiState by monitorViewModel.uiState.collectAsStateWithLifecycle()

            SideEffect {
                applySystemBarAppearance(
                    themeMode = uiState.themeMode,
                    activeSystemPage = uiState.activeSystemPage,
                )
            }

            VTSolarTheme(themeMode = uiState.themeMode) {
                SolarMonitorScreen(
                    viewModel = monitorViewModel,
                    onExitApp = { finish() },
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun applySystemBarAppearance(
        themeMode: SolarThemeMode,
        activeSystemPage: SolarSystemPage,
    ) {
        val statusBarArgb: Int
        val navBarArgb: Int
        val useLightBars: Boolean

        if (activeSystemPage == SolarSystemPage.SOLAR_IOT) {
            statusBarArgb = Color.parseColor("#0B132B")
            navBarArgb = Color.parseColor("#0B132B")
            useLightBars = false
        } else {
            when (themeMode) {
                SolarThemeMode.ICE_SKY_BLUE_3D -> {
                    statusBarArgb = Color.parseColor("#EBF8FF")
                    navBarArgb = Color.parseColor("#A5DFFF")
                    useLightBars = true
                }
                SolarThemeMode.LIGHT_NEUMORPHISM -> {
                    statusBarArgb = Color.parseColor("#E0E5EC")
                    navBarArgb = Color.parseColor("#E0E5EC")
                    useLightBars = true
                }
                SolarThemeMode.ASH_GRAY_3D, SolarThemeMode.ORIGINAL_WEB -> {
                    statusBarArgb = Color.parseColor("#32363D")
                    navBarArgb = Color.parseColor("#32363D")
                    useLightBars = false
                }
            }
        }

        if (useLightBars) {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.light(statusBarArgb, statusBarArgb),
                navigationBarStyle = SystemBarStyle.light(navBarArgb, navBarArgb),
            )
        } else {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(statusBarArgb),
                navigationBarStyle = SystemBarStyle.dark(navBarArgb),
            )
        }

        window.statusBarColor = statusBarArgb
        window.navigationBarColor = navBarArgb
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = useLightBars
            isAppearanceLightNavigationBars = useLightBars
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
