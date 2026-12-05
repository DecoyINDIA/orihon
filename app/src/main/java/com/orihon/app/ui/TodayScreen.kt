package com.orihon.app.ui

import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.orihon.app.BuildConfig
import com.orihon.app.R
import com.orihon.app.data.OrihonRepository
import com.orihon.app.platform.WallpaperScene
import com.orihon.app.platform.WallpaperSurface
import com.orihon.core.FoldLabel
import com.orihon.core.PageStatus
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@Composable
fun TodayScreen(
    repository: OrihonRepository, now: ZonedDateTime, busy: Boolean, onSet: () -> Unit,
    onShare: () -> Unit, onPreview: (WallpaperScene) -> Unit,
) {
    val settings by repository.settings.collectAsStateWithLifecycle()
    val revision by repository.revision.collectAsStateWithLifecycle()
    val localDate = now.toLocalDate()
    val entry = remember(settings, revision, localDate) { repository.todayContent(localDate) }
    val status = remember(settings, revision, localDate) { repository.pageStatus(localDate) }
    val date = repository.referenceDate() ?: localDate
    val scene = remember(entry, settings, localDate) { repository.previewScene(entry?.fold?.number, now) }
    var revealed by rememberSaveable(entry?.fold?.id, date.toString()) { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().paper(Kozo, PaperLevel.STOCK)) {
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            item {
                Row(
                    Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("orihon", fontFamily = DisplayFont, fontSize = 29.sp)
                    val locale = LocalConfiguration.current.locales[0]
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Eyebrow(date.format(DateTimeFormatter.ofPattern("d MMMM", locale)))
                        Text(when {
                            repository.isReference() -> stringResource(R.string.artwork_review_title)
                            repository.isPrelude(localDate) -> stringResource(R.string.ui_prelude_title)
                            else -> stringResource(R.string.ui_edition, settings.edition)
                        }, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            if (repository.isReference() && !BuildConfig.ARTWORK_REVIEW) item {
                Text(stringResource(R.string.ui_composition_study_not_final_artwork_c9a42a),
                    Modifier.fillMaxWidth().paper(Washi, PaperLevel.STOCK).padding(horizontal = 20.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodySmall)
            }
            val notice = when (status) {
                PageStatus.SHUFFLE_EXHAUSTED -> R.string.ui_every_downloaded_fold_has_had_its_turn_b1107a
                PageStatus.UPDATE_REQUIRED -> R.string.ui_new_pages_are_needed_your_last_downloaded_9f541a
                PageStatus.EDITION_ENDED -> R.string.ui_this_edition_has_ended_your_last_fold_93a63d
                PageStatus.CLOCK_ROLLED_BACK -> R.string.ui_the_date_changed_your_last_fold_stays_a14619
                else -> null
            }
            if (notice != null) item {
                Text(stringResource(notice), Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                    .paper(Washi, folded = true).padding(12.dp), style = MaterialTheme.typography.bodyMedium)
            }
            item {
                if (entry?.artAvailable == true) {
                    val action = stringResource(if (revealed) R.string.ui_preview_artwork else R.string.ui_skip_unfold)
                    BoxWithConstraints(Modifier.widthIn(max = 520.dp).fillMaxWidth()) {
                        val height = minOf(maxWidth * .92f, 390.dp)
                            PaperPreview(
                                scene.copy(clock = scene.clock.copy(label = FoldLabel.HIDE, showDate = false)), now,
                                Modifier.fillMaxWidth().height(height)
                                    .semantics { contentDescription = scene.name }
                                    .clickable(role = Role.Button, onClickLabel = action) {
                                        if (revealed) onPreview(scene) else revealed = true
                                    },
                                accessible = false, animateLastCrease = !revealed,
                                renderHeight = (720 * height.value / maxWidth.value).toInt().coerceAtLeast(1),
                                onUnfolded = { revealed = true },
                            )
                    }
                } else {
                    val upcoming = now.year < settings.edition && !repository.isPrelude(localDate)
                    Column(Modifier.padding(horizontal = 16.dp).fillMaxWidth().paper(Leaf, folded = true).padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(if (upcoming) R.string.ui_a_year_is_taking_shape_82a2b8 else R.string.ui_a_new_page_is_waiting_in_an_d2e714),
                            style = MaterialTheme.typography.headlineMedium)
                        Text(if (upcoming) stringResource(R.string.ui_edition_begins, settings.edition)
                            else stringResource(R.string.ui_your_last_downloaded_fold_stays_on_your_4ce968),
                            style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            if (entry != null) item {
                Column(Modifier.widthIn(max = 520.dp).fillMaxWidth()
                    .paper(Leaf, PaperLevel.STOCK).crease(strength = .55f).padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(entry.displayName, style = MaterialTheme.typography.headlineMedium)
                    Eyebrow(stringResource(R.string.ui_fold_identity, entry.fold.id,
                        stringResource(when (entry.fold.family) {
                            "Bird" -> R.string.ui_family_bird
                            "Animal" -> R.string.ui_family_animal
                            "Insect" -> R.string.ui_family_insect
                            else -> R.string.ui_family_flower
                        })))
                    Box(Modifier.width(36.dp).height(3.dp).background(Shu))
                    Text(entry.note.ifBlank { stringResource(R.string.ui_the_field_note_for_this_page_is_0a4987) },
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
            item {
                Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(horizontal = 12.dp)) {
                    if (entry?.artAvailable == true) {
                        PaperAction(onShare, Modifier.fillMaxWidth(), enabled = !busy, style = PaperActionStyle.LINK) {
                            PaperIcon(R.drawable.paper_share)
                            Text(stringResource(if (busy) R.string.ui_preparing_your_page_4339de else R.string.ui_share_this_fold_cbce7c))
                        }
                    }
                    if (BuildConfig.ARTWORK_REVIEW) {
                        Text(stringResource(R.string.artwork_review_hint), Modifier.padding(8.dp), style = MaterialTheme.typography.bodySmall)
                        PaperAction({ repository.nextArtwork() }, Modifier.fillMaxWidth(), enabled = !busy, style = PaperActionStyle.LEAF) {
                            PaperIcon(R.drawable.nav_today)
                            Text(stringResource(R.string.artwork_review_next))
                        }
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().paper(Kozo, PaperLevel.STOCK).crease().padding(horizontal = 16.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center) {
            Row(Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (entry?.artAvailable == true) {
                    PaperAction(onClick = { onPreview(scene) }, modifier = Modifier.weight(1.3f), style = PaperActionStyle.LINK) {
                        Text(stringResource(R.string.ui_preview_short), maxLines = 1,
                            autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 14.sp))
                    }
                }
                PaperAction(onSet, Modifier.weight(1.8f).heightIn(min = 50.dp),
                    enabled = entry?.artAvailable == true && !busy && status == PageStatus.READY) {
                    Text(stringResource(R.string.ui_set_as_wallpaper_299fde))
                }
            }
        }
    }
}

@Composable
internal fun ArtworkPreview(scene: WallpaperScene, now: ZonedDateTime, onClose: () -> Unit,
                            onFrame: () -> Unit, onApply: () -> Unit, canApply: Boolean) {
    BackHandler(onBack = onClose)
    Column(Modifier.fillMaxSize().paper(Kozo, PaperLevel.STOCK).safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally) {
        PaperAction(onClose, Modifier.align(Alignment.Start).padding(horizontal = 8.dp), style = PaperActionStyle.LINK) {
            Text(stringResource(R.string.ui_close_7d9eb7))
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val ratio = wallpaperAspect()
            val width = minOf(maxWidth, maxHeight * ratio)
            PaperPreview(scene, now, Modifier.width(width).aspectRatio(ratio), surface = WallpaperSurface.HOME,
                renderHeight = (720 / ratio).toInt())
        }
        Row(Modifier.widthIn(max = 520.dp).fillMaxWidth()
            .paper(Leaf, PaperLevel.STOCK).crease().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (scene.subjectBounds != null) PaperAction(onFrame, Modifier.weight(1f), style = PaperActionStyle.LINK) {
                Text(stringResource(R.string.ui_frame_subject))
            }
            PaperAction(onApply, Modifier.weight(1f), enabled = canApply) {
                Text(stringResource(R.string.ui_set_as_wallpaper_299fde))
            }
        }
    }
}

@Suppress("DEPRECATION")
@Composable
internal fun wallpaperAspect(): Float {
    val manager = LocalContext.current.getSystemService(WindowManager::class.java)
    val configuration = LocalConfiguration.current
    return remember(manager, configuration) {
        if (Build.VERSION.SDK_INT >= 30) manager.maximumWindowMetrics.bounds.let { it.width().toFloat() / it.height() }
        else DisplayMetrics().apply { manager.defaultDisplay.getRealMetrics(this) }.let { it.widthPixels.toFloat() / it.heightPixels }
    }.coerceIn(.34f, 3f)
}
