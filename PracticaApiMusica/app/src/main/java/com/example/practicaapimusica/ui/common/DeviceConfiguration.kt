package com.example.practicaapimusica.ui.common

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass

enum class DeviceConfiguration {
    MOBILE_PORTRAIT,
    MOBILE_LANDSCAPE,
    TABLET_PORTRAIT,
    TABLET_LANDSCAPE,
    DESKTOP;

    companion object {
        fun fromWindowSizeClass(windowSizeClass: WindowSizeClass): DeviceConfiguration {
            val isWidthMediumOrMore = windowSizeClass.isWidthAtLeastBreakpoint(
                WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND
            )
            val isWidthExpandedOrMore = windowSizeClass.isWidthAtLeastBreakpoint(
                WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND
            )
            val isHeightMediumOrMore = windowSizeClass.isHeightAtLeastBreakpoint(
                WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND
            )
            val isHeightExpandedOrMore = windowSizeClass.isHeightAtLeastBreakpoint(
                WindowSizeClass.HEIGHT_DP_EXPANDED_LOWER_BOUND
            )
            return when {
                !isWidthMediumOrMore -> MOBILE_PORTRAIT
                !isHeightMediumOrMore -> MOBILE_LANDSCAPE
                !isWidthExpandedOrMore && isHeightExpandedOrMore -> TABLET_PORTRAIT
                isWidthExpandedOrMore && !isHeightExpandedOrMore -> TABLET_LANDSCAPE
                else -> DESKTOP
            }
        }
    }
}

@Composable
fun currentDeviceConfiguration(): DeviceConfiguration {
    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    return DeviceConfiguration.fromWindowSizeClass(windowSizeClass)
}