package dev.glyph.ui.library

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.glyph.ui.components.HairlineCard
import dev.glyph.ui.theme.GlyphTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibrarySheet(
    kind: SheetKind,
    current: () -> String,
    onLoad: (String) -> Unit,
    onDismiss: () -> Unit,
    vm: LibraryViewModel = viewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }
    var copied by remember { mutableStateOf<String?>(null) }
    var deleting by remember { mutableStateOf<String?>(null) }
    val clipboard = LocalClipboardManager.current
    val type = GlyphTheme.type
    val saved = state.sheets.filter { it.kind == kind }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = GlyphTheme.colors.surface) {
        LazyColumn(
            Modifier.padding(horizontal = 16.dp).imePadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item {
                Text("Saved sheets", style = type.sheetTitle)
                OutlinedTextField(
                    value = name, onValueChange = { name = it }, singleLine = true,
                    label = { Text("Sheet name") }, textStyle = type.body,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    enabled = name.isNotBlank(),
                    onClick = { vm.save(name.trim(), kind, current()); name = ""; copied = null },
                ) { Text("Save current", style = type.label) }
            }
            if (saved.isEmpty()) {
                item { Text("Nothing saved yet.", style = type.emptyState) }
            }
            items(saved, key = { it.id }) { sheet ->
                HairlineCard {
                    Text(sheet.name, style = type.body)
                    Row {
                        TextButton(onClick = { onLoad(sheet.data); onDismiss() }) { Text("Load") }
                        TextButton(onClick = {
                            clipboard.setText(AnnotatedString(sheet.markdown()))
                            copied = sheet.id
                        }) { Text(if (copied == sheet.id) "Copied" else "Copy") }
                        TextButton(onClick = {
                            if (deleting == sheet.id) vm.delete(sheet.id) else deleting = sheet.id
                        }) { Text(if (deleting == sheet.id) "Confirm delete" else "Delete") }
                    }
                }
            }
        }
    }
}
