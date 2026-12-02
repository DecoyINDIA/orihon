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

    @Test fun navigationAndAppearanceSurviveActivityRecreation() {
        fun text(id: Int) = compose.activity.getString(id)
        fun click(id: Int) = compose.onNode(hasText(text(id)) and hasClickAction()).performClick()
        val skip = text(R.string.ui_skip_28d035)
        if (compose.onAllNodesWithText(skip).fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithText(skip).performClick()
        }
        click(R.string.ui_year_book_806c08)
        click(R.string.ui_clock_93ff92)
        click(R.string.ui_settings_74a883)
        compose.onNodeWithText(text(R.string.ui_make_room_for_paper_56123f)).assertExists()
        compose.onNode(hasText(text(R.string.ui_dark_60acc5)) and hasClickAction()).performScrollTo().performClick()
        compose.activityRule.scenario.recreate()
        click(R.string.ui_settings_74a883)
        compose.onNode(hasText(text(R.string.ui_dark_60acc5)) and hasClickAction()).assertIsSelected()
        compose.onNode(hasText(text(R.string.ui_system_6725e7)) and hasClickAction()).performScrollTo().performClick()
        click(R.string.ui_today_2b065c)
    }
}
