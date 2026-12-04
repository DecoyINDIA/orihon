package com.orihon.app.ui

import com.orihon.app.R

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.orihon.app.data.OrihonRepository
import com.orihon.app.platform.WallpaperActions
import com.orihon.core.Hemisphere
import java.time.ZonedDateTime

@Composable
fun Onboarding(repository: OrihonRepository, now: ZonedDateTime, onFinish: () -> Unit, onSet: () -> Unit) {
    val uiResources = LocalContext.current.resources
    var page by rememberSaveable { mutableIntStateOf(0) }
    val settings by repository.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    BackHandler(enabled = page > 0) { page = 0 }
    Box(Modifier.fillMaxSize().paper(Kozo, PaperLevel.STOCK)) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Eyebrow(uiResources.getString(R.string.ui_onboarding_progress, page + 1, 2))
                PaperAction(onClick = onFinish, style = PaperActionStyle.LINK) { Text(uiResources.getString(R.string.ui_skip_setup)) }
            }
            when (page) {
                0 -> {
                    Text(uiResources.getString(R.string.ui_which_half_of_the_world_are_you_4b7bb6), style = MaterialTheme.typography.headlineLarge)
                    Text(uiResources.getString(R.string.ui_so_the_flowers_bloom_in_your_season_b6d9f0))
                    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Hemisphere.entries.forEach { hemisphere ->
                            val selected = hemisphere == settings.hemisphere
                            Box(Modifier.fillMaxWidth().heightIn(min = 60.dp)
                                .paper(if (selected) Washi else Leaf, folded = selected)
                                .selectable(selected, role = Role.RadioButton, onClick = { repository.hemisphere(hemisphere) })
                                .padding(16.dp), contentAlignment = Alignment.CenterStart) {
                                Text(if (hemisphere == Hemisphere.NORTH) uiResources.getString(R.string.ui_northern_hemisphere_f42f97)
                                    else uiResources.getString(R.string.ui_southern_hemisphere_123ced))
                            }
                        }
                    }
                    Text(uiResources.getString(R.string.ui_suggested_from_your_timezone_orihon_never_requests_2cca95), style = MaterialTheme.typography.bodySmall)
                    PaperAction(onClick = { page = 1 }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(uiResources.getString(R.string.ui_continue_31fbef)) }
                }
                else -> {
                    Text(uiResources.getString(R.string.ui_where_the_clock_lives_8723bf), style = MaterialTheme.typography.headlineLarge)
                    Text(WallpaperActions.capabilities(context).explanation)
                    Box(Modifier.fillMaxWidth().paper(Leaf, PaperLevel.STACK, folded = true).padding(8.dp)) {
                        PaperPreview(repository.previewScene(now = now), now, Modifier.fillMaxWidth().height(254.dp))
                    }
                    PaperAction(onClick = onSet, enabled = repository.todayContent()?.artAvailable == true && WallpaperActions.capabilities(context).canSetWallpaper,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(uiResources.getString(R.string.ui_set_today_s_fold_1490be)) }
                    PaperAction(onClick = onFinish, style = PaperActionStyle.LINK, modifier = Modifier.fillMaxWidth()) { Text(uiResources.getString(R.string.ui_explore_orihon_first_cd4daf)) }
                }
            }
        }
    }
}
