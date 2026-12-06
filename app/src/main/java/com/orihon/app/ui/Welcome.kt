package com.orihon.app.ui

import com.orihon.app.BuildConfig
import com.orihon.app.R

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.orihon.app.data.OrihonRepository
import com.orihon.core.ClockLayout
import com.orihon.core.FoldLabel
import kotlinx.coroutines.launch
import java.time.ZonedDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Welcome(repository: OrihonRepository, now: ZonedDateTime, onStart: () -> Unit, onSkip: () -> Boolean) {
    val maximumHeight = LocalConfiguration.current.screenHeightDp.dp * .85f
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))
    val scope = rememberCoroutineScope()
    val scene = repository.previewScene(now = now)
    fun finishSetup() {
        if (!onSkip()) scope.launch { sheetState.show() }
    }
    PaperSheet(onDismissRequest = ::finishSetup, sheetState = sheetState) {
        Column(Modifier.fillMaxWidth().heightIn(max = maximumHeight).padding(horizontal = 24.dp)) {
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Image(painterResource(R.drawable.orihon_logo), contentDescription = null, modifier = Modifier.size(56.dp))
                Text(stringResource(R.string.ui_a_year_folded_686d24), style = MaterialTheme.typography.headlineLarge)
                Text(stringResource(R.string.ui_welcome_intro))
                if (!scene.contentMissing) {
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val height = minOf(maxWidth * .70f, 224.dp)
                        PaperPreview(scene.copy(clock = scene.clock.copy(layout = ClockLayout.NONE, label = FoldLabel.HIDE)),
                            now, Modifier.fillMaxWidth().height(height), animateLastCrease = true,
                            renderHeight = (720 * height.value / maxWidth.value).toInt().coerceAtLeast(1))
                    }
                }
                if (repository.isReference() && !BuildConfig.ARTWORK_REVIEW) {
                    Text(stringResource(R.string.ui_this_preview_contains_three_composition_studies_final_d51202),
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PaperAction(onClick = { scope.launch { sheetState.hide(); onStart() } },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
                    Text(stringResource(R.string.ui_get_started))
                }
                PaperAction(onClick = { scope.launch { sheetState.hide(); finishSetup() } }, style = PaperActionStyle.LEAF,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
                    Text(stringResource(R.string.ui_skip_setup))
                }
            }
        }
    }
}
