package com.orihon.app.ui

import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.orihon.app.R
import com.orihon.app.data.OrihonRepository
import java.time.ZonedDateTime
import java.util.UUID
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class YearBookTest {
    @get:Rule val compose = createComposeRule()

    @Test fun onlyTheCurrentWallpaperOrDailyFoldShowsArt() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefsName = "year_book_ui_${UUID.randomUUID()}"
        val isolated = object : ContextWrapper(context) {
            override fun getSharedPreferences(name: String, mode: Int) = context.getSharedPreferences(prefsName, mode)
        }
        val repository = OrihonRepository(isolated, installedFoldIds = setOf(1, 35))
        val date = mutableStateOf(ZonedDateTime.parse("2026-12-05T10:00:00+05:30"))
        val waiting = context.getString(R.string.ui_year_book_waiting)
        val edition = context.getString(R.string.ui_edition, 2028)
        val crane = repository.catalogue.fold(1).name
        val morpho = repository.catalogue.fold(35).name

        try {
            repository.reference(35)
            compose.setContent { OrihonTheme { YearBookScreen(repository, date.value, {}, {}) } }
            compose.onNodeWithText(morpho).assertIsDisplayed().assertHasNoClickAction()
            compose.onNodeWithText(crane).assertDoesNotExist()
            compose.onNodeWithText(edition, substring = true).assertDoesNotExist()
            compose.onNodeWithText(context.getString(R.string.ui_share_this_week_035dd6)).assertDoesNotExist()

            compose.runOnIdle { repository.reference(1) }
            compose.onNodeWithText(crane).assertIsDisplayed().assertHasNoClickAction()
            compose.onNodeWithText(morpho).assertDoesNotExist()

            compose.runOnIdle { repository.reference(null) }
            compose.onNodeWithText(waiting).assertIsDisplayed()

            compose.runOnIdle { date.value = ZonedDateTime.parse("2028-01-01T10:00:00+05:30") }
            compose.onNodeWithContentDescription(crane, substring = true).assertIsDisplayed()
            compose.onNode(hasText("01")).assertHasNoClickAction()

            compose.runOnIdle { date.value = date.value.plusDays(1) }
            compose.onNodeWithText(context.getString(R.string.ui_a_missed_page_c6bb6c)).assertIsDisplayed()
            compose.onNodeWithContentDescription(crane, substring = true).assertDoesNotExist()
            compose.onNode(hasText("01")).assertHasNoClickAction()
            compose.onAllNodesWithText(context.getString(R.string.ui_unopened_971826)).onFirst().assertIsDisplayed()
        } finally {
            context.deleteSharedPreferences(prefsName)
        }
    }
}
