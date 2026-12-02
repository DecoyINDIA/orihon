package com.orihon.app.ui

import android.content.res.Configuration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PaywallAccessibilityTest {
    @get:Rule val compose = createComposeRule()

    @Test fun dismissalStaysVisibleOnSmallScreenWithLargeText() {
        var dismissed = false
        compose.setContent {
            val config = Configuration(LocalConfiguration.current).apply { screenHeightDp = 480; screenWidthDp = 320 }
            CompositionLocalProvider(LocalConfiguration provides config,
                LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                OrihonTheme(false) {
                    Paywall(2028, "$4.99", false, true, null,
                        onDismiss = { dismissed = true }, onBuy = {}, onRestore = {})
                }
            }
        }
        compose.onNodeWithText("Not now").assertIsDisplayed().performClick()
        compose.runOnIdle { assertTrue(dismissed) }
    }
}
