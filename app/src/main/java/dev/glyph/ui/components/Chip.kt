package dev.glyph.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.glyph.ui.theme.GlyphTheme

@Composable
fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = GlyphTheme.colors
    Box(
        Modifier.heightIn(min = 48.dp).clip(CircleShape)
            .background(if (selected) colors.onBackground else colors.surface)
            .border(1.dp, colors.outline, CircleShape)
            .selectable(selected = selected, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text, style = GlyphTheme.type.microLabel,
            color = if (selected) colors.background else colors.onSurfaceVariant,
        )
    }
}
