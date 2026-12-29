package dev.glyph.ui.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.glyph.ui.theme.GlyphTheme

@Composable
fun ModePills(selected: GlyphMode, onSelect: (GlyphMode) -> Unit, modifier: Modifier = Modifier) {
    val colors = GlyphTheme.colors
    Row(
        modifier = modifier.fillMaxWidth().padding(16.dp, 8.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GlyphMode.entries.forEach { mode ->
            val active = mode == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .background(if (active) colors.onBackground else colors.surface)
                    .border(1.dp, if (active) colors.onBackground else colors.outline, CircleShape)
                    .selectable(selected = active, role = Role.Tab) { onSelect(mode) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = mode.name,
                    style = GlyphTheme.type.microLabel,
                    color = if (active) colors.background else colors.onSurfaceVariant,
                )
            }
        }
    }
}
