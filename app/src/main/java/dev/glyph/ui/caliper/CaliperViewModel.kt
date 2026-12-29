package dev.glyph.ui.caliper

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.glyph.data.DataStoreSheetStore
import dev.glyph.data.persistedState
import dev.glyph.domain.caliper.UnitPair
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONObject

const val MAX_A = 1_000_000.0

data class CaliperUiState(
    val pair: UnitPair = UnitPair.LENGTH,
    val a: Double = 25.4,
    val custom: Double = 2.0,
) {
    val factor: Double get() = if (pair == UnitPair.CUSTOM) custom else pair.factor
}

class CaliperViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = viewModelScope.persistedState(
        DataStoreSheetStore(app), "caliper", CaliperUiState(),
        { JSONObject().put("pair", it.pair.name).put("a", it.a).put("k", it.custom) },
        { CaliperUiState(UnitPair.valueOf(it.getString("pair")), it.getDouble("a"), it.getDouble("k")) },
    )
    val state = _state.asStateFlow()

    fun setPair(pair: UnitPair) = _state.update { it.copy(pair = pair) }
    fun setA(a: Double) = _state.update { it.copy(a = a.coerceIn(0.0, MAX_A)) }
    fun setCustom(k: Double) = _state.update { it.copy(custom = k) }
    fun scrub(delta: Double) = _state.update { it.copy(a = (it.a + delta).coerceIn(0.0, MAX_A)) }
}
