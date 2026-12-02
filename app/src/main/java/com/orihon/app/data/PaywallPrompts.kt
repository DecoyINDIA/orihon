package com.orihon.app.data

import android.content.Context
import java.time.LocalDate

/** A single optional prompt on the eighth local calendar day; never a recurring reminder. */
class PaywallPrompts(context: Context, firstVisit: LocalDate = LocalDate.now()) {
    private val prefs = context.getSharedPreferences("orihon_paywall_v1", Context.MODE_PRIVATE)

    init {
        if (!prefs.contains("first_visit")) prefs.edit().putString("first_visit", firstVisit.toString()).commit()
    }

    @Synchronized
    fun claimDayEight(today: LocalDate, owned: Boolean, eligible: Boolean): Boolean {
        if (!eligible || owned || prefs.getBoolean("shown", false)) return false
        val first = runCatching { LocalDate.parse(prefs.getString("first_visit", null)) }.getOrNull() ?: return false
        if (today != first.plusDays(7)) return false
        return prefs.edit().putBoolean("shown", true).commit()
    }

    /** A paid-feature visit also removes the need for an unsolicited reminder. */
    @Synchronized
    fun markSeen() { prefs.edit().putBoolean("shown", true).commit() }
}
