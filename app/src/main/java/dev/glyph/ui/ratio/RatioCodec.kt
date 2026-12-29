package dev.glyph.ui.ratio

import dev.glyph.domain.ratio.RatioItem
import dev.glyph.domain.ratio.RatioSheet
import org.json.JSONArray
import org.json.JSONObject

fun encodeRatio(s: RatioUiState): JSONObject {
    val items = JSONArray()
    s.sheet.items.forEach {
        items.put(
            JSONObject().put("id", it.id).put("name", s.names[it.id].orEmpty())
                .put("base", it.base).put("value", it.value).put("step", it.step),
        )
    }
    return JSONObject().put("items", items)
        .putOpt("anchor", s.sheet.anchorId).putOpt("selected", s.selectedId)
}

fun decodeRatio(json: JSONObject): RatioUiState {
    val array = json.getJSONArray("items")
    val objects = List(array.length()) { array.getJSONObject(it) }
    val items = objects.map {
        RatioItem(it.getString("id"), it.getDouble("base"), it.getDouble("value"), it.getDouble("step"))
    }
    return RatioUiState(
        sheet = RatioSheet(items, json.optString("anchor").ifEmpty { null }),
        names = objects.associate { it.getString("id") to it.getString("name") },
        selectedId = json.optString("selected").ifEmpty { null },
    )
}
