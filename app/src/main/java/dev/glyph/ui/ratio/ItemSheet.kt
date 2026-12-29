package dev.glyph.ui.ratio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.glyph.ui.theme.GlyphTheme

/** Add or edit sheet. [onSave] gets a null amount if it was not changed. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemSheet(
    title: String,
    initialName: String,
    initialAmount: String,
    amountLocked: Boolean,
    onSave: (String, Double?) -> Unit,
    onRemove: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var amount by remember { mutableStateOf(initialAmount) }
    val parsed = amount.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val type = GlyphTheme.type

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = GlyphTheme.colors.surface,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = type.sheetTitle)
            OutlinedTextField(
                value = name, onValueChange = { name = it }, singleLine = true,
                label = { Text("Name") }, textStyle = type.body,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = amount, onValueChange = { amount = it }, singleLine = true,
                enabled = !amountLocked,
                label = { Text(if (amountLocked) "Amount (locked)" else "Amount") },
                textStyle = type.value,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                if (onRemove != null) {
                    TextButton(onClick = onRemove) { Text("Remove", style = type.label) }
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                Button(
                    enabled = name.isNotBlank() && parsed != null,
                    onClick = {
                        onSave(name.trim(), parsed.takeIf { amount != initialAmount })
                    },
                ) { Text("Save", style = type.label) }
            }
        }
    }
}
