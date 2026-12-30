package com.example.ui.theme

/**
 * Three user-selectable visual themes synchronized across both the native Android app shell
 * and the embedded Mạnh Quân Solar WebView.
 */
enum class SolarThemeMode(val storageKey: String) {
    /** Classic Cement Gray (#2A2D32) with Energy Orange (#FF6B00) 1.dp border. */
    DARK_ORANGE_GRAY("dark_orange_gray"),

    /** Borderless High-Elevation Light Gray Neumorphism (#E0E5EC). */
    LIGHT_NEUMORPHISM("light_neumorphism"),

    /** Original Mạnh Quân Solar web styling (CSS injection disabled). */
    ORIGINAL_WEB("original_web"),
    ;

    val isLightShell: Boolean
        get() = this == LIGHT_NEUMORPHISM

    companion object {
        fun fromStorageKey(raw: String?): SolarThemeMode {
            return entries.firstOrNull { it.storageKey == raw } ?: DARK_ORANGE_GRAY
        }
    }
}
