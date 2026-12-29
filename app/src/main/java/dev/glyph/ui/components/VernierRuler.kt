package dev.glyph.ui.components

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import dev.glyph.haptics.HapticEngine
import dev.glyph.ui.theme.GlyphTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Needle turns red when disabled (locked) or resting on a range limit. */
@Composable
fun VernierRuler(
    value: Double,
    onValueChange: (Double) -> Unit,
    haptics: HapticEngine,
    modifier: Modifier = Modifier,
    step: Double = 1.0,
    range: ClosedFloatingPointRange<Double> = 0.0..10_000.0,
    majorEvery: Int = 10,
    enabled: Boolean = true,
) {
    val state = remember(step, majorEvery) { RulerState(value, step, majorEvery) }
    val emit by rememberUpdatedState(onValueChange)
    val scope = rememberCoroutineScope()
    var fling by remember { mutableStateOf<Job?>(null) }
    val spacing = with(LocalDensity.current) { 10.dp.toPx() }
    val min = range.start
    val max = range.endInclusive

    fun scrub(pixels: Float) {
        if (state.move(-pixels / spacing.toDouble(), min, max, emit)) haptics.detent()
    }
    val drag = rememberDraggableState { scrub(it) }

    LaunchedEffect(state, value, enabled) {
        if (value != state.lastEmitted || !enabled) {
            fling?.cancel()
            state.sync(value)
        }
    }

    val colors = GlyphTheme.colors
    val labelStyle = GlyphTheme.type.microLabel.copy(color = colors.onSurfaceVariant)
    val measurer = rememberTextMeasurer()
    val atLimit = state.position <= min / step || state.position >= max / step

    Canvas(
        modifier.fillMaxWidth().height(56.dp).clipToBounds().draggable(
            state = drag,
            orientation = Orientation.Horizontal,
            enabled = enabled,
            startDragImmediately = fling?.isActive == true,
            onDragStarted = { fling?.cancel() },
            onDragStopped = { velocity ->
                fling = scope.launch {
                    var previous = 0f
                    AnimationState(initialValue = 0f, initialVelocity = velocity)
                        .animateDecay(exponentialDecay()) {
                            scrub(this.value - previous)
                            previous = this.value
                            val p = state.position
                            if (p <= min / step || p >= max / step) cancelAnimation()
                        }
                    state.snap(min, max, emit)
                }
            },
        ),
    ) {
        drawRuler(
            position = state.position,
            step = step,
            range = range,
            majorEvery = majorEvery,
            spacing = spacing,
            tickColor = colors.onSurfaceVariant,
            needleColor = if (!enabled || atLimit) colors.accentLock else colors.onBackground,
            measurer = measurer,
            labelStyle = labelStyle,
        )
    }
}
