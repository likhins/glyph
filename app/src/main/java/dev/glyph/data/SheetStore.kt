package dev.glyph.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore("glyph")

interface SheetStore {
    fun load(key: String): String?
    suspend fun save(key: String, value: String)
}

class DataStoreSheetStore(private val context: Context) : SheetStore {
    // One small read at startup; blocking avoids a flash of default values.
    override fun load(key: String): String? = runCatching {
        runBlocking { context.dataStore.data.first()[stringPreferencesKey(key)] }
    }.getOrNull()

    override suspend fun save(key: String, value: String) {
        runCatching { context.dataStore.edit { it[stringPreferencesKey(key)] = value } }
    }
}

/** Returns a state flow restored from [key] that saves itself on every change. */
fun <S> CoroutineScope.persistedState(
    store: SheetStore,
    key: String,
    default: S,
    encode: (S) -> JSONObject,
    decode: (JSONObject) -> S,
): MutableStateFlow<S> {
    val saved = store.load(key)?.let { runCatching { decode(JSONObject(it)) }.getOrNull() }
    val state = MutableStateFlow(saved ?: default)
    launch {
        state.drop(1).conflate().collect { store.save(key, encode(it).toString()) }
    }
    return state
}
