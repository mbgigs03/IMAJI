package com.learn.imajireborn.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ImajiLightColors = lightColorScheme(
    primary = VividOrange,
    onPrimary = Ink,

    secondary = BlueprintBlue,
    onSecondary = BoneWhite,

    background = BoneWhite,
    onBackground = Ink,

    surface = SurfaceCream,
    onSurface = Ink,

    surfaceVariant = SoftBlue,
    onSurfaceVariant = BlueprintBlue,

    outline = OutlineCream,

    error = ErrorRed,
    onError = BoneWhite
)

@Composable
fun ImajiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ImajiLightColors,
        typography = ImajiTypography,
        shapes = ImajiShapes,
        content = content
    )
}