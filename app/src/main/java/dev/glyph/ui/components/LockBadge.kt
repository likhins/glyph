package dev.glyph.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.glyph.haptics.HapticEngine
import dev.glyph.ui.theme.GlyphTheme

@Composable
fun LockBadge(
    locked: Boolean,
    onToggle: () -> Unit,
    haptics: HapticEngine,
    modifier: Modifier = Modifier,
) {
    val colors = GlyphTheme.colors
    Box(
        modifier = modifier
            .sizeIn(minWidth = 88.dp, minHeight = 48.dp)
            .clip(CircleShape)
            .toggleable(value = locked, role = Role.Switch) {
                haptics.lockToggle()
                onToggle()
            }
            .border(1.dp, if (locked) colors.accentLock else colors.outline, CircleShape)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (locked) "LOCKED" else "UNLOCKED",
            style = GlyphTheme.type.microLabel,
            color = if (locked) colors.accentLock else colors.onSurfaceVariant,
        )
    }
}
