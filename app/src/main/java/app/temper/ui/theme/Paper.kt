package app.temper.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/** Dry brush strokes as light and dark specks; laid over a flat colour they turn it into gouache on paper. */
val LocalWash = staticCompositionLocalOf<ImageBitmap?> { null }

@Composable
fun Modifier.paper(color: Color = U.c.bg): Modifier {
    val wash = LocalWash.current
    return drawWithCache {
        // Mirrored tiles, so the texture has no seams.
        val brush = wash?.let { ShaderBrush(ImageShader(it, TileMode.Mirror, TileMode.Mirror)) }
        onDrawBehind {
            drawRect(color)
            if (brush != null) drawRect(brush)
        }
    }
}

/** A corner-rounded card cut out by hand: the edge wavers by up to [waver], always the same way for the same size. */
class CutShape(private val corner: Dp, private val waver: Dp = 1.4.dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return Outline.Rectangle(androidx.compose.ui.geometry.Rect(0f, 0f, w, h))
        val r = with(density) { corner.toPx() }.coerceAtMost(min(w, h) / 2)
        val a = with(density) { waver.toPx() }
        val step = with(density) { 26.dp.toPx() }
        val rnd = Random(w.toInt() * 31 + h.toInt())
        val xs = ArrayList<Float>()
        val ys = ArrayList<Float>()
        fun add(x: Float, y: Float) { xs += x.coerceIn(0f, w); ys += y.coerceIn(0f, h) }
        // Each side, then the corner after it; the waver only ever cuts inward.
        fun side(x0: Float, y0: Float, x1: Float, y1: Float, nx: Float, ny: Float) {
            val n = (maxOf(kotlin.math.abs(x1 - x0), kotlin.math.abs(y1 - y0)) / step).toInt().coerceAtLeast(1)
            for (i in 0..n) { val t = i / n.toFloat(); val d = rnd.nextFloat() * a; add(x0 + (x1 - x0) * t + nx * d, y0 + (y1 - y0) * t + ny * d) }
        }
        fun corner(cx: Float, cy: Float, from: Double) { for (i in 1..2) { val g = from + PI / 2 * i / 3; add(cx + r * cos(g).toFloat(), cy + r * sin(g).toFloat()) } }
        side(r, 0f, w - r, 0f, 0f, 1f); corner(w - r, r, -PI / 2)
        side(w, r, w, h - r, -1f, 0f); corner(w - r, h - r, 0.0)
        side(w - r, h, r, h, 0f, -1f); corner(r, h - r, PI / 2)
        side(0f, h - r, 0f, r, 1f, 0f); corner(r, r, PI)
        val n = xs.size
        return Outline.Generic(Path().apply {
            moveTo((xs[n - 1] + xs[0]) / 2, (ys[n - 1] + ys[0]) / 2)
            for (i in 0 until n) { val k = (i + 1) % n; quadraticTo(xs[i], ys[i], (xs[i] + xs[k]) / 2, (ys[i] + ys[k]) / 2) }
            close()
        })
    }
}
