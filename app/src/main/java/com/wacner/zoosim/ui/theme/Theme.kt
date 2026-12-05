package com.wacner.zoosim.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = AgroGreen,
    onPrimary = CleanWhite,
    secondary = EarthBrown,
    onSecondary = CleanWhite,
    error = AlertRed,
    onError = CleanWhite,
    background = FieldGray,
    onBackground = Color(0xFF212121),
    surface = CleanWhite,
    onSurface = Color(0xFF212121)
)

@Composable
fun ZooSimTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = ZooTypography,
        content = content
    )
}
