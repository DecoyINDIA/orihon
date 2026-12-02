package com.orihon.app.data

import android.content.Context
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PaywallPromptsTest {
    private val context: Context get() = RuntimeEnvironment.getApplication()
    private val first = LocalDate.of(2028, 1, 1)
    @Before fun reset() { context.getSharedPreferences("orihon_paywall_v1", Context.MODE_PRIVATE).edit().clear().commit() }

    @Test fun promptsOnlyOnDayEightAndOnceAcrossRecreation() {
        val prompts = PaywallPrompts(context, first)
        assertFalse(prompts.claimDayEight(first.plusDays(6), false, true))
        assertTrue(prompts.claimDayEight(first.plusDays(7), false, true))
        assertFalse(PaywallPrompts(context, first.plusDays(7)).claimDayEight(first.plusDays(7), false, true))
    }

    @Test fun noPromptDuringOnboardingForOwnersOrOutsideDayEight() {
        val prompts = PaywallPrompts(context, first)
        assertFalse(prompts.claimDayEight(first.plusDays(7), false, false))
        assertFalse(prompts.claimDayEight(first.plusDays(7), true, true))
        assertFalse(prompts.claimDayEight(first.minusDays(1), false, true))
        assertFalse(prompts.claimDayEight(first.plusDays(8), false, true))
        assertTrue(prompts.claimDayEight(first.plusDays(7), false, true))
    }

    @Test fun explicitPaidFeatureVisitSuppressesAutomaticReminder() {
        val prompts = PaywallPrompts(context, first)
        prompts.markSeen()
        assertFalse(prompts.claimDayEight(first.plusDays(7), false, true))
    }
}
