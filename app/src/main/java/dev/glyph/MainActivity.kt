package dev.glyph

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.glyph.haptics.AndroidHapticEngine
import dev.glyph.haptics.HapticEngine
import dev.glyph.ui.caliper.CaliperScreen
import dev.glyph.ui.frame.FrameScreen
import dev.glyph.ui.frame.FrameViewModel
import dev.glyph.ui.frame.encodeFrame
import dev.glyph.ui.library.LibrarySheet
import dev.glyph.ui.library.SheetKind
import dev.glyph.ui.ratio.RatioViewModel
import dev.glyph.ui.ratio.encodeRatio
import dev.glyph.ui.nav.GlyphMode
import dev.glyph.ui.nav.ModePills
import dev.glyph.ui.nav.NavViewModel
import dev.glyph.ui.ratio.RatioScreen
import dev.glyph.ui.theme.GlyphTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { GlyphTheme { GlyphApp() } }
    }
}

@Composable
private fun GlyphApp(nav: NavViewModel = viewModel()) {
    val state by nav.state.collectAsStateWithLifecycle()
    val context = LocalContext.current.applicationContext
    val haptics: HapticEngine = remember(context) { AndroidHapticEngine(context) }

    var showLibrary by remember { mutableStateOf(false) }
    val ratio: RatioViewModel = viewModel()
    val frame: FrameViewModel = viewModel()
    if (showLibrary) {
        val isRatio = state.mode == GlyphMode.RATIO
        LibrarySheet(
            kind = if (isRatio) SheetKind.RATIO else SheetKind.FRAME,
            current = {
                if (isRatio) encodeRatio(ratio.state.value).toString()
                else encodeFrame(frame.state.value).toString()
            },
            onLoad = { if (isRatio) ratio.load(it) else frame.load(it) },
            onDismiss = { showLibrary = false },
        )
    }

    Column(
        Modifier.fillMaxSize().background(GlyphTheme.colors.background).safeDrawingPadding(),
    ) {
        ModePills(
            selected = state.mode,
            onSelect = { mode ->
                if (mode != state.mode) haptics.tick()
                nav.select(mode)
            },
        )
        HorizontalDivider(thickness = 1.dp, color = GlyphTheme.colors.outline)
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = state.mode.title,
                style = GlyphTheme.type.modeHeader,
                color = GlyphTheme.colors.onBackground,
            )
            if (state.mode != GlyphMode.CALIPER) {
                OutlinedButton(onClick = { showLibrary = true }) {
                    Text("Sheets", style = GlyphTheme.type.label)
                }
            }
        }
        val content = Modifier.weight(1f)
        when (state.mode) {
            GlyphMode.RATIO -> RatioScreen(haptics, content)
            GlyphMode.FRAME -> FrameScreen(haptics, content)
            GlyphMode.CALIPER -> CaliperScreen(haptics, content)
        }
    }
}
