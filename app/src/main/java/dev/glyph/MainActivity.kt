package dev.glyph

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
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
import dev.glyph.ui.nav.GlyphMode
import dev.glyph.ui.nav.ModePills
import dev.glyph.ui.nav.NavViewModel
import dev.glyph.ui.preview.ComponentBench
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
        Text(
            text = state.mode.title,
            style = GlyphTheme.type.modeHeader,
            color = GlyphTheme.colors.onBackground,
            modifier = Modifier.padding(16.dp),
        )
        if (state.mode == GlyphMode.RATIO) {
            ComponentBench(haptics, Modifier.padding(horizontal = 16.dp))
        } else {
            Text(
                text = "Nothing on this bench yet.",
                style = GlyphTheme.type.emptyState,
                color = GlyphTheme.colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}
