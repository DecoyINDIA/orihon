package com.orihon.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.orihon.app.billing.BillingUiState
import com.orihon.app.data.OrihonRepository
import com.orihon.app.platform.ReminderScheduler
import java.time.ZonedDateTime

private val previewTime = ZonedDateTime.parse("2028-01-01T09:41:00+05:30")

@Preview(name = "Today", widthDp = 390, heightDp = 844)
@Composable
fun TodayPreview() {
    val context = LocalContext.current
    val repo = remember { OrihonRepository(context) }
    OrihonTheme(false) { TodayScreen(repo, previewTime, false, {}, {}, {}) }
}

@Preview(name = "Year Book", widthDp = 390, heightDp = 844)
@Composable
fun YearBookPreview() {
    val context = LocalContext.current
    val repo = remember { OrihonRepository(context) }
    OrihonTheme(false) { YearBookScreen(repo, previewTime, {}, {}, {}, {}) }
}

@Preview(name = "Clock", widthDp = 390, heightDp = 844)
@Composable
fun ClockPreview() {
    val context = LocalContext.current
    val repo = remember { OrihonRepository(context) }
    OrihonTheme(false) { ClockScreen(repo, previewTime, {}) }
}

@Preview(name = "Settings", widthDp = 390, heightDp = 844)
@Composable
fun SettingsPreview() {
    val context = LocalContext.current
    val repo = remember { OrihonRepository(context) }
    OrihonTheme(false) { SettingsScreen(repo, BillingUiState(), ReminderScheduler(context), 0, {}, {}, {}, {}) }
}
