package dev.glyph.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalGlyphColors = staticCompositionLocalOf { LightGlyphColors }
private val LocalGlyphType = staticCompositionLocalOf { GlyphType() }

object GlyphTheme {
    val colors: GlyphColors
        @Composable get() = LocalGlyphColors.current
    val type: GlyphType
        @Composable get() = LocalGlyphType.current
}

@Composable
fun GlyphTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val c = if (dark) DarkGlyphColors else LightGlyphColors
    val type = GlyphType()
    val base = if (dark) darkColorScheme() else lightColorScheme()
    // Primary stays monochrome; red is reserved for lock/clamp states.
    val scheme = base.copy(
        primary = c.onBackground,
        onPrimary = c.background,
        secondary = c.onSurfaceVariant,
        onSecondary = c.background,
        background = c.background,
        onBackground = c.onBackground,
        surface = c.surface,
        onSurface = c.onBackground,
        surfaceVariant = c.surfaceVariant,
        onSurfaceVariant = c.onSurfaceVariant,
        surfaceTint = c.surface,
        surfaceContainer = c.surface,
        surfaceContainerHigh = c.surfaceVariant,
        outline = c.outline,
        outlineVariant = c.outline,
    )
    val typography = Typography(
        headlineMedium = type.modeHeader,
        titleLarge = type.sheetTitle,
        bodyLarge = type.body,
        bodyMedium = type.body,
        labelLarge = type.label,
        labelSmall = type.microLabel,
    )
    CompositionLocalProvider(LocalGlyphColors provides c, LocalGlyphType provides type) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}
