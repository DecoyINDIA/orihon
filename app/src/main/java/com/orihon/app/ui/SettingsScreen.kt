package com.orihon.app.ui

import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.orihon.app.BuildConfig
import com.orihon.app.R
import com.orihon.app.data.OrihonRepository
import com.orihon.app.platform.ReminderScheduler
import com.orihon.app.platform.SubjectBounds
import com.orihon.app.platform.WallpaperScene
import com.orihon.app.platform.WallpaperSurface
import com.orihon.core.RotationMode
import java.time.ZonedDateTime
import java.util.Calendar
import kotlin.math.roundToInt

@Composable
internal fun SettingsScreen(
    repository: OrihonRepository,
    now: ZonedDateTime,
    reminders: ReminderScheduler,
    reminderRevision: Int,
    onReminder: (Boolean) -> Unit,
    onTimeChanged: () -> Unit,
    onWallpaper: (() -> Unit)?,
    liveInstalled: Boolean,
) {
    val settings by repository.settings.collectAsStateWithLifecycle()
    val revision by repository.revision.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val reminder = remember(reminderRevision) { reminders.settings() }
    val date = now.toLocalDate()
    val scene = remember(settings, revision, date) { repository.previewScene(now = now) }
    val sample = scene.subjectAssetPath == null
    var clock by remember(settings.clock) { mutableStateOf(settings.clock) }
    var framing by remember(settings.framing) { mutableStateOf(settings.framing) }
    var about by rememberSaveable { mutableStateOf(false) }
    val scroll = rememberScrollState()
    val previewScene = (if (sample) scene.copy(
        subjectAssetPath = "settings/paper_sailboat.webp",
        subjectBounds = SubjectBounds(.035f, .035f, .965f, .965f),
    ) else scene).copy(clock = clock, framing = framing)

    val controls: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier.verticalScroll(scroll).padding(horizontal = 24.dp, vertical = 12.dp)) {
            ClockControls(
                clock = clock, scene = previewScene, framing = framing,
                changeClock = { if (repository.clock(it)) clock = it },
                previewClock = { clock = it },
                saveClock = { if (!repository.clock(clock)) clock = settings.clock },
                previewFraming = { framing = it },
                saveFraming = { if (!repository.framing(framing)) framing = settings.framing },
            )
            if (onWallpaper != null) {
                SettingsRow(
                    stringResource(if (liveInstalled) R.string.ui_change_wallpaper else R.string.ui_set_as_wallpaper_299fde),
                    onClick = onWallpaper,
                )
            }
            SettingsHeading(stringResource(R.string.ui_your_almanac_fcd8c3))
            SettingsChoice(
                stringResource(R.string.ui_page_order_9a3fae),
                RotationMode.entries, settings.rotation,
                { stringResource(if (it == RotationMode.ALMANAC) R.string.ui_almanac_63556c else R.string.ui_shuffle_317cb3) },
                { repository.rotation(it) },
            )
            if (settings.rotation == RotationMode.SHUFFLE) {
                Text(stringResource(R.string.ui_shuffle_keeps_a_record_on_this_phone_a93a20),
                    style = MaterialTheme.typography.bodySmall, color = MutedInk)
            }
            SwitchRow(stringResource(R.string.ui_a_daily_reminder_4e96e9), checked = reminder.enabled, onChange = onReminder)
            if (reminder.enabled) {
                val time = remember(reminder.hour, reminder.minute) {
                    Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, reminder.hour)
                        set(Calendar.MINUTE, reminder.minute)
                    }.time
                }
                SettingsRow(stringResource(R.string.ui_reminder_at), DateFormat.getTimeFormat(context).format(time), onClick = {
                    TimePickerDialog(context, { _, hour, minute ->
                        reminders.configure(true, hour, minute)
                        onTimeChanged()
                    }, reminder.hour, reminder.minute, DateFormat.is24HourFormat(context)).show()
                })
            }
            HorizontalDivider(Modifier.padding(top = 16.dp), color = Ink.copy(alpha = .2f))
            SettingsRow(stringResource(R.string.ui_about_orihon), onClick = { about = true })
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        if (maxWidth >= 600.dp && maxWidth > maxHeight) {
            Row(Modifier.widthIn(max = 900.dp).fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(.48f).fillMaxHeight().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SettingsTitle(sample)
                    ClockPreview(previewScene, now, Modifier.weight(1f).fillMaxWidth())
                }
                controls(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            val previewHeight = (maxHeight * .28f).coerceIn(86.dp, 172.dp)
            Column(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
                Row(Modifier.fillMaxWidth().paper(Leaf, PaperLevel.STOCK).crease()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1.4f)) { SettingsTitle(sample) }
                    ClockPreview(previewScene, now, Modifier.weight(1f).height(previewHeight))
                }
                controls(Modifier.weight(1f).fillMaxWidth())
            }
        }
    }
    if (about) AboutOrihon(repository, date = now, onClose = { about = false })
}

@Composable
private fun SettingsTitle(sample: Boolean) {
    Column {
        Text(stringResource(R.string.ui_settings_74a883), Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineLarge)
        Text(stringResource(R.string.ui_wallpaper_clock), style = MaterialTheme.typography.bodyMedium, color = MutedInk)
        if (sample) {
            Text(stringResource(R.string.ui_sample_artwork), Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodySmall, color = MutedInk)
        }
    }
}

@Composable
private fun ClockPreview(scene: WallpaperScene, now: ZonedDateTime, modifier: Modifier) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val aspect = wallpaperAspect()
        val width = minOf(maxWidth, maxHeight * aspect)
        PaperPreview(scene, now, Modifier.width(width).aspectRatio(aspect)
            .border(1.dp, Ink.copy(alpha = .2f)),
            surface = WallpaperSurface.HOME, accessible = false,
            renderWidth = 360, renderHeight = (360 / aspect).roundToInt())
    }
}

@Composable
internal fun SettingsHeading(title: String) {
    HorizontalDivider(Modifier.padding(top = 16.dp), color = Ink.copy(alpha = .2f))
    Text(title, Modifier.padding(top = 12.dp, bottom = 4.dp).semantics { heading() },
        style = MaterialTheme.typography.titleMedium)
}

@Composable
internal fun SettingsRow(
    title: String,
    value: String? = null,
    expanded: Boolean? = null,
    onClick: () -> Unit,
) {
    val state = expanded?.let { stringResource(if (it) R.string.ui_expanded else R.string.ui_collapsed) }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { if (state != null) stateDescription = state }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (value != null) Text(value, style = MaterialTheme.typography.bodyMedium, color = MutedInk)
        }
        val rotation = when (expanded) {
            true -> 180f
            false -> 0f
            null -> if (LocalLayoutDirection.current == LayoutDirection.Rtl) 90f else -90f
        }
        PaperIcon(R.drawable.settings_expand, modifier = Modifier.rotate(rotation), tint = MutedInk)
    }
}

@Composable
internal fun <T> SettingsChoice(title: String, choices: List<T>, selectedValue: T,
                                label: @Composable (T) -> String, onChoose: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        SettingsRow(title, label(selectedValue), expanded = expanded, onClick = { expanded = true })
        DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            choices.forEach { option ->
                val isSelected = option == selectedValue
                DropdownMenuItem(text = { Text(label(option)) }, onClick = { onChoose(option); expanded = false },
                    leadingIcon = { RadioButton(selected = isSelected, onClick = null) },
                    modifier = Modifier.background(if (isSelected) Washi else Kozo)
                        .semantics { selected = isSelected })
            }
        }
    }
}

@Composable
private fun AboutOrihon(repository: OrihonRepository, date: ZonedDateTime, onClose: () -> Unit) {
    val context = LocalContext.current
    var linkError by remember { mutableStateOf(false) }
    fun open(url: String) {
        linkError = runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }.isFailure
    }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(R.string.ui_about_orihon), style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.ui_orihon_is_a_page_a_day_almanac_5f9fa9))
                Text(stringResource(R.string.ui_app_version, BuildConfig.VERSION_NAME), style = MaterialTheme.typography.bodySmall)
                SettingsHeading(stringResource(R.string.ui_privacy_and_local_data_492ba6))
                Text(stringResource(R.string.ui_orihon_has_no_account_advertising_sdk_analytics_0ff6d4))
                SettingsHeading(stringResource(R.string.ui_credits))
                repository.todayContent(date.toLocalDate())?.takeIf { it.artAvailable }?.let { entry ->
                    if (entry.designer.isNotBlank()) Text(entry.designer)
                    if (entry.noteSource.isNotBlank()) {
                        SettingsRow(stringResource(R.string.ui_read_the_field_note_source_44ab4f), onClick = { open(entry.noteSource) })
                    }
                }
                Text(stringResource(R.string.ui_typography_fraunces_by_undercase_type_instrument_sans_8f12fc))
                Text(stringResource(R.string.ui_design_credit), style = MaterialTheme.typography.bodySmall)
                Text(stringResource(R.string.ui_solver_credit), style = MaterialTheme.typography.bodySmall)
                SettingsRow(stringResource(R.string.ui_help_and_support_3e3825),
                    onClick = { open("https://github.com/DecoyINDIA/orihon/issues") })
                if (linkError) Text(stringResource(R.string.ui_link_unavailable))
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.ui_close_7d9eb7)) } },
    )
}
