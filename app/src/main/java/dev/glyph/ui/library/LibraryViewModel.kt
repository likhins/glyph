package dev.glyph.ui.library

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.glyph.data.DataStoreSheetStore
import dev.glyph.data.persistedState
import dev.glyph.domain.export.MarkdownExport
import dev.glyph.ui.frame.decodeFrame
import dev.glyph.ui.ratio.decodeRatio
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class SheetKind { RATIO, FRAME }

data class SavedSheet(val id: String, val name: String, val kind: SheetKind, val data: String) {
    fun markdown(): String = when (kind) {
        SheetKind.RATIO -> decodeRatio(JSONObject(data)).let {
            MarkdownExport.ratio(name, it.sheet, it.names)
        }
        SheetKind.FRAME -> decodeFrame(JSONObject(data)).let {
            MarkdownExport.frame(name, it.width, it.ratioW, it.ratioH)
        }
    }
}

data class LibraryUiState(val sheets: List<SavedSheet> = emptyList())

private fun encode(state: LibraryUiState): JSONObject {
    val array = JSONArray()
    state.sheets.forEach {
        array.put(
            JSONObject().put("id", it.id).put("name", it.name)
                .put("kind", it.kind.name).put("data", it.data),
        )
    }
    return JSONObject().put("sheets", array)
}

private fun decode(json: JSONObject): LibraryUiState {
    val array = json.getJSONArray("sheets")
    return LibraryUiState(
        List(array.length()) { i ->
            val o = array.getJSONObject(i)
            SavedSheet(
                o.getString("id"), o.getString("name"),
                SheetKind.valueOf(o.getString("kind")), o.getString("data"),
            )
        },
    )
}

class LibraryViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = viewModelScope.persistedState(
        DataStoreSheetStore(app), "library", LibraryUiState(), ::encode, ::decode,
    )
    val state = _state.asStateFlow()

    /** Saving under an existing name of the same kind overwrites it. */
    fun save(name: String, kind: SheetKind, data: String) = _state.update { s ->
        val old = s.sheets.find { it.kind == kind && it.name == name }
        val sheet = SavedSheet(old?.id ?: UUID.randomUUID().toString(), name, kind, data)
        LibraryUiState(
            if (old == null) s.sheets + sheet else s.sheets.map { if (it.id == old.id) sheet else it },
        )
    }

    fun delete(id: String) = _state.update { s -> LibraryUiState(s.sheets.filterNot { it.id == id }) }
}
