package dev.glyph.ui.ratio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.glyph.domain.ratio.RatioItem
import dev.glyph.domain.ratio.RatioSolver
import dev.glyph.haptics.HapticEngine
import dev.glyph.ui.components.LockBadge
import dev.glyph.ui.theme.GlyphTheme

/** Tap selects for the ruler; long-press opens the editor. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ItemRow(
    item: RatioItem,
    name: String,
    selected: Boolean,
    locked: Boolean,
    haptics: HapticEngine,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onToggleLock: () -> Unit,
) {
    val colors = GlyphTheme.colors
    val type = GlyphTheme.type
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) colors.surfaceVariant else colors.surface)
            .border(1.dp, if (selected) colors.onBackground else colors.outline, shape)
            .combinedClickable(onClick = onSelect, onLongClick = onEdit, onLongClickLabel = "Edit")
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(name, style = type.body, color = colors.onBackground, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
            RatioSolver.deltaPercent(item)?.let {
                Text(formatDelta(it), style = type.microLabel, color = colors.onSurfaceVariant)
            }
        }
        Text(formatAmount(item), style = type.numeral, color = colors.onBackground, maxLines = 1)
        LockBadge(locked, onToggleLock, haptics)
    }
}
