package app.temper.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.temper.R
import app.temper.data.ThemeMode

/** The gouache box the pictures are painted with: bone paper by day, soot by night. Clay for heat, slate for cold. */
@Immutable
data class Palette(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val line: Color,
    val ink: Color,
    val muted: Color,
    val faint: Color,
    val accent: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val ice: Color,
    val iceSoft: Color,
    val steel: Color,
    val steelSoft: Color,
    val gold: Color,
    val goldSoft: Color,
    val sage: Color,
    val sageSoft: Color,
    val danger: Color,
    val dark: Boolean,
)

val LightPalette = Palette(
    bg = Color(0xFFE9DECB),
    surface = Color(0xFFF5EDDE),
    surface2 = Color(0xFFEFE5D3),
    line = Color(0xFFD8C9B1),
    ink = Color(0xFF2B211B),
    muted = Color(0xFF65564A),
    faint = Color(0xFF7E6D5E),
    accent = Color(0xFFA2482A),
    accentSoft = Color(0xFFEBCDB8),
    onAccent = Color(0xFFFBF4E7),
    ice = Color(0xFF3C6680),
    iceSoft = Color(0xFFCFDAD9),
    steel = Color(0xFF5E5C58),
    steelSoft = Color(0xFFDDD6C8),
    gold = Color(0xFF85601B),
    goldSoft = Color(0xFFEAD8AE),
    sage = Color(0xFF4F6B42),
    sageSoft = Color(0xFFD6DCC0),
    danger = Color(0xFFA8351F),
    dark = false,
)

val DarkPalette = Palette(
    bg = Color(0xFF1A1310),
    surface = Color(0xFF261D18),
    surface2 = Color(0xFF30251F),
    line = Color(0xFF41332A),
    ink = Color(0xFFEFE4D2),
    muted = Color(0xFFB9A995),
    faint = Color(0xFF8E7E6D),
    accent = Color(0xFFD07A4F),
    accentSoft = Color(0xFF46281B),
    onAccent = Color(0xFF1F120B),
    ice = Color(0xFF8FB2C6),
    iceSoft = Color(0xFF25333B),
    steel = Color(0xFFB3AEA6),
    steelSoft = Color(0xFF35302B),
    gold = Color(0xFFD3A757),
    goldSoft = Color(0xFF40311A),
    sage = Color(0xFF9BB087),
    sageSoft = Color(0xFF2D3524),
    danger = Color(0xFFE07A62),
    dark = true,
)

/** The oxide colours of tempered steel, from raw iron to grey: one per level. */
val TemperColors = listOf(
    Color(0xFF8C8F93),
    Color(0xFFDDCB95),
    Color(0xFFC9A052),
    Color(0xFFA56F40),
    Color(0xFF8A5F7E),
    Color(0xFF56749F),
    Color(0xFF86A9BF),
    Color(0xFF9FA5A6),
)

fun temperColor(level: Int): Color = TemperColors[(level - 1).coerceIn(0, TemperColors.size - 1)]

val LocalPalette = staticCompositionLocalOf { DarkPalette }

/** A humanist sans for reading; figures are lining, so numbers sit on the line. */
val Sans = FontFamily(
    Font(R.font.alegreya_sans_light, FontWeight.Light),
    Font(R.font.alegreya_sans_regular, FontWeight.Normal),
    Font(R.font.alegreya_sans_medium, FontWeight.Medium),
    Font(R.font.alegreya_sans_bold, FontWeight.SemiBold),
)

/** A heavy book face for titles and the timer; its figures are all of one width. */
val Book = FontFamily(Font(R.font.alegreya_extrabold, FontWeight.Normal))

object U {
    val c: Palette @Composable get() = LocalPalette.current

    val RXl: Shape = CutShape(12.dp)
    val RLg: Shape = CutShape(10.dp)
    val RMd: Shape = CutShape(8.dp)
    val RSm: Shape = CutShape(6.dp, 1.dp)
}

object UType {
    val Display: TextStyle @Composable get() = TextStyle(fontFamily = Book, fontSize = 35.sp, lineHeight = 39.sp, color = U.c.ink)
    val Title: TextStyle @Composable get() = TextStyle(fontFamily = Book, fontSize = 27.sp, lineHeight = 31.sp, color = U.c.ink)
    val Sub: TextStyle @Composable get() = TextStyle(fontFamily = Sans, fontSize = 16.sp, lineHeight = 21.sp, color = U.c.muted)
    val Eyebrow: TextStyle @Composable get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, letterSpacing = 0.06.em, color = U.c.faint)
    val Strong: TextStyle @Composable get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 17.5.sp, color = U.c.ink)
    val Body: TextStyle @Composable get() = TextStyle(fontFamily = Sans, fontSize = 16.5.sp, lineHeight = 22.sp, color = U.c.ink)
    val Muted: TextStyle @Composable get() = TextStyle(fontFamily = Sans, fontSize = 14.5.sp, lineHeight = 18.sp, color = U.c.muted)
    val Small: TextStyle @Composable get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 13.5.sp, color = U.c.faint)
    val Number: TextStyle @Composable get() = TextStyle(fontFamily = Book, fontSize = 25.sp, color = U.c.ink)
    val Timer: TextStyle @Composable get() = TextStyle(fontFamily = Book, fontSize = 76.sp, color = U.c.ink)
    val Button: TextStyle @Composable get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
    val Quote: TextStyle @Composable get() = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Light, fontSize = 20.sp, lineHeight = 26.sp, color = U.c.ink)
}

@Composable
fun isDark(mode: ThemeMode): Boolean = when (mode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Composable
fun TemperTheme(dark: Boolean, content: @Composable () -> Unit) {
    val p = if (dark) DarkPalette else LightPalette
    val scheme = if (dark) darkColorScheme() else lightColorScheme()
    CompositionLocalProvider(LocalPalette provides p, LocalWash provides ImageBitmap.imageResource(R.drawable.wash)) {
        MaterialTheme(
            colorScheme = scheme.copy(
                primary = p.accent,
                onPrimary = p.onAccent,
                primaryContainer = p.accentSoft,
                onPrimaryContainer = p.ink,
                secondaryContainer = p.accentSoft,
                onSecondaryContainer = p.ink,
                background = p.bg,
                surface = p.surface,
                surfaceContainer = p.surface,
                surfaceContainerHigh = p.surface,
                surfaceContainerHighest = p.surface2,
                surfaceContainerLow = p.surface2,
                onBackground = p.ink,
                onSurface = p.ink,
                onSurfaceVariant = p.muted,
                outline = p.line,
                outlineVariant = p.line,
                error = p.danger,
            ),
            typography = MaterialTheme.typography.copy(
                bodyLarge = UType.Body,
                bodyMedium = UType.Body.copy(fontSize = 14.sp),
                labelLarge = UType.Button,
            ),
            content = content,
        )
    }
}
