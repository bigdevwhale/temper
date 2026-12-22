package app.temper.ui

import androidx.annotation.DrawableRes
import app.temper.R
import app.temper.data.Kind
import app.temper.data.Style
import app.temper.domain.Trial

/** Which picture stands for what. Every scene is dark on purpose, so white text sits on it in both themes. */
@DrawableRes
fun kindArt(kind: Kind): Int = when (kind) {
    Kind.COLD -> R.drawable.art_cold
    Kind.CONTRAST -> R.drawable.art_contrast
    Kind.SAUNA -> R.drawable.art_sauna
}

@DrawableRes
fun trialArt(t: Trial): Int = when (t.id) {
    "first_ice" -> R.drawable.art_cold
    "dawn" -> R.drawable.art_dawn
    "contrast" -> R.drawable.art_contrast
    "sauna" -> R.drawable.art_sauna
    else -> R.drawable.art_lake
}

@DrawableRes
fun articleArt(id: String): Int = when (id) {
    "first_seconds" -> R.drawable.art_cold
    "start_cold_showers" -> R.drawable.art_shower
    "cold_plunge" -> R.drawable.art_bath
    "open_water" -> R.drawable.art_lake
    "afterdrop" -> R.drawable.art_afterdrop
    "contrast_shower" -> R.drawable.art_contrast
    "sauna_rounds" -> R.drawable.art_sauna
    "banya" -> R.drawable.art_banya
    "soberg" -> R.drawable.art_soberg
    "breathing" -> R.drawable.art_breath
    "safety" -> R.drawable.art_safety
    else -> R.drawable.art_science
}

@DrawableRes
fun styleArt(style: Style): Int = when (style) {
    Style.SHOWER -> R.drawable.style_shower
    Style.BATH -> R.drawable.style_bath
    Style.OPEN -> R.drawable.style_open
    Style.ICE -> R.drawable.style_ice
    Style.CONTRAST -> R.drawable.style_contrast
    Style.FINNISH -> R.drawable.style_finnish
    Style.BANYA -> R.drawable.style_banya
    Style.HAMMAM -> R.drawable.style_hammam
    Style.INFRARED -> R.drawable.style_infrared
}

@DrawableRes
fun badgeArt(id: String): Int = when (id) {
    "first_cold", "water_10" -> R.drawable.mark_drop
    "first_contrast", "rounds_50" -> R.drawable.mark_cycle
    "first_sauna", "heat_10h" -> R.drawable.mark_flame
    "cold_1m", "cold_3m", "cold_5m" -> R.drawable.mark_timer
    "water_4", "ice_hole" -> R.drawable.mark_snow
    "open_water" -> R.drawable.mark_waves
    "dawn" -> R.drawable.mark_sun
    "soberg" -> R.drawable.mark_thermo
    "sessions_10", "sessions_50", "sessions_100" -> R.drawable.mark_hammer
    "streak_7", "streak_30" -> R.drawable.mark_chain
    "week_full", "weeks_4" -> R.drawable.mark_calendar
    "fear_down" -> R.drawable.mark_heart
    "trinity" -> R.drawable.mark_rings
    else -> R.drawable.mark_star
}
