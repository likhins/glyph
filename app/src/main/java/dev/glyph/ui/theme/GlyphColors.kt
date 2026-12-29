package dev.glyph.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class GlyphColors(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val onBackground: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val accentLock: Color,
)

val LightGlyphColors = GlyphColors(
    background = Color(0xFFF8F8F6),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEFEFED),
    onBackground = Color(0xFF111111),
    onSurfaceVariant = Color(0xFF666664),
    outline = Color(0xFFD8D8D4),
    accentLock = Color(0xFFD92B2B),
)

val DarkGlyphColors = GlyphColors(
    background = Color(0xFF000000),
    surface = Color(0xFF0A0A0A),
    surfaceVariant = Color(0xFF141414),
    onBackground = Color(0xFFF4F4F2),
    onSurfaceVariant = Color(0xFF888885),
    outline = Color(0xFF242424),
    accentLock = Color(0xFFFF3B30),
)
