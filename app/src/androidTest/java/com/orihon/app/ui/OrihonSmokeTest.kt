package com.orihon.app.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.orihon.app.MainActivity
import com.orihon.app.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OrihonSmokeTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun welcomeSetupSurvivesActivityRecreation() {
        fun text(id: Int) = compose.activity.getString(id)
        fun action(id: Int) = compose.onNode(hasText(text(id)) and hasClickAction())
        fun click(id: Int) = action(id).performClick()
        if (compose.onAllNodesWithText(text(R.string.ui_get_started)).fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithText(text(R.string.ui_a_year_folded_686d24)).assertIsDisplayed()
            click(R.string.ui_get_started)
            compose.onNodeWithText(text(R.string.ui_where_the_clock_lives_8723bf)).assertIsDisplayed()
            compose.onNode(hasText(text(R.string.ui_explore_orihon_first_cd4daf)) and hasClickAction())
                .performScrollTo().assertIsDisplayed().performClick()
        }
        fun selectTab(id: Int, previous: Int) {
            click(id)
            action(id).assertIsSelected()
            action(previous).assertIsNotSelected()
        }
        selectTab(R.string.ui_year_book_806c08, R.string.ui_today_2b065c)
        selectTab(R.string.ui_clock_93ff92, R.string.ui_year_book_806c08)
        selectTab(R.string.ui_settings_74a883, R.string.ui_clock_93ff92)
        compose.onNodeWithText("Restore purchases").assertDoesNotExist()
        compose.onNodeWithText(text(R.string.ui_your_almanac_fcd8c3).uppercase()).assertExists()
        compose.onNodeWithText(text(R.string.ui_hemisphere_b787dd)).assertDoesNotExist()
        compose.onNodeWithText(text(R.string.ui_north_43f853)).assertDoesNotExist()
        compose.onNodeWithText(text(R.string.ui_south_0dd2da)).assertDoesNotExist()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText(text(R.string.ui_get_started)).assertDoesNotExist()
        action(R.string.ui_settings_74a883).assertIsSelected()
        selectTab(R.string.ui_today_2b065c, R.string.ui_settings_74a883)
    }
}
