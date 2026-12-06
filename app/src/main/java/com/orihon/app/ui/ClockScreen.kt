package com.orihon.app.ui

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource

import com.orihon.app.R

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.orihon.app.data.OrihonRepository
import com.orihon.app.platform.WallpaperScene
import com.orihon.app.platform.SubjectFraming
import com.orihon.app.platform.WallpaperSurface
import com.orihon.core.*
import java.time.ZonedDateTime
import kotlin.math.roundToInt

@Composable
fun ClockScreen(repository: OrihonRepository, now: ZonedDateTime) {
    val uiResources = LocalContext.current.resources
    val settings by repository.settings.collectAsStateWithLifecycle()
    val revision by repository.revision.collectAsStateWithLifecycle()
    var clock by remember(settings.clock) { mutableStateOf(settings.clock) }
    var framing by remember(settings.framing) { mutableStateOf(settings.framing) }
    val scene = remember(settings, revision, now.toLocalDate()) { repository.previewScene(now = now) }
        .copy(clock = clock, framing = framing)
    val controls = @Composable { modifier: Modifier ->
        ClockControls(clock, { if (repository.clock(it)) clock = it }, { clock = it },
            { if (!repository.clock(clock)) clock = settings.clock }, modifier) {
            FramingControls(scene, framing, { framing = it }) {
                if (!repository.framing(framing)) framing = settings.framing
            }
        }
    }
    val title = uiResources.getString(R.string.ui_clock_93ff92)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val previewHeight = minOf(224.dp, maxHeight * .36f)
        if (maxWidth > maxHeight * 1.2f) {
            Row(Modifier.fillMaxSize().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ClockPreview(scene, now, title, Modifier.weight(.38f).fillMaxHeight())
                controls(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                ClockPreview(scene, now, title, Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                    .height(previewHeight))
                controls(Modifier.weight(1f).padding(top = 8.dp))
            }
        }
    }
}

@Composable
private fun ClockPreview(scene: WallpaperScene, now: ZonedDateTime, title: String, modifier: Modifier) {
    Row(
        modifier.paper(Leaf, PaperLevel.STACK, folded = true).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PaperIcon(R.drawable.nav_clock)
            val style = MaterialTheme.typography.titleMedium
            Text(title, Modifier.fillMaxWidth(), style = style, textAlign = TextAlign.Center, maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = style.fontSize))
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterStart) {
            val ratio = wallpaperAspect()
            val width = minOf(maxWidth, maxHeight * ratio)
            PaperPreview(scene, now, Modifier.width(width).aspectRatio(ratio), surface = WallpaperSurface.HOME,
                renderWidth = 360, renderHeight = (360 / ratio).roundToInt())
        }
    }
}

@Composable
private fun ClockControls(clock: ClockSettings, change: (ClockSettings) -> Unit,
                          preview: (ClockSettings) -> Unit, save: () -> Unit, modifier: Modifier,
                          framingControls: @Composable () -> Unit) {
    val uiResources = LocalContext.current.resources
    Column(modifier.fillMaxWidth().paper(Leaf, PaperLevel.STOCK).crease()
        .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)) {
        framingControls()
        SettingSection(uiResources.getString(R.string.ui_layout_a51190)) {
            val layouts = listOf(
                ClockLayout.INLINE to R.string.ui_inline_99ed40,
                ClockLayout.STACKED to R.string.ui_stacked_c2fed7,
                ClockLayout.DATE_ONLY to R.string.ui_date_only_3280b0,
                ClockLayout.NONE to R.string.ui_none_dc937b,
            )
            ChoiceRow(
                layouts.map { (_, label) -> uiResources.getString(label) },
                layouts.indexOfFirst { (layout, _) -> layout == clock.layout },
                { change(clock.copy(layout = layouts[it].first)) },
            )
        }
        SettingSection(uiResources.getString(R.string.ui_face_304afc)) {
            ChoiceRow(listOf(
                "Fraunces Light", "Fraunces Soft", "Instrument Sans Medium", "Doto",
                "IBM Plex Mono", "Barlow Condensed",
            ), clock.face.ordinal,
                { change(clock.copy(face = ClockFace.entries[it])) })
        }
        SettingSection(uiResources.getString(R.string.ui_size_and_position_69abeb)) {
            PaperSlider(uiResources.getString(R.string.ui_size_percent, (clock.sizeScale * 100).roundToInt()),
                clock.sizeScale, { preview(clock.copy(sizeScale = it)) }, .6f..1.4f, steps = 15, onFinished = save)
            if (clock.depth == ClockDepth.BEHIND &&
                (clock.layout == ClockLayout.INLINE || clock.layout == ClockLayout.STACKED)) {
                SwitchRow(stringResource(R.string.ui_fit_clock_to_artwork),
                    checked = clock.fitBehind, onChange = { change(clock.copy(fitBehind = it)) })
            }
            if (!clock.usesArtworkPlacement) {
                PaperSlider(uiResources.getString(R.string.ui_vertical_percent, (clock.verticalFraction * 100).roundToInt()),
                    clock.verticalFraction, { preview(clock.copy(verticalFraction = it)) }, .08f..0.45f, onFinished = save)
            }
            ChoiceRow(listOf(uiResources.getString(R.string.ui_left_58eb90), uiResources.getString(R.string.ui_centre_45c193), uiResources.getString(R.string.ui_right_883361)), clock.alignment.ordinal,
                { change(clock.copy(alignment = ClockAlignment.entries[it])) })
        }
        SettingSection(uiResources.getString(R.string.ui_depth_f1dbc3)) {
            ChoiceRow(listOf(uiResources.getString(R.string.ui_auto_028624), uiResources.getString(R.string.ui_behind_the_paper_aa02a5), uiResources.getString(R.string.ui_in_front_8a5b9b)), clock.depth.ordinal,
                { change(clock.copy(depth = ClockDepth.entries[it])) })
            if (clock.depth == ClockDepth.AUTO) {
                PaperSlider(uiResources.getString(R.string.ui_occlusion_percent, (clock.occlusionBudget * 100).roundToInt()),
                    clock.occlusionBudget, { preview(clock.copy(occlusionBudget = it)) }, 0f..0.35f,
                    steps = 6, onFinished = save)
                Text(uiResources.getString(R.string.ui_auto_moves_the_clock_up_reduces_its_b49b12),
                    style = MaterialTheme.typography.bodySmall)
            }
        }
        SettingSection(uiResources.getString(R.string.ui_date_and_numerals_03a350)) {
            SwitchRow(uiResources.getString(R.string.ui_show_the_date_92b307), checked = clock.showDate, onChange = { change(clock.copy(showDate = it)) })
            ChoiceRow(listOf(uiResources.getString(R.string.ui_long_d1d87c), uiResources.getString(R.string.ui_short_f5d61e), uiResources.getString(R.string.ui_compact_994526)), clock.dateFormat.ordinal,
                { change(clock.copy(dateFormat = ClockDateFormat.entries[it])) })
            ChoiceRow(listOf(uiResources.getString(R.string.ui_system_time_d34649), uiResources.getString(R.string.ui_12_hour_9ce198), uiResources.getString(R.string.ui_24_hour_84f069)), clock.hourFormat.ordinal,
                { change(clock.copy(hourFormat = HourFormat.entries[it])) })
            SwitchRow(uiResources.getString(R.string.ui_use_latin_numerals_480ab3), uiResources.getString(R.string.ui_otherwise_numerals_follow_your_language_037e02), clock.latinDigits,
                { change(clock.copy(latinDigits = it)) })
        }
        SettingSection(uiResources.getString(R.string.ui_finishing_touches_93a32b)) {
            Text(uiResources.getString(R.string.ui_numeral_colour_0b4120))
            ChoiceRow(listOf(uiResources.getString(R.string.ui_ink_bone_7d17e6), uiResources.getString(R.string.ui_vermilion_88f4d8)), clock.colour.ordinal,
                { change(clock.copy(colour = ClockColour.entries[it])) })
        }
        PaperAction(onClick = { change(ClockSettings()) }, modifier = Modifier.fillMaxWidth(), style = PaperActionStyle.LEAF) { Text(uiResources.getString(R.string.ui_reset_clock_settings_0aff11)) }
    }
}

@Composable
private fun FramingControls(scene: WallpaperScene, framing: SubjectFraming, change: (SubjectFraming) -> Unit,
                            save: () -> Unit) {
    if (scene.subjectAssetPath == null) return
    SettingSection(stringResource(R.string.ui_subject_framing)) {
        if (scene.subjectBounds == null) {
            Text(stringResource(R.string.ui_framing_unavailable), style = MaterialTheme.typography.bodySmall)
        } else {
            PaperSlider(stringResource(R.string.ui_subject_vertical, (framing.verticalOffset * 100).roundToInt()),
                framing.verticalOffset, { change(framing.copy(verticalOffset = it)) }, -.20f.. .20f,
                steps = 39, onFinished = save)
            PaperSlider(stringResource(R.string.ui_subject_zoom, (framing.zoom * 100).roundToInt()),
                framing.zoom, { change(framing.copy(zoom = it)) }, .65f..1.35f, steps = 13, onFinished = save)
            PaperAction(onClick = { change(SubjectFraming()); save() }, enabled = framing != SubjectFraming(),
                style = PaperActionStyle.LINK) { Text(stringResource(R.string.ui_reset_framing)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaperSlider(label: String, value: Float, onChange: (Float) -> Unit,
                        range: ClosedFloatingPointRange<Float>, steps: Int = 0, onFinished: (() -> Unit)? = null) {
    val slider = remember(range, steps) { SliderState(value, steps, trackRange = range) }
    slider.value = value
    Column {
        Text(label)
        Slider(
            state = slider, onValueChange = onChange,
            onValueChangeFinished = onFinished,
            modifier = Modifier.semantics { contentDescription = label },
            thumb = { Box(Modifier.size(18.dp, 24.dp).paper(Ink, PaperLevel.LEAF, folded = true, grain = false)) },
            track = { state ->
                val portion = ((state.value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
                Box(Modifier.fillMaxWidth().height(4.dp).background(Washi).crease()) {
                    Box(Modifier.fillMaxWidth(portion).fillMaxHeight().background(Ink))
                }
            },
        )
    }
}
