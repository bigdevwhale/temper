package app.temper.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.temper.R
import app.temper.ui.theme.U
import app.temper.ui.theme.paper
import app.temper.ui.theme.UType

/** Where the things the tour points at are on screen. */
@Stable
class TourState {
    val bounds = mutableStateMapOf<String, Rect>()
    val scroll = mutableMapOf<String, BringIntoViewRequester>()
}

fun Modifier.tourTarget(tour: TourState, key: String): Modifier = this
    .bringIntoViewRequester(tour.scroll.getOrPut(key) { BringIntoViewRequester() })
    .onGloballyPositioned { tour.bounds[key] = it.boundsInRoot() }

class TourStep(val key: String, val title: String, val text: String)

/** The first look around: everything dims but one thing at a time, with a short note beside it. */
@Composable
fun Tour(tour: TourState, steps: List<TourStep>, onDone: () -> Unit) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val step = steps.getOrNull(index) ?: return
    LaunchedEffect(step.key) { tour.scroll[step.key]?.bringIntoView() }
    BackHandler { if (index > 0) index-- else onDone() }

    val accent = U.c.accent
    val density = LocalDensity.current
    val hole = tour.bounds[step.key]?.takeIf { it.height > 0f }
    // Touches stop here, so nothing starts by accident behind the notes.
    BoxWithConstraints(Modifier.fillMaxSize().pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } }) {
        val full = constraints.maxHeight.toFloat()
        Canvas(Modifier.fillMaxSize().graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)) {
            drawRect(Color.Black.copy(alpha = 0.78f))
            if (hole != null) {
                val pad = 6.dp.toPx()
                val at = Offset(hole.left - pad, hole.top - pad)
                val size = Size(hole.width + pad * 2, hole.height + pad * 2)
                val r = CornerRadius(12.dp.toPx())
                drawRoundRect(Color.Black, at, size, r, blendMode = BlendMode.Clear)
                drawRoundRect(accent, at, size, r, style = Stroke(2.dp.toPx()))
            }
        }
        // The note goes to whichever side of the target has more room.
        val below = hole == null || hole.center.y < full / 2
        val gap = with(density) {
            when {
                hole == null -> 120.dp
                below -> hole.bottom.toDp() + 20.dp
                else -> (full - hole.top).toDp() + 20.dp
            }
        }
        Column(
            Modifier
                .align(if (below) Alignment.TopCenter else Alignment.BottomCenter)
                .padding(horizontal = 18.dp)
                .padding(top = if (below) gap else 0.dp, bottom = if (below) 0.dp else gap)
                .fillMaxWidth().clip(U.RLg).paper(U.c.surface)
                .padding(18.dp),
        ) {
            Text("${index + 1} / ${steps.size}", style = UType.Small.copy(color = accent))
            Spacer(Modifier.height(4.dp))
            Text(step.title, style = UType.Title.copy(fontSize = UType.Strong.fontSize * 1.2f))
            Spacer(Modifier.height(6.dp))
            Text(step.text, style = UType.Sub)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val last = index == steps.lastIndex
                if (!last) TextButton(onClick = onDone) { Text(stringResource(R.string.tour_skip), color = U.c.muted, style = UType.Button) }
                Spacer(Modifier.weight(1f))
                PrimaryButton(stringResource(if (last) R.string.hint_got_it else R.string.next), { if (last) onDone() else index++ })
            }
        }
    }
}
