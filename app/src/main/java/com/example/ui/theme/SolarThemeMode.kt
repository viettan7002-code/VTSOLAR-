package com.example.ui.theme

/**
 * Three user-selectable visual themes synchronized across both the native Android app shell
 * and the embedded Mạnh Quân Solar WebView (v2.3).
 */
enum class SolarThemeMode(val storageKey: String) {
    /** Borderless High-Elevation Light Gray Neumorphism (#E0E5EC) — Default. */
    LIGHT_NEUMORPHISM("light_neumorphism"),

    /** Borderless Deep 3D Ash Gray Neumorphism (#32363D) for comfortable night viewing. */
    ASH_GRAY_3D("ash_gray_3d"),

    /** Original Mạnh Quân Solar web styling (CSS injection disabled, original inverter images kept). */
    ORIGINAL_WEB("original_web"),
    ;

    val isLightShell: Boolean
        get() = this == LIGHT_NEUMORPHISM

    companion object {
        fun fromStorageKey(raw: String?): SolarThemeMode {
            return when (raw) {
                LIGHT_NEUMORPHISM.storageKey -> LIGHT_NEUMORPHISM
                ASH_GRAY_3D.storageKey, "dark_orange_gray" -> ASH_GRAY_3D
                ORIGINAL_WEB.storageKey -> ORIGINAL_WEB
                else -> LIGHT_NEUMORPHISM
            }
        }
    }
}
