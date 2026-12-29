package dev.glyph.ui.ratio

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.glyph.data.DataStoreSheetStore
import dev.glyph.data.persistedState
import dev.glyph.domain.ratio.*
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONObject
import java.util.UUID

data class RatioUiState(
    val sheet: RatioSheet,
    val names: Map<String, String>,
    val selectedId: String? = null,
) {
    val selected: RatioItem? get() = sheet.items.find { it.id == selectedId }

    val scale: Double
        get() {
            val ref = sheet.items.find { it.id == sheet.anchorId && it.base > 0.0 }
                ?: sheet.items.firstOrNull { it.base > 0.0 }
            return ref?.let { it.value / it.base } ?: 1.0
        }
}

/** Shown only on first launch; an emptied sheet stays empty. */
private fun sample() = RatioUiState(
    sheet = RatioSheet(
        listOf(
            RatioItem("flour", 500.0, step = 1.0),
            RatioItem("water", 350.0, step = 1.0),
            RatioItem("salt", 10.0, step = 0.1),
        ),
    ),
    names = mapOf("flour" to "Flour", "water" to "Water", "salt" to "Salt"),
    selectedId = "flour",
)

class RatioViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = viewModelScope.persistedState(
        DataStoreSheetStore(app), "ratio", sample(), ::encodeRatio, ::decodeRatio,
    )
    val state = _state.asStateFlow()

    fun load(data: String) {
        runCatching { decodeRatio(JSONObject(data)) }.onSuccess { _state.value = it }
    }

    fun select(id: String) = _state.update { it.copy(selectedId = id) }

    fun setValue(id: String, value: Double) =
        _state.update { it.copy(sheet = RatioSolver.edit(it.sheet, id, value).sheet) }

    fun toggleLock(id: String) =
        _state.update { it.copy(sheet = RatioSolver.toggleLock(it.sheet, id)) }

    fun reset() = _state.update { it.copy(sheet = RatioSolver.reset(it.sheet)) }

    fun add(name: String, amount: Double) {
        val id = UUID.randomUUID().toString()
        _state.update {
            it.copy(sheet = it.sheet.add(id, amount), names = it.names + (id to name), selectedId = id)
        }
    }

    /** [amount] is null when the number was left unchanged, so a rename never rescales. */
    fun save(id: String, name: String, amount: Double?) {
        _state.update { it.copy(names = it.names + (id to name)) }
        if (amount == null) return
        setValue(id, amount)
        _state.update { s ->
            val items = s.sheet.items.map {
                if (it.id == id) it.copy(step = stepFor(amount)) else it
            }
            s.copy(sheet = s.sheet.copy(items = items))
        }
    }

    fun remove(id: String) = _state.update {
        val sheet = it.sheet.remove(id)
        val selected = if (it.selectedId == id) sheet.items.firstOrNull()?.id else it.selectedId
        it.copy(sheet = sheet, names = it.names - id, selectedId = selected)
    }
}
