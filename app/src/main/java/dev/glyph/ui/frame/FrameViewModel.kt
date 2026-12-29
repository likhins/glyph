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

class FrameViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = viewModelScope.persistedState(
        DataStoreSheetStore(app), "frame", FrameUiState(),
        { JSONObject().put("w", it.width).put("rw", it.ratioW).put("rh", it.ratioH) },
        { FrameUiState(it.getDouble("w"), it.getDouble("rw"), it.getDouble("rh")) },
    )
    val state = _state.asStateFlow()

    fun setWidth(w: Double) = _state.update { it.copy(width = w) }

    fun setHeight(h: Double) = _state.update { it.copy(width = h * it.ratioW / it.ratioH) }

    fun preset(w: Double, h: Double) = _state.update { it.copy(ratioW = w, ratioH = h) }
}
