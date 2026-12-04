package com.orihon.app.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.orihon.app.BuildConfig
import com.orihon.app.R
import com.orihon.app.data.OrihonRepository
import com.orihon.app.platform.WallpaperScene
import com.orihon.core.ClockLayout
import com.orihon.core.FoldLabel
import com.orihon.core.PageStatus
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@Composable
fun TodayScreen(
    repository: OrihonRepository, now: ZonedDateTime, busy: Boolean, onSet: () -> Unit,
    onShare: () -> Unit, onYearBook: () -> Unit, onPreview: (WallpaperScene) -> Unit,
) {
    val settings by repository.settings.collectAsStateWithLifecycle()
    val revision by repository.revision.collectAsStateWithLifecycle()
    val localDate = now.toLocalDate()
    val entry = remember(settings, revision, localDate) { repository.todayContent(localDate) }
    val status = remember(settings, revision, localDate) { repository.pageStatus(localDate) }
    val date = repository.referenceDate() ?: localDate
    val scene = repository.previewScene(entry?.fold?.number, now)
    var revealed by rememberSaveable(entry?.fold?.id, date.toString()) { mutableStateOf(false) }
    val stock = remember(entry?.fold?.paperPrimary) {
        val pigment = when (entry?.fold?.paperPrimary) {
            "ai" -> Color(0xFF26415E)
            "jade" -> Color(0xFF4E7C6B)
            "kraft" -> Color(0xFFB98A55)
            "gold" -> Color(0xFFC9A55A)
            "sakura" -> Color(0xFFE7B8B2)
            "beni" -> Color(0xFFA8432F)
            "kuro" -> Ink
            "washi" -> Washi
            else -> Kozo
        }
        lerp(Leaf, pigment, .15f)
    }

    Column(Modifier.fillMaxSize().paper(Kozo, PaperLevel.STOCK)) {
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 18.dp)) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("orihon", Modifier.weight(1f), fontFamily = DisplayFont, fontSize = 30.sp)
                    Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                        Eyebrow(if (repository.isPrelude(localDate)) stringResource(R.string.ui_prelude_title)
                            else stringResource(R.string.ui_edition, settings.edition))
                    }
                }
                val locale = LocalContext.current.resources.configuration.locales[0]
                Eyebrow(date.format(DateTimeFormatter.ofPattern("EEEE d MMMM", locale)),
                    Modifier.padding(start = 20.dp, end = 20.dp, bottom = 10.dp))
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
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Box(Modifier.widthIn(max = 350.dp).fillMaxWidth().padding(horizontal = 16.dp)
                            .paper(stock, PaperLevel.STACK, folded = true).padding(9.dp)) {
                            PaperPreview(
                                scene.copy(clock = scene.clock.copy(label = FoldLabel.HIDE)), now.with(date),
                                Modifier.fillMaxWidth().aspectRatio(.9f)
                                    .semantics { contentDescription = action }
                                    .clickable(role = Role.Button, onClickLabel = action) {
                                        if (revealed) onPreview(scene) else revealed = true
                                    },
                                accessible = false, animateLastCrease = !revealed, renderHeight = 800,
                                onUnfolded = { revealed = true },
                            )
                        }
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
                Column(Modifier.fillMaxWidth().padding(start = 27.dp, end = 16.dp, top = 9.dp)
                    .paper(Leaf, folded = true).padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Eyebrow(stringResource(R.string.ui_fold_identity, entry.fold.id,
                        stringResource(when (entry.fold.family) {
                            "Bird" -> R.string.ui_family_bird
                            "Animal" -> R.string.ui_family_animal
                            "Insect" -> R.string.ui_family_insect
                            else -> R.string.ui_family_flower
                        })))
                    Text(entry.displayName, style = MaterialTheme.typography.headlineMedium)
                    Box(Modifier.width(36.dp).height(3.dp).background(Shu))
                    Text(entry.note.ifBlank { stringResource(R.string.ui_the_field_note_for_this_page_is_0a4987) },
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                    if (entry?.artAvailable == true) {
                        PaperAction(onClick = { onPreview(scene) }, modifier = Modifier.fillMaxWidth(), style = PaperActionStyle.LEAF) {
                            PaperIcon(R.drawable.paper_expand)
                            Text(stringResource(R.string.ui_preview_artwork))
                        }
                        PaperAction(onShare, Modifier.fillMaxWidth(), enabled = !busy, style = PaperActionStyle.LINK) {
                            PaperIcon(R.drawable.paper_share)
                            Text(stringResource(if (busy) R.string.ui_preparing_your_page_4339de else R.string.ui_share_this_fold_cbce7c))
                        }
                    }
                    PaperAction(onYearBook, Modifier.fillMaxWidth(), style = PaperActionStyle.LINK) {
                        PaperIcon(R.drawable.nav_year_book)
                        Text(stringResource(R.string.ui_open_your_year_book_029e25))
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
        Box(Modifier.fillMaxWidth().paper(Kozo, PaperLevel.STOCK).crease().padding(horizontal = 16.dp, vertical = 7.dp)) {
            PaperAction(onSet, Modifier.fillMaxWidth().heightIn(min = 50.dp),
                enabled = entry?.artAvailable == true && !busy && status == PageStatus.READY) {
                PaperIcon(R.drawable.paper_apply)
                Text(stringResource(R.string.ui_set_as_wallpaper_299fde))
            }
        }
    }
}

@Composable
internal fun ArtworkPreview(scene: WallpaperScene, now: ZonedDateTime, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val window = (LocalContext.current as? Activity)?.window
    DisposableEffect(window) {
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        val previousBehavior = controller?.systemBarsBehavior
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            if (previousBehavior != null) controller.systemBarsBehavior = previousBehavior
        }
    }
    val close = stringResource(R.string.ui_close_7d9eb7)
    BoxWithConstraints(Modifier.fillMaxSize().background(Kozo)) {
        val renderHeight = (720 * (maxHeight.value / maxWidth.value)).toInt().coerceIn(320, 2200)
        PaperPreview(
            scene.copy(clock = scene.clock.copy(layout = ClockLayout.NONE, label = FoldLabel.HIDE, showDate = false)),
            now, Modifier.fillMaxSize().semantics { contentDescription = scene.name }
                .clickable(role = Role.Button, onClickLabel = close, onClick = onClose),
            accessible = false, renderHeight = renderHeight,
        )
    }
}
