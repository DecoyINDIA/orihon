package com.orihon.app.ui

import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.orihon.app.R
import com.orihon.app.data.OrihonRepository
import com.orihon.app.platform.ReminderScheduler
import java.time.ZonedDateTime
import java.util.UUID
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsPreviewTest {
    @get:Rule val compose = createComposeRule()

    @Test fun sampleArtworkGivesWayToTheDailyFold() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefsName = "settings_preview_${UUID.randomUUID()}"
        val isolated = object : ContextWrapper(context) {
            override fun getSharedPreferences(name: String, mode: Int) = context.getSharedPreferences(prefsName, mode)
        }
        val repository = OrihonRepository(isolated, installedFoldIds = setOf(1), allowReferenceFixtures = true)
        val reminders = ReminderScheduler(isolated)
        val date = mutableStateOf(ZonedDateTime.parse("2026-12-06T09:11:00+05:30"))
        val sample = compose.onNodeWithText(context.getString(R.string.ui_sample_artwork))

        try {
            compose.setContent {
                OrihonTheme {
                    SettingsScreen(repository, date.value, reminders, reminderRevision = 0,
                        onReminder = {}, onTimeChanged = {}, onWallpaper = null, liveInstalled = false)
                }
            }
            sample.assertIsDisplayed()
            compose.onNodeWithText(context.getString(R.string.ui_advanced_clock)).performScrollTo().performClick()
            compose.onNodeWithText(context.getString(R.string.ui_subject_framing)).performScrollTo().assertIsDisplayed()

            compose.runOnIdle { date.value = ZonedDateTime.parse("2028-01-01T09:11:00+05:30") }
            sample.assertDoesNotExist()

            compose.runOnIdle { date.value = date.value.plusDays(1) }
            sample.assertIsDisplayed()
        } finally {
            context.deleteSharedPreferences(prefsName)
        }
    }
}
