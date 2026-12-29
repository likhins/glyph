package dev.glyph.ui.caliper

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.glyph.domain.caliper.UnitPair
import dev.glyph.haptics.HapticEngine
import dev.glyph.ui.components.Chip
import dev.glyph.ui.components.HairlineCard
import dev.glyph.ui.components.NumberField
import kotlin.math.floor

@Composable
fun CaliperScreen(haptics: HapticEngine, modifier: Modifier = Modifier, vm: CaliperViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    val pair = state.pair

    // Haptic detent each time a labelled A tick (every 10 units) is crossed.
    val last = remember { longArrayOf(floor(state.a / 10).toLong()) }
    LaunchedEffect(state.a) {
        val now = floor(state.a / 10).toLong()
        if (now != last[0]) haptics.detent()
        last[0] = now
    }

    Column(
        modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            UnitPair.entries.forEach {
                Chip(it.title, it == pair) { focus.clearFocus(); haptics.tick(); vm.setPair(it) }
            }
        }
        if (pair == UnitPair.CUSTOM) {
            NumberField("1 A = ? B", state.custom, vm::setCustom, 0.001..1000.0, Modifier.fillMaxWidth())
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NumberField(pair.unitA, state.a, vm::setA, 0.0..MAX_A, Modifier.weight(1f))
            NumberField(
                pair.unitB, state.a * state.factor, { vm.setA(it / state.factor) },
                0.0..MAX_A * state.factor, Modifier.weight(1f),
            )
        }
        HairlineCard {
            DualTrack(state.a, state.factor, { focus.clearFocus(); vm.scrub(it) })
        }
    }
}
