package com.orihon.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.orihon.app.R
import com.orihon.app.data.OrihonRepository
import com.orihon.app.platform.WallpaperActions
import java.time.ZonedDateTime

@Composable
fun Onboarding(repository: OrihonRepository, now: ZonedDateTime, onBack: () -> Unit, onFinish: () -> Unit, onSet: () -> Unit) {
    val context = LocalContext.current
    val uiResources = context.resources
    val capabilities = WallpaperActions.capabilities(context)
    BackHandler(onBack = onBack)
    Column(
        Modifier.fillMaxSize().paper(Kozo, PaperLevel.STOCK).safeDrawingPadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(uiResources.getString(R.string.ui_where_the_clock_lives_8723bf), style = MaterialTheme.typography.headlineLarge)
        Text(capabilities.explanation)
        Box(Modifier.fillMaxWidth().paper(Leaf, PaperLevel.STACK, folded = true).padding(12.dp)) {
            PaperPreview(repository.previewScene(now = now), now, Modifier.fillMaxWidth().height(240.dp))
        }
        PaperAction(onClick = onSet, enabled = repository.todayContent()?.artAvailable == true && capabilities.canSetWallpaper,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            PaperIcon(R.drawable.paper_apply)
            Text(uiResources.getString(R.string.ui_set_today_s_fold_1490be))
        }
        PaperAction(onClick = onFinish, style = PaperActionStyle.LINK, modifier = Modifier.fillMaxWidth()) {
            Text(uiResources.getString(R.string.ui_explore_orihon_first_cd4daf))
        }
    }
}
