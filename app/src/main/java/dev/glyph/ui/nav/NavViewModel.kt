package dev.glyph.ui.nav

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class GlyphMode(val title: String) { RATIO("Ratio"), FRAME("Frame"), CALIPER("Caliper") }

data class NavUiState(val mode: GlyphMode = GlyphMode.RATIO)

class NavViewModel : ViewModel() {
    private val _state = MutableStateFlow(NavUiState())
    val state: StateFlow<NavUiState> = _state.asStateFlow()

    fun select(mode: GlyphMode) = _state.update { it.copy(mode = mode) }
}
