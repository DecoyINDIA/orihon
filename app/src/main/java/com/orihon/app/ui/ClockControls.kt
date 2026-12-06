package com.orihon.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.orihon.app.R
import com.orihon.app.platform.SubjectFraming
import com.orihon.app.platform.WallpaperScene
import com.orihon.core.*
import java.time.format.DecimalStyle
import kotlin.math.roundToInt

private val clockLayouts = listOf(ClockLayout.INLINE, ClockLayout.STACKED, ClockLayout.DATE_ONLY, ClockLayout.NONE)
private val faceNames = listOf(
    "Fraunces Light", "Fraunces Soft", "Instrument Sans Medium", "Doto", "IBM Plex Mono", "Barlow Condensed",
)

@Composable
internal fun ClockControls(
    clock: ClockSettings,
    scene: WallpaperScene,
    framing: SubjectFraming,
    changeClock: (ClockSettings) -> Unit,
    previewClock: (ClockSettings) -> Unit,
    saveClock: () -> Unit,
    previewFraming: (SubjectFraming) -> Unit,
    saveFraming: () -> Unit,
) {
    var advanced by rememberSaveable { mutableStateOf(false) }
    val showsTime = clock.layout == ClockLayout.INLINE || clock.layout == ClockLayout.STACKED
    val supportsFraming = scene.subjectBounds != null

    SettingsChoice(stringResource(R.string.ui_clock_layout), clockLayouts, clock.layout, { layout ->
        stringResource(when (layout) {
            ClockLayout.INLINE -> R.string.ui_single_line
            ClockLayout.STACKED -> R.string.ui_stacked_c2fed7
            ClockLayout.DATE_ONLY -> R.string.ui_date_only_3280b0
            ClockLayout.NONE -> R.string.ui_none_dc937b
        })
    }, { changeClock(clock.copy(layout = it)) })
    if (showsTime) {
        SettingsChoice(stringResource(R.string.ui_typeface), ClockFace.entries, clock.face, { faceNames[it.ordinal] },
            { changeClock(clock.copy(face = it)) })
        SwitchRow(stringResource(R.string.ui_show_the_date_92b307), checked = clock.showDate,
            onChange = { changeClock(clock.copy(showDate = it)) })
    }
    SettingsRow(stringResource(R.string.ui_advanced_clock), expanded = advanced, onClick = { advanced = !advanced })
    if (!advanced) return

    Column(Modifier.padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (clock.layout != ClockLayout.NONE) {
            if (showsTime) {
                SettingsChoice(stringResource(R.string.ui_depth_f1dbc3), ClockDepth.entries, clock.depth, { depth ->
                    stringResource(when (depth) {
                        ClockDepth.AUTO -> R.string.ui_auto_028624
                        ClockDepth.BEHIND -> R.string.ui_behind_the_paper_aa02a5
                        ClockDepth.IN_FRONT -> R.string.ui_in_front_8a5b9b
                    })
                }, { changeClock(clock.copy(depth = it)) })
                if (clock.depth == ClockDepth.BEHIND) {
                    SwitchRow(stringResource(R.string.ui_fit_clock_to_artwork), checked = clock.fitBehind,
                        onChange = { changeClock(clock.copy(fitBehind = it)) })
                }
                PaperSlider(stringResource(R.string.ui_size_percent, (clock.sizeScale * 100).roundToInt()),
                    clock.sizeScale, { previewClock(clock.copy(sizeScale = it)) }, .6f..1.4f, 15, saveClock)
            }
            if (!clock.usesArtworkPlacement) {
                PaperSlider(stringResource(R.string.ui_vertical_percent, (clock.verticalFraction * 100).roundToInt()),
                    clock.verticalFraction, { previewClock(clock.copy(verticalFraction = it)) }, .08f..0.45f, 0, saveClock)
            }
            SettingsChoice(stringResource(R.string.ui_clock_alignment), ClockAlignment.entries, clock.alignment, { alignment ->
                stringResource(when (alignment) {
                    ClockAlignment.LEFT -> R.string.ui_left_58eb90
                    ClockAlignment.CENTRE -> R.string.ui_centre_45c193
                    ClockAlignment.RIGHT -> R.string.ui_right_883361
                })
            }, { changeClock(clock.copy(alignment = it)) })
            if (clock.showDate || clock.layout == ClockLayout.DATE_ONLY) {
                SettingsChoice(stringResource(R.string.ui_date_format), ClockDateFormat.entries, clock.dateFormat, { format ->
                    stringResource(when (format) {
                        ClockDateFormat.LONG -> R.string.ui_long_d1d87c
                        ClockDateFormat.SHORT -> R.string.ui_short_f5d61e
                        ClockDateFormat.COMPACT -> R.string.ui_compact_994526
                    })
                }, { changeClock(clock.copy(dateFormat = it)) })
            }
            if (showsTime) {
                SettingsChoice(stringResource(R.string.ui_time_format), HourFormat.entries, clock.hourFormat, { format ->
                    stringResource(when (format) {
                        HourFormat.SYSTEM -> R.string.ui_system_time_d34649
                        HourFormat.H12 -> R.string.ui_12_hour_9ce198
                        HourFormat.H24 -> R.string.ui_24_hour_84f069
                    })
                }, { changeClock(clock.copy(hourFormat = it)) })
                SettingsChoice(stringResource(R.string.ui_numeral_colour_0b4120), ClockColour.entries, clock.colour, { colour ->
                    stringResource(if (colour == ClockColour.AUTO) R.string.ui_ink_colour else R.string.ui_vermilion_88f4d8)
                }, { changeClock(clock.copy(colour = it)) })
            }
            if (DecimalStyle.of(LocalConfiguration.current.locales[0]).zeroDigit != '0') {
                SwitchRow(stringResource(R.string.ui_use_latin_numerals_480ab3), checked = clock.latinDigits,
                    onChange = { changeClock(clock.copy(latinDigits = it)) })
            }
        }
        if (supportsFraming) {
            SettingsHeading(stringResource(R.string.ui_subject_framing))
            PaperSlider(stringResource(R.string.ui_subject_vertical, (framing.verticalOffset * 100).roundToInt()),
                framing.verticalOffset, { previewFraming(framing.copy(verticalOffset = it)) }, -.20f.. .20f, 39, saveFraming)
            PaperSlider(stringResource(R.string.ui_subject_zoom, (framing.zoom * 100).roundToInt()),
                framing.zoom, { previewFraming(framing.copy(zoom = it)) }, .65f..1.35f, 13, saveFraming)
            if (framing != SubjectFraming()) {
                PaperAction(onClick = { previewFraming(SubjectFraming()); saveFraming() }, style = PaperActionStyle.LINK) {
                    Text(stringResource(R.string.ui_reset_framing))
                }
            }
        }
        if (clock != ClockSettings()) {
            PaperAction(onClick = { changeClock(ClockSettings()) }, style = PaperActionStyle.LINK) {
                Text(stringResource(R.string.ui_reset_clock_settings_0aff11))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaperSlider(label: String, value: Float, onChange: (Float) -> Unit,
                        range: ClosedFloatingPointRange<Float>, steps: Int, onFinished: () -> Unit) {
    val slider = remember(range, steps) { SliderState(value, steps, trackRange = range) }
    slider.value = value
    Column(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Slider(state = slider, onValueChange = onChange,
            colors = SliderDefaults.colors(activeTrackColor = Washi, activeTickColor = MutedInk,
                inactiveTrackColor = Ink.copy(alpha = .16f)),
            onValueChangeFinished = onFinished, modifier = Modifier.semantics { contentDescription = label })
    }
}
