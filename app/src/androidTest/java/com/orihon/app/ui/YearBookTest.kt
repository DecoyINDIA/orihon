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
import com.orihon.core.Hemisphere
import java.time.ZonedDateTime
import java.util.UUID
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class YearBookTest {
    @get:Rule val compose = createComposeRule()

    @Test fun opensMidyearAndOnlyTheCurrentDailyFoldShowsArt() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefsName = "year_book_ui_${UUID.randomUUID()}"
        val isolated = object : ContextWrapper(context) {
            override fun getSharedPreferences(name: String, mode: Int) = context.getSharedPreferences(prefsName, mode)
        }
        val date = mutableStateOf(ZonedDateTime.parse("2026-02-04T10:00:00+05:30"))
        check(context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit()
            .putString("installed_on", date.value.toLocalDate().toString()).commit())
        val repository = OrihonRepository(isolated, installedFoldIds = setOf(35), allowReferenceFixtures = true)
        repository.hemisphere(Hemisphere.NORTH)
        val fold = repository.catalogue.fold(35).name

        try {
            compose.setContent { OrihonTheme { YearBookScreen(repository, date.value, {}, {}) } }
            compose.onNodeWithContentDescription(fold, substring = true).assertIsDisplayed()
            compose.onNodeWithText("03").assertDoesNotExist()
            compose.onNode(hasText("04")).assertHasNoClickAction()

            compose.runOnIdle { date.value = date.value.plusDays(1) }
            compose.onNodeWithText(context.getString(R.string.ui_a_missed_page_c6bb6c)).assertIsDisplayed()
            compose.onNodeWithContentDescription(fold, substring = true).assertDoesNotExist()
            compose.onNode(hasText("04")).assertHasNoClickAction()
            compose.onAllNodesWithText(context.getString(R.string.ui_unopened_971826)).onFirst().assertIsDisplayed()
        } finally {
            context.deleteSharedPreferences(prefsName)
        }
    }
}
