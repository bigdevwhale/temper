package app.temper.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.temper.R
import app.temper.container
import app.temper.data.Settings
import app.temper.ui.theme.U
import app.temper.ui.theme.paper
import app.temper.ui.theme.UType
import kotlinx.coroutines.launch

/** Text on pictures: the scenes are dark in both themes. */
val OnArt = Color(0xFFF3E9D8)
val OnArtMuted = Color(0xFFD6C8B4)
private val Night = Color(0xFF1A1310)

/** A picture with text at its foot, darkened just enough to read. Grows when large text needs the room. */
@Composable
fun Banner(
    @DrawableRes art: Int,
    modifier: Modifier = Modifier,
    minHeight: Dp = 140.dp,
    shape: Shape = U.RLg,
    alignment: Alignment = BiasAlignment(0f, -0.8f),
    padding: Dp = 16.dp,
    edge: Color = OnArt.copy(alpha = 0.12f),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier.clip(shape).background(Night).then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.BottomStart,
    ) {
        Image(painterResource(art), null, Modifier.matchParentSize(), alignment = alignment, contentScale = ContentScale.Crop)
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(0.2f to Color.Transparent, 1f to Night.copy(alpha = 0.92f))))
        Box(Modifier.matchParentSize().border(1.dp, edge, shape))
        Column(Modifier.fillMaxWidth().heightIn(min = minHeight).padding(padding), verticalArrangement = Arrangement.Bottom, content = content)
    }
}

/** A square or round piece of art, for icons and thumbnails. */
@Composable
fun ArtIcon(@DrawableRes art: Int, size: Dp, modifier: Modifier = Modifier, shape: Shape = CircleShape) {
    Image(painterResource(art), null, modifier.size(size).clip(shape), contentScale = ContentScale.Crop)
}

/** A one-time hint, shown until it is dismissed; [id] is remembered in the settings. */
@Composable
fun HintCard(id: String, text: String, settings: Settings, modifier: Modifier = Modifier, color: Color = U.c.accent) {
    val c = LocalContext.current.container
    AnimatedVisibility(id !in settings.seenHints) {
        Row(
            modifier.fillMaxWidth().clip(U.RMd).background(color.copy(alpha = 0.12f)).border(1.dp, color.copy(alpha = 0.3f), U.RMd).padding(start = 14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(Icons.Rounded.TipsAndUpdates, null, Modifier.padding(top = 14.dp).size(20.dp), tint = color)
            Spacer(Modifier.width(10.dp))
            Text(text, style = UType.Muted.copy(color = U.c.ink), modifier = Modifier.weight(1f).padding(vertical = 14.dp))
            IconButton(onClick = { c.scope.launch { c.settings.update { it.copy(seenHints = it.seenHints + id) } } }) {
                Icon(Icons.Rounded.Close, stringResource(R.string.hint_got_it), Modifier.size(18.dp), tint = U.c.muted)
            }
        }
    }
}

/** A card that shows a one-line summary and opens to the details. */
@Composable
fun ExpandCard(@DrawableRes icon: Int, title: String, summary: String, modifier: Modifier = Modifier, color: Color = U.c.accent, soft: Color = U.c.accentSoft, content: @Composable ColumnScope.() -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    Column(modifier.fillMaxWidth().clip(U.RMd).paper(U.c.surface)) {
        Row(
            Modifier.fillMaxWidth().clickable(onClickLabel = title) { open = !open }.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconDisc(icon, 40.dp, color, soft)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = UType.Strong)
                if (summary.isNotEmpty()) Text(summary, style = UType.Muted)
            }
            Icon(if (open) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = U.c.faint)
        }
        AnimatedVisibility(open) {
            Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 14.dp), content = content)
        }
    }
}
