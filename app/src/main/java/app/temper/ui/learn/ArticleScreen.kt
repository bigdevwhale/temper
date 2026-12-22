package app.temper.ui.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.temper.R
import app.temper.ui.Go
import app.temper.ui.articleArt
import app.temper.ui.components.Banner
import app.temper.ui.components.OnArt
import app.temper.ui.components.OnArtMuted
import app.temper.ui.components.SectionTitle
import app.temper.ui.components.TopBar
import app.temper.ui.topicColor
import app.temper.ui.content
import app.temper.ui.theme.U
import app.temper.ui.theme.paper
import app.temper.ui.theme.UType

@Composable
fun ArticleScreen(id: String, go: Go) {
    val text = content()
    val a = text.article(id) ?: return
    Column(Modifier.fillMaxSize().paper().statusBarsPadding()) {
        TopBar("", { go.back() })
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 22.dp).navigationBarsPadding().padding(bottom = 32.dp)) {
            Banner(articleArt(a.id), Modifier.fillMaxWidth(), minHeight = 200.dp) {
                Text(stringResource(R.string.min_read, a.minutes), style = UType.Small.copy(color = OnArtMuted))
                Spacer(Modifier.height(4.dp))
                Text(a.title, style = UType.Display.copy(fontSize = 30.sp, lineHeight = 33.sp, color = OnArt))
            }
            Spacer(Modifier.height(14.dp))
            Text(a.lead, style = UType.Sub.copy(fontSize = 18.sp, lineHeight = 24.sp))
            Spacer(Modifier.height(10.dp))
            a.blocks.forEach { b ->
                when {
                    b.startsWith("## ") -> Text(b.removePrefix("## "), style = UType.Title.copy(fontSize = 22.sp), modifier = Modifier.padding(top = 18.dp, bottom = 2.dp))
                    b.startsWith("• ") -> Row(Modifier.padding(top = 6.dp, start = 4.dp)) {
                        Text("•", style = UType.Body.copy(color = topicColor(a.topic).first))
                        Spacer(Modifier.width(10.dp))
                        Text(b.removePrefix("• "), style = UType.Body)
                    }
                    b.startsWith("> ") -> Text(
                        b.removePrefix("> "), style = UType.Quote.copy(fontSize = 19.sp, lineHeight = 26.sp),
                        modifier = Modifier.padding(top = 14.dp).fillMaxWidth().clip(U.RMd).background(topicColor(a.topic).second).padding(16.dp),
                    )
                    else -> Text(b, style = UType.Body.copy(fontSize = 17.5.sp, lineHeight = 25.sp), modifier = Modifier.padding(top = 10.dp))
                }
            }
            val i = text.articles.indexOf(a)
            val more = (1..2).map { text.articles[(i + it) % text.articles.size] }
            SectionTitle(stringResource(R.string.read_next))
            more.forEach { m -> ArticleCard(m) { go.back(); go.article(m.id) } }
        }
    }
}
