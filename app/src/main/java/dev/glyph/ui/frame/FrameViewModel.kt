package dev.glyph.ui.frame

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.glyph.data.DataStoreSheetStore
import dev.glyph.data.persistedState
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONObject

data class FrameUiState(val width: Double = 1920.0, val ratioW: Double = 16.0, val ratioH: Double = 9.0) {
    val height: Double get() = width * ratioH / ratioW
}

fun encodeFrame(s: FrameUiState): JSONObject =
    JSONObject().put("w", s.width).put("rw", s.ratioW).put("rh", s.ratioH)

fun decodeFrame(json: JSONObject) =
    FrameUiState(json.getDouble("w"), json.getDouble("rw"), json.getDouble("rh"))

class FrameViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = viewModelScope.persistedState(
        DataStoreSheetStore(app), "frame", FrameUiState(),
        ::encodeFrame, ::decodeFrame,
    )
    val state = _state.asStateFlow()

    fun load(data: String) {
        runCatching { decodeFrame(JSONObject(data)) }.onSuccess { _state.value = it }
    }

    fun setWidth(w: Double) = _state.update { it.copy(width = w) }

    fun setHeight(h: Double) = _state.update { it.copy(width = h * it.ratioW / it.ratioH) }

    fun preset(w: Double, h: Double) = _state.update { it.copy(ratioW = w, ratioH = h) }
}
