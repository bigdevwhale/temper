package app.temper.ui.forge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import app.temper.ui.components.ArtIcon
import app.temper.ui.components.Banner
import app.temper.ui.components.OnArt
import app.temper.ui.components.OnArtMuted
import app.temper.ui.components.ProgressRing
import app.temper.ui.components.TourState
import app.temper.ui.components.tourTarget
import app.temper.ui.kindArt
import app.temper.ui.kindColor
import app.temper.ui.styleArt
import app.temper.ui.trialArt
import app.temper.ui.theme.DarkPalette
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.temper.R
import app.temper.data.Kind
import app.temper.data.Session
import app.temper.data.Style
import app.temper.domain.Levels
import app.temper.run.Words
import app.temper.ui.Go
import app.temper.ui.Tab
import app.temper.ui.TemperData
import app.temper.ui.components.Bar
import app.temper.ui.components.BLADE_RATIO
import app.temper.ui.components.Blade
import app.temper.ui.components.SectionTitle
import app.temper.ui.components.UCard
import app.temper.ui.components.layersOf
import app.temper.ui.content
import app.temper.ui.daysCount
import app.temper.ui.glowText
import app.temper.ui.kindName
import app.temper.ui.levelName
import app.temper.ui.minutesText
import app.temper.ui.styleName
import app.temper.ui.timeOf
import app.temper.ui.trialTitle
import app.temper.ui.theme.U
import app.temper.ui.theme.UType
import app.temper.ui.theme.temperColor

@Composable
fun ForgeTab(data: TemperData, go: Go, onTab: (Tab) -> Unit, tour: TourState) {
    val st = data.stats
    val s = data.settings
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(18.dp))
        val hour = java.time.LocalTime.now().hour
        val greet = stringResource(
            when (hour) { in 5..11 -> R.string.greet_morning; in 12..17 -> R.string.greet_day; in 18..22 -> R.string.greet_evening; else -> R.string.greet_night }
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(if (s.name.isBlank()) greet else "$greet, ${s.name}", style = UType.Muted)
                Text(stringResource(R.string.forge_title), style = UType.Display)
            }
            if (st.streak > 0) Row(
                Modifier.clip(U.RSm).background(U.c.accentSoft).padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(R.drawable.glyph_flame), null, Modifier.size(20.dp), tint = U.c.accent)
                Spacer(Modifier.width(5.dp))
                Text(daysCount(st.streak), style = UType.Button.copy(fontSize = 15.sp, color = U.c.accent))
            }
        }
        Spacer(Modifier.height(14.dp))

        // The blade.
        UCard(Modifier.tourTarget(tour, "blade"), onClick = { onTab(Tab.BLADE) }) {
            Blade(layersOf(data.sessions), data.level, st.glow, st.streak, Modifier.fillMaxWidth().aspectRatio(BLADE_RATIO))
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(levelName(data.level), style = UType.Strong, modifier = Modifier.weight(1f))
                Text(glowText(st.glow), style = UType.Small.copy(color = if (st.glow.ordinal <= 1) U.c.accent else U.c.ice))
            }
            Spacer(Modifier.height(8.dp))
            Bar(Levels.progress(st.xp), color = temperColor(data.level), track = U.c.surface2)
        }

        // Light the forge.
        SectionTitle(stringResource(R.string.forge_start))
        Row(Modifier.tourTarget(tour, "start"), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Kind.entries.forEach { k -> StartTile(k, Modifier.weight(1f)) { go.setup(k) } }
        }

        // Nothing yet: one small, clear first step instead of empty sections.
        if (st.count == 0) {
            Spacer(Modifier.height(14.dp))
            Banner(R.drawable.art_forge, Modifier.fillMaxWidth(), minHeight = 170.dp, onClick = { go.setup(Kind.COLD) }) {
                Text(stringResource(R.string.first_layer), style = UType.Title.copy(fontSize = 24.sp, color = OnArt))
                Spacer(Modifier.height(2.dp))
                Text(stringResource(R.string.first_layer_sub), style = UType.Muted.copy(color = OnArtMuted))
            }
        }

        // The week.
        if (s.coldGoal > 0 || s.heatGoal > 0) {
            SectionTitle(stringResource(R.string.forge_week))
            UCard(Modifier.tourTarget(tour, "week")) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (s.coldGoal > 0) Goal(stringResource(R.string.norm_cold), st.weekColdSec, s.coldGoal, U.c.ice, U.c.iceSoft, R.drawable.glyph_snow, Modifier.weight(1f))
                    if (s.heatGoal > 0) Goal(stringResource(R.string.norm_heat), st.weekHeatSec, s.heatGoal, U.c.accent, U.c.accentSoft, R.drawable.glyph_flame, Modifier.weight(1f))
                }
                if (st.weekStreak > 0) {
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.norm_weeks, st.weekStreak), style = UType.Small.copy(color = U.c.muted))
                }
            }
        }

        // Trial.
        val t = data.trial
        Spacer(Modifier.height(14.dp))
        if (t != null) {
            val color = when (t.trial.id) { "first_ice", "winter" -> DarkPalette.ice; "dawn" -> DarkPalette.gold; "contrast" -> DarkPalette.sage; else -> DarkPalette.accent }
            Banner(trialArt(t.trial), Modifier.fillMaxWidth(), minHeight = 150.dp, onClick = { go.trials() }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(trialTitle(t.trial), style = UType.Title.copy(fontSize = 24.sp, color = OnArt))
                        Text(
                            when {
                                t.doneToday -> stringResource(R.string.trial_today_done)
                                t.trial.id == "first_ice" -> stringResource(R.string.trial_today_ice, Words.clock(t.target))
                                else -> stringResource(R.string.forge_trial)
                            },
                            style = UType.Muted.copy(color = OnArtMuted),
                        )
                    }
                    if (t.doneToday) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = DarkPalette.sage)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text("${t.done}/${t.trial.goal}", style = UType.Number.copy(fontSize = 21.sp, color = color))
                }
                Spacer(Modifier.height(10.dp))
                Bar(t.done / t.trial.goal.toFloat(), color = color, track = OnArt.copy(alpha = 0.2f))
            }
        } else {
            Banner(R.drawable.art_trial, Modifier.fillMaxWidth(), minHeight = 130.dp, onClick = { go.trials() }) {
                Text(stringResource(R.string.trial_pick), style = UType.Title.copy(fontSize = 24.sp, color = OnArt))
                Text(stringResource(R.string.trial_pick_sub), style = UType.Muted.copy(color = OnArtMuted))
            }
        }

        // Today, once there is something to show.
        val today = st.on(st.today)
        if (today.isNotEmpty()) {
            SectionTitle(stringResource(R.string.today))
            UCard(padding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
                today.forEach { SessionRow(it) { go.session(it.id) } }
            }
        }

        // Tip.
        Row(Modifier.padding(horizontal = 4.dp, vertical = 20.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Rounded.Lightbulb, stringResource(R.string.forge_tip), tint = U.c.gold, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(content().tip(st.today.toEpochDay()), style = UType.Muted)
        }
    }
}

@Composable
private fun StartTile(kind: Kind, modifier: Modifier, onClick: () -> Unit) {
    Banner(kindArt(kind), modifier, minHeight = 148.dp, shape = U.RMd, padding = 10.dp, edge = kindColor(kind).copy(alpha = 0.55f), onClick = onClick) {
        val name = kindName(kind)
        Text(
            name, style = UType.Title.copy(fontSize = 18.sp, lineHeight = 22.sp, color = OnArt, textAlign = TextAlign.Center),
            modifier = Modifier.fillMaxWidth(), maxLines = 1, autoSize = TextAutoSize.StepBased(11.sp, 18.sp, 0.5.sp),
        )
    }
}

/** This week's minutes toward a goal: a ring, the number and what it is out of. */
@Composable
private fun Goal(label: String, sec: Int, goalMin: Int, color: Color, soft: Color, icon: Int, modifier: Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        ProgressRing(sec / (goalMin * 60f), Modifier.size(58.dp), 7.dp, color, soft) {
            Icon(painterResource(icon), null, Modifier.size(28.dp), tint = color)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, style = UType.Muted)
            Text(minutesText(sec.toLong()), style = UType.Number.copy(fontSize = 21.sp, color = color), maxLines = 1, autoSize = TextAutoSize.StepBased(12.sp, 21.sp, 0.5.sp))
            Text(stringResource(R.string.goal_of, goalMin), style = UType.Small)
        }
    }
}

@Composable
fun SessionRow(s: Session, onClick: () -> Unit) {
    val style = Style.of(s.style)
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        ArtIcon(styleArt(style), 44.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(styleName(style), style = UType.Strong)
            val parts = buildList {
                if (s.coldSec > 0) add("❄ " + Words.clock(s.coldSec))
                if (s.heatSec > 0) add("🔥 " + Words.clock(s.heatSec))
                if (s.rounds > 1) add("× ${s.rounds}")
            }
            Text(timeOf(s.start) + " · " + parts.joinToString("  "), style = UType.Muted)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = U.c.faint)
    }
}
