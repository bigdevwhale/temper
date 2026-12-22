package app.temper.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntSize
import app.temper.R
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import app.temper.data.Session
import app.temper.domain.Glow
import app.temper.ui.theme.U
import app.temper.ui.theme.temperColor
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** One folded layer of the blade: a session. */
@Immutable
data class Layer(val cold: Boolean, val weight: Float, val seed: Int)

/** The newest 36 sessions as layers; older ones are folded deep into the steel already. */
fun layersOf(sessions: List<Session>): List<Layer> = sessions.sortedBy { it.start }.takeLast(36).map {
    Layer(
        cold = it.coldSec >= it.heatSec / 6,
        weight = (it.coldSec / 180f + it.heatSec / 1800f).coerceIn(0.3f, 1f),
        seed = (it.start xor it.id).hashCode(),
    )
}

/** Width to height of the painted dagger. */
const val BLADE_RATIO = 4.040f

// Where the steel is in the picture, as fractions of its size: guard to tip, and top to bottom at the guard.
private const val STEEL_LEFT = 0.349f
private const val STEEL_TOP = 0.276f
private const val STEEL_BOTTOM = 0.735f

/**
 * The user's dagger: a painted one, with what they did laid over its steel. A Damascus fold per session, a hamon
 * whose waves grow with the streak, the temper colour of their level, and heat that fades to frost when the forge
 * goes cold. [highlight] lights up the newest layer (0..1), for the finish screen.
 */
@Composable
fun Blade(
    layers: List<Layer>,
    level: Int,
    glow: Glow,
    streak: Int,
    modifier: Modifier = Modifier,
    highlight: Float = 0f,
    animate: Boolean = true,
) {
    val t by if (animate) rememberInfiniteTransition(label = "glow").animateFloat(
        0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Reverse), label = "pulse",
    ) else remember { androidx.compose.runtime.mutableFloatStateOf(0.5f) }
    val temper = temperColor(level)
    val dagger = ImageBitmap.imageResource(R.drawable.dagger)
    val steel = ImageBitmap.imageResource(R.drawable.dagger_steel)
    Canvas(modifier) {
        val full = IntSize(size.width.toInt(), size.height.toInt())
        drawImage(dagger, dstSize = full, filterQuality = FilterQuality.High)
        // Everything below is trimmed to the steel by its mask.
        drawContext.canvas.saveLayer(Rect(Offset.Zero, size), Paint())
        drawSteel(layers, temper, glow, streak, highlight, t)
        drawImage(steel, dstSize = full, blendMode = BlendMode.DstIn, filterQuality = FilterQuality.High)
        drawContext.canvas.restore()
    }
}

private fun DrawScope.drawSteel(layers: List<Layer>, temper: Color, glow: Glow, streak: Int, highlight: Float, t: Float) {
    val w = size.width
    val h = size.height
    val left = w * STEEL_LEFT
    val long = w - left
    val top = h * STEEL_TOP
    val span = h * (STEEL_BOTTOM - STEEL_TOP)
    val heat = when (glow) { Glow.HOT -> 1f; Glow.WARM -> 0.5f; Glow.COOLING -> 0.18f; Glow.COLD -> 0f }

    // Damascus: one wavy fold per session, cold ones dark, hot ones bright. They narrow with the blade toward the tip.
    val n = layers.size.coerceAtLeast(10)
    layers.forEachIndexed { k, layer ->
        val rnd = Random(layer.seed)
        val y0 = (k + 0.5f) / n - 0.5f
        val amp = (1.2f + rnd.nextFloat() * 1.6f) / n
        val f1 = 1.5f + rnd.nextFloat() * 1.5f
        val f2 = 4f + rnd.nextFloat() * 3f
        val p1 = rnd.nextFloat() * 6.28f
        val p2 = rnd.nextFloat() * 6.28f
        val path = Path()
        for (i in 0..60) {
            val u = i / 60f
            val y = y0 + amp * (sin(u * f1 * PI.toFloat() + p1 + k * 0.35f) * 0.8f + sin(u * f2 * PI.toFloat() + p2) * 0.25f)
            val x = left + long * u
            val py = top + span * (0.5f + y * (1f - 0.75f * u * u))
            if (i == 0) path.moveTo(x, py) else path.lineTo(x, py)
        }
        val newest = k == layers.lastIndex && highlight > 0f
        val color = when {
            newest -> lerp(if (layer.cold) Color(0xFFA9C6D8) else Color(0xFFE3B486), Color.White, 0.3f * t).copy(alpha = 0.55f + 0.45f * highlight)
            layer.cold -> Color(0xFF26303A).copy(alpha = 0.34f)
            else -> Color(0xFFEDE6DB).copy(alpha = 0.34f)
        }
        drawPath(path, color, style = Stroke(span / n * (0.45f + 0.5f * layer.weight) * if (newest) 1.8f else 1f, cap = StrokeCap.Round))
    }

    // Temper colour, like oxide on the steel: the painting stays visible through it.
    drawRect(Brush.verticalGradient(listOf(temper.copy(alpha = 0.42f), temper.copy(alpha = 0.18f)), top, top + span), Offset(left, 0f), Size(long, h))

    // Hamon: the hardened edge, its waves deeper with a longer streak.
    if (streak > 0) {
        val rise = span * (0.015f + 0.008f * streak.coerceAtMost(12))
        val hamon = Path()
        for (i in 0..80) {
            val u = i / 80f
            val y = top + span * (0.80f - 0.27f * u * u) + rise * sin(u * 26f + 1.3f) * (0.6f + 0.4f * sin(u * 7f)) * (1f - u)
            if (i == 0) hamon.moveTo(left, y) else hamon.lineTo(left + long * u, y)
        }
        val edge = Path().apply { addPath(hamon); lineTo(w, h); lineTo(left, h); close() }
        drawPath(edge, Color(0xFFF2EAE2).copy(alpha = 0.22f))
    }

    // Heat gathers toward the tip while the forge is hot.
    if (heat > 0f) drawRect(
        Brush.horizontalGradient(
            listOf(Color.Transparent, Color(0xFFB5512B).copy(alpha = (0.50f + 0.10f * t) * heat), Color(0xFFD08A4A).copy(alpha = 0.65f * heat)),
            left + long * 0.35f, w,
        ),
    )
    // A cold blade gathers frost.
    if (glow == Glow.COLD || glow == Glow.COOLING) {
        val rnd = Random(3)
        val a = if (glow == Glow.COLD) 0.6f else 0.3f
        repeat(90) {
            drawCircle(Color(0xFFEAF0F3).copy(alpha = a * rnd.nextFloat()), span * (0.012f + rnd.nextFloat() * 0.02f), Offset(left + long * rnd.nextFloat(), top + span * rnd.nextFloat()))
        }
    }
}

/** Embers rising, for a moment worth marking. */
@Composable
fun Sparks(modifier: Modifier = Modifier, key: Any = Unit) {
    val pieces = remember(key) {
        val rnd = Random(key.hashCode())
        List(70) { Spark(rnd.nextFloat(), 0.7f + rnd.nextFloat() * 0.4f, 0.25f + rnd.nextFloat() * 0.5f, rnd.nextFloat() * 6.28f, 1.5f + rnd.nextFloat() * 3f) }
    }
    var elapsed by remember(key) { mutableLongStateOf(0L) }
    LaunchedEffect(key) {
        val start = withFrameMillis { it }
        while (elapsed < 3200) elapsed = withFrameMillis { it } - start
    }
    if (elapsed >= 3200) return
    Canvas(modifier) {
        val t = elapsed / 1000f
        pieces.forEach { p ->
            val life = (t / (1.6f + p.speed * 2)).coerceIn(0f, 1f)
            if (life >= 1f) return@forEach
            val y = (p.y - p.speed * t * 0.55f) * size.height
            val x = (p.x + 0.03f * sin(t * 3 + p.phase)) * size.width
            val c = lerp(Color(0xFFFFE08A), Color(0xFFFF5A1F), life)
            drawCircle(c.copy(alpha = 1f - life), p.r * (1f - life * 0.5f) * density, Offset(x, y))
        }
    }
}

private class Spark(val x: Float, val y: Float, val speed: Float, val phase: Float, val r: Float)

/** Values 1..5 over time as a soft line, lower is better. */
@Composable
fun ScoreLine(values: List<Int>, color: Color, modifier: Modifier = Modifier) {
    val line = U.c.line
    Canvas(modifier) {
        for (v in 1..5) {
            val y = size.height * (1 - (v - 1) / 4f)
            drawLine(line, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        }
        if (values.size < 2) return@Canvas
        // Moving average of three, so one hard morning doesn't spike the line.
        val smooth = values.indices.map { i -> values.subList((i - 1).coerceAtLeast(0), (i + 2).coerceAtMost(values.size)).average().toFloat() }
        val path = Path()
        smooth.forEachIndexed { i, v ->
            val x = size.width * i / (smooth.size - 1)
            val y = size.height * (1 - (v - 1) / 4f)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color, style = Stroke(3f * density, cap = StrokeCap.Round))
        val lx = size.width
        val ly = size.height * (1 - (smooth.last() - 1) / 4f)
        drawCircle(color, 5f * density, Offset(lx - 5f * density, ly))
    }
}
