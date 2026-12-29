package dev.glyph.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
    val tint = if (locked) colors.accentLock else colors.onSurfaceVariant
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .toggleable(value = locked, role = Role.Switch) {
                haptics.lockToggle()
                onToggle()
            }
            .semantics { contentDescription = "Lock as anchor" }
            .border(1.dp, if (locked) colors.accentLock else colors.outline, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(18.dp)) {
            val w = size.width
            val line = Stroke(1.5.dp.toPx())
            // Shackle: closed when locked, raised when open.
            val lift = if (locked) 0f else -w * 0.12f
            drawArc(
                tint, 180f, 180f, false,
                topLeft = Offset(w * 0.28f, w * 0.14f + lift),
                size = Size(w * 0.44f, w * 0.44f), style = line,
            )
            val legTop = w * 0.36f + lift
            drawLine(tint, Offset(w * 0.28f, legTop), Offset(w * 0.28f, w * 0.48f), line.width)
            if (locked) {
                drawLine(tint, Offset(w * 0.72f, legTop), Offset(w * 0.72f, w * 0.48f), line.width)
            }
            drawRoundRect(
                tint,
                topLeft = Offset(w * 0.14f, w * 0.48f),
                size = Size(w * 0.72f, w * 0.48f),
                cornerRadius = CornerRadius(2.dp.toPx()),
                style = line,
            )
        }
    }
}
