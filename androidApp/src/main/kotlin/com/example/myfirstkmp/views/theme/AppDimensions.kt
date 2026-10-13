package com.example.myfirstkmp.views.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

object AppDimensions {
    val paddingNano = 2.dp
    val paddingMicro = 4.dp
    val paddingExtraSmall = 4.dp
    val paddingSmall = 8.dp
    val paddingMedium = 12.dp
    val paddingLarge = 16.dp

    val borderThin = 1.dp
    val borderMedium = 2.dp

    val cornerRadiusLarge = 16.dp
    val elevationDefault = 4.dp

    val spacerHeight = 8.dp
    val progressIndicatorSize = 24.dp
}

val LocalAppDimensions = staticCompositionLocalOf { AppDimensions }