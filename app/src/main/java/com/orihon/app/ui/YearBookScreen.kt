package com.orihon.app.ui

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration

import com.orihon.app.R

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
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
import com.orihon.app.data.FoldContent
import com.orihon.app.data.OrihonRepository
import com.orihon.core.YearBookStatus
import java.time.Month
import java.time.ZonedDateTime
import java.time.format.TextStyle
import kotlinx.coroutines.launch

@Composable
fun YearBookScreen(repository: OrihonRepository, now: ZonedDateTime, onFold: (FoldContent) -> Unit,
                   onWeekly: () -> Unit, onYear: () -> Unit) {
    val uiResources = LocalContext.current.resources
    val locale = LocalConfiguration.current.locales[0]
    var month by rememberSaveable { mutableIntStateOf((repository.referenceDate() ?: now.toLocalDate()).monthValue) }
    val settings by repository.settings.collectAsStateWithLifecycle()
    val revision by repository.revision.collectAsStateWithLifecycle()
    val pages = remember(settings, revision, month, now.toLocalDate()) { repository.yearBook(now.toLocalDate()).filter { it.monthDay.monthValue == month } }
    val grid = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val tileWidth = if (LocalConfiguration.current.fontScale >= 1.5f) 134.dp else 112.dp
    val displayYear = repository.displayYear(now.toLocalDate())
    val count = repository.openedDayCount(displayYear)
    val period = if (repository.isPrelude(now.toLocalDate())) uiResources.getString(R.string.ui_prelude_title)
        else uiResources.getString(R.string.ui_edition, displayYear)

    Column(Modifier.fillMaxSize()) {
        PageHeader(uiResources.getString(R.string.ui_your_year_book_f3f4c6),
            uiResources.getQuantityString(R.plurals.ui_period_book_opened, count, period, count))
        Box(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            ChoiceRow(Month.entries.map { it.getDisplayName(TextStyle.SHORT, locale) }, month - 1, {
                month = it + 1
                scope.launch { grid.scrollToItem(0) }
            }, wrap = false)
        }
        LazyVerticalGrid(GridCells.Adaptive(tileWidth), Modifier.weight(1f), state = grid,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(uiResources.getString(R.string.ui_the_pages_you_lived_with_tomorrow_stays_a0aa63),
                    Modifier.padding(vertical = 4.dp), style = MaterialTheme.typography.bodyMedium)
            }
            items(pages, key = { it.key }) { page ->
                val entry = page.fold?.let { repository.content[it.number] }
                val hasArt = entry?.artAvailable == true
                Column(Modifier.paper(if (hasArt) Leaf else Kozo, PaperLevel.STOCK, grain = false).crease(strength = .55f)
                    .clickable(enabled = entry != null) { entry?.let(onFold) }
                    .semantics(mergeDescendants = true) {}.padding(10.dp)) {
                    Eyebrow(page.monthDay.dayOfMonth.toString().padStart(2, '0'))
                    if (hasArt) {
                        FoldThumbnail(entry, Modifier.fillMaxWidth().aspectRatio(1.35f), accessible = false)
                    } else {
                        Box(Modifier.fillMaxWidth().aspectRatio(1.35f).padding(horizontal = 14.dp),
                            contentAlignment = androidx.compose.ui.Alignment.Center) {
                            Box(Modifier.fillMaxWidth().height(2.dp).crease(strength = .42f))
                        }
                    }
                    Text(when (page.status) {
                        YearBookStatus.FUTURE -> uiResources.getString(R.string.ui_unopened_971826)
                        YearBookStatus.AWAITING_LEAP_DAY -> uiResources.getString(R.string.ui_awaiting_29_february_c6ac33)
                        YearBookStatus.MISSED -> entry?.displayName ?: uiResources.getString(R.string.ui_a_missed_page_c6bb6c)
                        else -> entry?.displayName ?: uiResources.getString(R.string.ui_a_page_to_come_984dad)
                    }, modifier = if (entry != null) Modifier.clearAndSetSemantics { contentDescription = entry.accessibilityLabel() } else Modifier,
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
