package dev.glyph.ui.frame

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.glyph.haptics.HapticEngine
import dev.glyph.ui.components.Chip
import dev.glyph.ui.components.NumberField
import dev.glyph.ui.theme.GlyphTheme

private val presets = listOf(
    Triple("4:5", 4.0, 5.0), Triple("16:9", 16.0, 9.0), Triple("9:16", 9.0, 16.0),
    Triple("A4", 210.0, 297.0), Triple("21:9", 21.0, 9.0),
)

@Composable
fun FrameScreen(haptics: HapticEngine, modifier: Modifier = Modifier, vm: FrameViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    Column(modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FrameCanvas(state.ratioW, state.ratioH, Modifier.fillMaxWidth().weight(1f))
        Text(
            presets.first { it.second == state.ratioW && it.third == state.ratioH }.first,
            style = GlyphTheme.type.numeral, color = GlyphTheme.colors.onBackground,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField("Width", state.width, vm::setWidth, 1.0..100_000.0, Modifier.weight(1f))
            NumberField("Height", state.height, vm::setHeight, 1.0..100_000.0, Modifier.weight(1f))
        }
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            presets.forEach { (name, w, h) ->
                Chip(name, w == state.ratioW && h == state.ratioH) {
                    focus.clearFocus()
                    haptics.tick()
                    vm.preset(w, h)
                }
            }
        }
    }
}
