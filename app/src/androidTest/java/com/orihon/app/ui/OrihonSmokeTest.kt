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
        selectTab(R.string.ui_settings_74a883, R.string.ui_year_book_806c08)
        compose.onNodeWithText("Clock").assertDoesNotExist()
        click(R.string.ui_clock_layout)
        compose.onNode(hasText(text(R.string.ui_stacked_c2fed7)) and hasClickAction() and hasAnyAncestor(isPopup()))
            .performClick()
        action(R.string.ui_clock_layout).assert(hasText(text(R.string.ui_stacked_c2fed7)))
        action(R.string.ui_advanced_clock).performScrollTo().performClick()
        action(R.string.ui_depth_f1dbc3).performScrollTo().assertIsDisplayed()
        action(R.string.ui_advanced_clock).performScrollTo().performClick()
        action(R.string.ui_a_daily_reminder_4e96e9).performScrollTo().assertIsOff()
        compose.onNodeWithText(text(R.string.ui_reminder_at)).assertDoesNotExist()
        action(R.string.ui_about_orihon).performScrollTo().performClick()
        compose.onNodeWithText(text(R.string.ui_design_credit)).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(text(R.string.ui_solver_credit)).performScrollTo().assertIsDisplayed()
        click(R.string.ui_close_7d9eb7)
        compose.onNodeWithText("Restore purchases").assertDoesNotExist()
        action(R.string.ui_page_order_9a3fae).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Hemisphere").assertDoesNotExist()
        compose.onNodeWithText("North").assertDoesNotExist()
        compose.onNodeWithText("South").assertDoesNotExist()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText(text(R.string.ui_get_started)).assertDoesNotExist()
        action(R.string.ui_settings_74a883).assertIsSelected()
        action(R.string.ui_clock_layout).performScrollTo().assert(hasText(text(R.string.ui_stacked_c2fed7)))
        selectTab(R.string.ui_today_2b065c, R.string.ui_settings_74a883)
    }
}
