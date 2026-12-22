package app.temper.ui.learn

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.temper.R
import app.temper.content.Article
import app.temper.ui.Go
import app.temper.ui.components.Chip
import app.temper.ui.articleArt
import app.temper.ui.components.ArtIcon
import app.temper.ui.components.Banner
import app.temper.ui.components.OnArt
import app.temper.ui.components.OnArtMuted
import app.temper.ui.components.UCard
import app.temper.ui.content
import app.temper.ui.topicColor
import app.temper.ui.theme.U
import app.temper.ui.theme.UType

private val topics = listOf("", "cold", "contrast", "sauna", "science", "safety")

@Composable
fun LearnTab(go: Go) {
    val text = content()
    var topic by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(bottom = 24.dp)) {
        Spacer(Modifier.height(18.dp))
        Text(stringResource(R.string.tab_learn), style = UType.Display, modifier = Modifier.padding(horizontal = 18.dp))
        Text(stringResource(R.string.learn_sub), style = UType.Sub, modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp))
        Spacer(Modifier.height(12.dp))
        Column(Modifier.padding(horizontal = 18.dp)) {
            Banner(R.drawable.art_safety, Modifier.fillMaxWidth(), minHeight = 150.dp, onClick = { go.article("safety") }) {
                Text(stringResource(R.string.safety_title), style = UType.Title.copy(fontSize = 24.sp, color = OnArt))
                Text(stringResource(R.string.safety_sub), style = UType.Muted.copy(color = OnArtMuted))
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            topics.forEach { t ->
                Chip(
                    stringResource(
                        when (t) {
                            "cold" -> R.string.topic_cold
                            "contrast" -> R.string.topic_contrast
                            "sauna" -> R.string.topic_sauna
                            "science" -> R.string.topic_science
                            "safety" -> R.string.topic_safety
                            else -> R.string.topic_all
                        }
                    ),
                    t == topic, { topic = t }, if (t.isEmpty()) U.c.accent else topicColor(t).first,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Column(Modifier.padding(horizontal = 18.dp)) {
            text.articles.filter { if (topic.isEmpty()) it.id != "safety" else it.topic == topic }.forEach { a -> ArticleCard(a) { go.article(a.id) } }
        }
    }
}

@Composable
fun ArticleCard(a: Article, onClick: () -> Unit) {
    UCard(Modifier.padding(bottom = 10.dp), onClick = onClick, padding = PaddingValues(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ArtIcon(articleArt(a.id), 84.dp, shape = U.RSm)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(a.title, style = UType.Strong)
                Spacer(Modifier.height(2.dp))
                Text(a.lead, style = UType.Muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.min_read, a.minutes), style = UType.Small.copy(color = topicColor(a.topic).first))
            }
        }
    }
}
