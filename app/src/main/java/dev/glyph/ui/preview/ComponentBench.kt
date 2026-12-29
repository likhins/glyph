package dev.glyph.ui.preview

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.glyph.haptics.HapticEngine
import dev.glyph.ui.components.HairlineCard
import dev.glyph.ui.components.LockBadge
import dev.glyph.ui.components.VernierRuler
import dev.glyph.ui.theme.GlyphTheme

/** Temporary Phase 3 test bench. Delete when the Ratio screen lands in Phase 4. */
@Composable
fun ComponentBench(haptics: HapticEngine, modifier: Modifier = Modifier) {
    var grams by rememberSaveable { mutableDoubleStateOf(500.0) }
    var locked by rememberSaveable { mutableStateOf(false) }
    val colors = GlyphTheme.colors
    val type = GlyphTheme.type

    HairlineCard(modifier) {
        Text("Component bench", style = type.sheetTitle, color = colors.onBackground)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Flour", Modifier.weight(1f), style = type.body, color = colors.onSurfaceVariant)
            LockBadge(locked, { locked = !locked }, haptics)
        }
        Text("${grams.toLong()} g", style = type.numeral, color = colors.onBackground)
        VernierRuler(
            value = grams,
            onValueChange = { grams = it },
            haptics = haptics,
            range = 0.0..2000.0,
            enabled = !locked,
        )
    }
}
