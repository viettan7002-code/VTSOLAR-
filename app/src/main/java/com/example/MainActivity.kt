package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MonitorViewModel
import com.example.ui.SolarMonitorScreen
import com.example.ui.theme.VTSolarTheme
import com.example.webview.flushPersistentCookies

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Cement Gray (#2A2D32) status bar and navigation bar with light system icons
        val cementGrayArgb = Color.parseColor("#2A2D32")
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(cementGrayArgb),
            navigationBarStyle = SystemBarStyle.dark(cementGrayArgb),
        )

        setContent {
            VTSolarTheme {
                val monitorViewModel: MonitorViewModel = viewModel()
                SolarMonitorScreen(
                    viewModel = monitorViewModel,
                    onExitApp = { finish() },
                )
            }
        }
    }

    override fun onStop() {
        super.onStop()
        flushPersistentCookies()
    }
}
