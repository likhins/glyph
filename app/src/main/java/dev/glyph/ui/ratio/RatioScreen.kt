package dev.glyph.ui.ratio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.glyph.domain.ratio.RatioSolver
import dev.glyph.haptics.HapticEngine
import dev.glyph.ui.components.HairlineCard
import dev.glyph.ui.components.VernierRuler
import dev.glyph.ui.theme.GlyphTheme

@Composable
fun RatioScreen(haptics: HapticEngine, modifier: Modifier = Modifier, vm: RatioViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var editingId by remember { mutableStateOf<String?>(null) }
    var adding by remember { mutableStateOf(false) }
    val colors = GlyphTheme.colors
    val type = GlyphTheme.type

    Column(modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(onClick = { adding = true }) { Text("Add item", style = type.label) }
            OutlinedButton(onClick = { haptics.tick(); vm.reset() }) {
                Text("${formatScale(state.scale)}  RESET", style = type.microLabel)
            }
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.sheet.items.isEmpty()) {
                item {
                    Text("No items yet.", style = type.emptyState, color = colors.onSurfaceVariant)
                }
            }
            items(state.sheet.items, key = { it.id }) { item ->
                ItemRow(
                    item = item,
                    name = state.names[item.id].orEmpty(),
                    selected = item.id == state.selectedId,
                    locked = item.id == state.sheet.anchorId,
                    haptics = haptics,
                    onSelect = { vm.select(item.id) },
                    onEdit = { editingId = item.id },
                    onToggleLock = { vm.toggleLock(item.id) },
                )
            }
        }
        state.selected?.let { item ->
            HairlineCard(Modifier.padding(bottom = 8.dp)) {
                Text(
                    "${state.names[item.id].orEmpty()} · hold a row to edit",
                    style = type.label, color = colors.onSurfaceVariant, maxLines = 1,
                )
                // A new ruler per item, so a fling never carries over to another one.
                key(item.id) {
                    VernierRuler(
                        value = RatioSolver.roundToStep(item.value, item.step),
                        onValueChange = { vm.setValue(item.id, it) },
                        haptics = haptics,
                        step = item.step,
                        range = 0.0..RatioSolver.MAX_VALUE,
                        enabled = item.id != state.sheet.anchorId,
                    )
                }
            }
        }
    }

    if (adding) {
        ItemSheet(
            title = "New item", initialName = "", initialAmount = "", amountLocked = false,
            onSave = { name, amount -> amount?.let { vm.add(name, it) }; adding = false },
            onRemove = null,
            onDismiss = { adding = false },
        )
    }
    state.sheet.items.find { it.id == editingId }?.let { item ->
        ItemSheet(
            title = "Edit item",
            initialName = state.names[item.id].orEmpty(),
            initialAmount = formatAmount(item),
            amountLocked = item.id == state.sheet.anchorId,
            onSave = { name, amount -> vm.save(item.id, name, amount); editingId = null },
            onRemove = { vm.remove(item.id); editingId = null },
            onDismiss = { editingId = null },
        )
    }
}
