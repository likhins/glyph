package dev.glyph.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.glyph.R

val GeistSerif = FontFamily(Font(R.font.geist_serif_regular, FontWeight.Normal))

val GeistSans = FontFamily(
    Font(R.font.geist_sans_regular, FontWeight.Normal),
    Font(R.font.geist_sans_medium, FontWeight.Medium),
)

val GeistMono = FontFamily(
    Font(R.font.geist_mono_regular, FontWeight.Normal),
    Font(R.font.geist_mono_medium, FontWeight.Medium),
    Font(R.font.geist_mono_semibold, FontWeight.SemiBold),
)

private fun serif(size: Int) =
    TextStyle(fontFamily = GeistSerif, fontWeight = FontWeight.Normal, fontSize = size.sp)

private fun sans(size: Int, weight: FontWeight) =
    TextStyle(fontFamily = GeistSans, fontWeight = weight, fontSize = size.sp)

private fun mono(size: Int, weight: FontWeight, tracking: Float = 0f) = TextStyle(
    fontFamily = GeistMono,
    fontWeight = weight,
    fontSize = size.sp,
    letterSpacing = tracking.sp,
    fontFeatureSettings = "tnum",
)

@Immutable
data class GlyphType(
    val modeHeader: TextStyle = serif(28),
    val sheetTitle: TextStyle = serif(20),
    val emptyState: TextStyle = serif(16),
    val body: TextStyle = sans(14, FontWeight.Normal),
    val label: TextStyle = sans(13, FontWeight.Medium),
    val numeral: TextStyle = mono(32, FontWeight.SemiBold),
    val value: TextStyle = mono(16, FontWeight.Normal),
    val microLabel: TextStyle = mono(11, FontWeight.Medium, tracking = 1.2f),
)
