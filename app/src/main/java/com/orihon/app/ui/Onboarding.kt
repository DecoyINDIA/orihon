package com.orihon.app.ui

import com.orihon.app.R

import androidx.compose.foundation.layout.*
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
import com.orihon.core.ClockLayout
import com.orihon.core.FoldLabel
import com.orihon.core.Hemisphere
import java.time.ZonedDateTime

@Composable
fun Onboarding(repository: OrihonRepository, now: ZonedDateTime, onFinish: () -> Unit, onSet: () -> Unit) {
    val uiResources = LocalContext.current.resources
    var page by rememberSaveable { mutableIntStateOf(0) }
    val settings by repository.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Eyebrow(uiResources.getString(R.string.ui_onboarding_progress, page + 1, 3))
                TextButton(onClick = onFinish) { Text(uiResources.getString(R.string.ui_skip_28d035)) }
            }
            when (page) {
                0 -> {
                    Text(uiResources.getString(R.string.ui_a_year_folded_686d24), style = MaterialTheme.typography.displayLarge)
                    Text(uiResources.getString(R.string.ui_one_folded_paper_creature_or_flower_for_89154f))
                    PaperPreview(repository.previewScene(now = now).let { it.copy(clock = it.clock.copy(layout = ClockLayout.NONE, label = FoldLabel.HIDE)) },
                        now, Modifier.fillMaxWidth().height(360.dp), animateLastCrease = true)
                    if (repository.isReference()) Text(uiResources.getString(R.string.ui_this_preview_contains_three_composition_studies_final_d51202), style = MaterialTheme.typography.bodySmall)
                    Button(onClick = { page = 1 }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(uiResources.getString(R.string.ui_begin_09b538)) }
                }
                1 -> {
                    Text(uiResources.getString(R.string.ui_which_half_of_the_world_are_you_4b7bb6), style = MaterialTheme.typography.headlineLarge)
                    Text(uiResources.getString(R.string.ui_so_the_flowers_bloom_in_your_season_b6d9f0))
                    Spacer(Modifier.height(36.dp))
                    Hemisphere.entries.forEach { hemisphere ->
                        OutlinedButton(onClick = { repository.hemisphere(hemisphere) }, modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp),
                            colors = if (hemisphere == settings.hemisphere) ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant) else ButtonDefaults.outlinedButtonColors()) {
                            Text(if (hemisphere == Hemisphere.NORTH) uiResources.getString(R.string.ui_northern_hemisphere_f42f97) else uiResources.getString(R.string.ui_southern_hemisphere_123ced))
                        }
                    }
                    Text(uiResources.getString(R.string.ui_suggested_from_your_timezone_orihon_never_requests_2cca95), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(36.dp))
                    Button(onClick = { page = 2 }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(uiResources.getString(R.string.ui_continue_31fbef)) }
                }
                else -> {
                    Text(uiResources.getString(R.string.ui_where_the_clock_lives_8723bf), style = MaterialTheme.typography.headlineLarge)
                    Text(WallpaperActions.capabilities(context).explanation)
                    PaperPreview(repository.previewScene(now = now), now, Modifier.fillMaxWidth().height(360.dp))
                    Button(onClick = onSet, enabled = repository.todayContent()?.artAvailable == true && WallpaperActions.capabilities(context).canSetWallpaper,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(uiResources.getString(R.string.ui_set_today_s_fold_1490be)) }
                    TextButton(onClick = onFinish, modifier = Modifier.fillMaxWidth()) { Text(uiResources.getString(R.string.ui_explore_orihon_first_cd4daf)) }
                }
            }
        }
    }
}
