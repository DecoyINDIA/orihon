package com.orihon.app.ui

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration

import com.orihon.app.R

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.orihon.app.data.OrihonRepository
import com.orihon.app.platform.WallpaperSurface
import com.orihon.core.PageStatus
import com.orihon.core.YearBookStatus
import java.time.Month
import java.time.ZonedDateTime
import java.time.format.TextStyle
import kotlinx.coroutines.launch

@Composable
fun YearBookScreen(repository: OrihonRepository, now: ZonedDateTime, onWeekly: () -> Unit, onYear: () -> Unit) {
    val uiResources = LocalContext.current.resources
    val locale = LocalConfiguration.current.locales[0]
    val settings = repository.settings.collectAsStateWithLifecycle().value
    val today = now.toLocalDate()
    val prelude = repository.isPrelude(today)
    val title = uiResources.getString(R.string.ui_your_year_book_f3f4c6)
    if (repository.isReference()) {
        val scene = remember(settings, today, locale) { repository.previewScene(now = now) }
        val ratio = wallpaperAspect()
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            PageHeader(title, scene.name)
            key(scene.subjectAssetPath) {
                PaperPreview(scene, now,
                    Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp)
                        .widthIn(max = 180.dp).fillMaxWidth().aspectRatio(ratio),
                    surface = WallpaperSurface.HOME, accessible = false,
                    renderWidth = 540, renderHeight = (540 / ratio).toInt())
            }
        }
        return
    }
    if (!prelude && today.year < settings.edition) {
        PageHeader(title, uiResources.getString(R.string.ui_year_book_waiting))
        return
    }

    var month by rememberSaveable(prelude) { mutableIntStateOf(today.monthValue) }
    val revision by repository.revision.collectAsStateWithLifecycle()
    val pages = remember(settings, revision, month, today) {
        repository.yearBook(today).filter { it.monthDay.monthValue == month }
    }
    val todayFold = remember(settings, revision, today, locale) {
        if (!repository.isArchivePinned(today) && repository.pageStatus(today) == PageStatus.READY) {
            repository.todayContent(today)?.takeIf { it.artAvailable }
        } else null
    }
    val grid = key(prelude) { rememberLazyGridState() }
    val scope = rememberCoroutineScope()
    val tileWidth = if (LocalConfiguration.current.fontScale >= 1.5f) 134.dp else 112.dp
    val displayYear = repository.displayYear(today)
    val count = repository.openedDayCount(displayYear)
    val period = if (prelude) uiResources.getString(R.string.ui_prelude_title)
        else uiResources.getString(R.string.ui_edition, displayYear)

    Column(Modifier.fillMaxSize()) {
        PageHeader(title, uiResources.getQuantityString(R.plurals.ui_period_book_opened, count, period, count))
        if (!prelude) {
            Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                ChoiceRow(Month.entries.map { it.getDisplayName(TextStyle.SHORT, locale) }, month - 1, {
                    month = it + 1
                    scope.launch { grid.scrollToItem(0) }
                }, wrap = false)
            }
        }
        LazyVerticalGrid(GridCells.Adaptive(tileWidth), Modifier.weight(1f), state = grid,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(pages, key = { it.key }) { page ->
                val entry = todayFold.takeIf { page.date == today }
                Column(Modifier.paper(if (entry != null) Leaf else Kozo, PaperLevel.STOCK, grain = false).crease(strength = .55f)
                    .semantics(mergeDescendants = true) {}.padding(10.dp)) {
                    Eyebrow(page.monthDay.dayOfMonth.toString().padStart(2, '0'))
                    if (entry != null) {
                        FoldThumbnail(entry, Modifier.fillMaxWidth().aspectRatio(1.35f), accessible = false)
                    } else {
                        Box(Modifier.fillMaxWidth().aspectRatio(1.35f).padding(horizontal = 14.dp),
                            contentAlignment = androidx.compose.ui.Alignment.Center) {
                            Box(Modifier.fillMaxWidth().height(2.dp).crease(strength = .42f))
                        }
                    }
                    Text(entry?.displayName ?: uiResources.getString(when (page.status) {
                        YearBookStatus.OPENED -> R.string.ui_year_book_page_opened
                        YearBookStatus.TODAY -> R.string.ui_today_s_page_2d41c9
                        YearBookStatus.MISSED -> R.string.ui_a_missed_page_c6bb6c
                        YearBookStatus.FUTURE -> R.string.ui_unopened_971826
                        YearBookStatus.AWAITING_LEAP_DAY -> R.string.ui_awaiting_29_february_c6ac33
                    }), modifier = if (entry != null) Modifier.clearAndSetSemantics { contentDescription = entry.accessibilityLabel() } else Modifier,
                        style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Start)
                }
            }
        }
        Row(Modifier.fillMaxWidth().paper(Kozo, PaperLevel.STOCK).crease().padding(horizontal = 8.dp)) {
            PaperAction(onWeekly, Modifier.weight(1f), style = PaperActionStyle.LINK) {
                PaperIcon(R.drawable.paper_share)
                Text(uiResources.getString(R.string.ui_share_this_week_035dd6))
            }
            PaperAction(onYear, Modifier.weight(1f), style = PaperActionStyle.LINK) {
                PaperIcon(R.drawable.paper_share)
                Text(uiResources.getString(R.string.ui_share_the_year_d3ff77))
            }
        }
    }
}
