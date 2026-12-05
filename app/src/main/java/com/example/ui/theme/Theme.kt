package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.model.KabinThemeStyle

val LocalKabinThemeStyle = staticCompositionLocalOf { KabinThemeStyle.OBSIDIAN_HALO }

val KabinShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KabinTheme(
    themeStyle: KabinThemeStyle = KabinThemeStyle.OBSIDIAN_HALO,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val dynamicScheme = dynamicDarkColorScheme(context)
        // Preserve deep OLED obsidian canvas for glare-free night driving on TS10S
        dynamicScheme.copy(
            background = ObsidianHaloColorScheme.background,
            surface = ObsidianHaloColorScheme.surface,
            surfaceContainerLowest = ObsidianHaloColorScheme.surfaceContainerLowest
        )
    } else {
        colorSchemeForStyle(themeStyle)
    }

    CompositionLocalProvider(LocalKabinThemeStyle provides themeStyle) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KabinTypography,
            shapes = KabinShapes,
            content = content
        )
    }
}
