package com.orihon.app.ui

import androidx.compose.ui.platform.LocalContext

import com.orihon.app.R

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paywall(year: Int, price: String?, busy: Boolean, ready: Boolean, message: String?,
            onDismiss: () -> Unit, onBuy: () -> Unit, onRestore: () -> Unit) {
    val uiResources = LocalContext.current.resources
    val maximumHeight = LocalConfiguration.current.screenHeightDp.dp * .85f
    ModalBottomSheet(onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxWidth().heightIn(max = maximumHeight).padding(horizontal = 24.dp)) {
          Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Eyebrow(uiResources.getString(R.string.ui_year_edition, year))
            Text(uiResources.getString(R.string.ui_let_the_page_turn_itself_0788a4), style = MaterialTheme.typography.headlineLarge)
            Text(uiResources.getString(R.string.ui_every_morning_today_s_fold_becomes_your_17c8ac))
            listOf(
                uiResources.getString(R.string.ui_the_page_turns_automatically_at_midnight_f92a4e),
                uiResources.getString(R.string.ui_every_clock_face_size_position_and_depth_ca720f),
                uiResources.getString(R.string.ui_the_archive_any_fold_from_this_edition_fdce25),
                uiResources.getString(R.string.ui_shuffle_mode_471b77),
                uiResources.getString(R.string.ui_late_year_inclusion, year, year + 1),
            ).forEach { Text(uiResources.getString(R.string.ui_bullet_item, it), style = MaterialTheme.typography.bodyMedium) }
            if (message != null) Text(message, style = MaterialTheme.typography.bodySmall)
            Text(uiResources.getString(R.string.ui_one_time_purchase_through_google_play_restore_a137c2), style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onRestore, modifier = Modifier.fillMaxWidth()) { Text(uiResources.getString(R.string.ui_restore_purchases_c63999)) }
          }
          Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = onBuy, enabled = ready && price != null && !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
                Text(if (busy) uiResources.getString(R.string.ui_connecting_to_google_play_75d0cd) else price?.let { uiResources.getString(R.string.ui_unlock_year_price, it) } ?: uiResources.getString(R.string.ui_price_unavailable_6a9e65))
            }
            OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) { Text(uiResources.getString(R.string.ui_not_now_a0e63d)) }
          }
        }
    }
}
