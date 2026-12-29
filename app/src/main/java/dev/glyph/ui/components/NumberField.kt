package dev.glyph.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.KeyboardType
import dev.glyph.ui.theme.GlyphTheme
import java.math.BigDecimal
import java.math.RoundingMode

fun plain(value: Double): String = BigDecimal.valueOf(value)
    .setScale(4, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()

/** Keeps what is being typed while focused; turns red when out of range. */
@Composable
fun NumberField(
    label: String,
    value: Double,
    onValue: (Double) -> Unit,
    range: ClosedFloatingPointRange<Double>,
    modifier: Modifier = Modifier,
) {
    var draft by remember { mutableStateOf<String?>(null) }
    fun parse(s: String) = s.replace(',', '.').toDoubleOrNull()?.takeIf { it in range }
    val red = GlyphTheme.colors.accentLock
    MaterialTheme(colorScheme = MaterialTheme.colorScheme.copy(error = red)) {
        OutlinedTextField(
            value = draft ?: plain(value),
            onValueChange = { draft = it; parse(it)?.let(onValue) },
            label = { Text(label) },
            isError = draft?.let { parse(it) == null } ?: false,
            singleLine = true,
            textStyle = GlyphTheme.type.value,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = OutlinedTextFieldDefaults.colors(),
            modifier = modifier.onFocusChanged { if (!it.isFocused) draft = null },
        )
    }
}
