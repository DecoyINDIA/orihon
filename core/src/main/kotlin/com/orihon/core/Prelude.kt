package com.orihon.core

import java.time.LocalDate
import java.time.MonthDay

data class PreludeEntry(val date: LocalDate, val foldNumber: Int)

/** The introductory gift is 31 global pages. Hemisphere seasons begin with Edition 2028. */
class PreludeSchedule private constructor(val entries: List<PreludeEntry>) {
    private val byDate = entries.associate { it.date to it.foldNumber }
    fun foldOn(date: LocalDate): Int? = byDate[date]

    fun select(date: LocalDate, availableIds: Set<Int>, active: ActivePage?, manualTurn: Boolean): PageSelection {
        val retained = active?.takeIf { it.editionYear == YEAR && it.foldNumber in availableIds }
        if (!manualTurn && retained != null) return PageSelection(retained, null, RotationMode.ALMANAC, PageStatus.FROZEN_FREE)
        val expected = foldOn(date) ?: return PageSelection(retained, null, RotationMode.ALMANAC,
            if (date < START) PageStatus.EDITION_NOT_STARTED else PageStatus.EDITION_ENDED)
        return if (expected in availableIds) PageSelection(ActivePage(YEAR, expected, date), expected, RotationMode.ALMANAC, PageStatus.READY)
        else PageSelection(retained, expected, RotationMode.ALMANAC, if (retained == null) PageStatus.NO_CONTENT else PageStatus.UPDATE_REQUIRED)
    }

    fun pages(catalogue: Catalogue, today: LocalDate, openedDates: Set<LocalDate>): List<YearBookPage> = entries.map { entry ->
        val status = when {
            entry.date > today -> YearBookStatus.FUTURE
            entry.date in openedDates -> YearBookStatus.OPENED
            entry.date == today -> YearBookStatus.TODAY
            else -> YearBookStatus.MISSED
        }
        YearBookPage("prelude-${entry.date}", entry.date, MonthDay.from(entry.date), status,
            if (status == YearBookStatus.OPENED || status == YearBookStatus.TODAY) catalogue.fold(entry.foldNumber) else null)
    }

    companion object {
        const val YEAR = 2027
        val START: LocalDate = LocalDate.of(YEAR, 12, 1)
        val END: LocalDate = LocalDate.of(YEAR, 12, 31)
        fun contains(date: LocalDate): Boolean = date >= START && date <= END

        fun fromEntries(entries: List<PreludeEntry>, catalogue: Catalogue): PreludeSchedule {
            require(entries.size == 31 && entries.map { it.date }.distinct().size == 31) { "Prelude requires exactly 31 distinct dates" }
            require(entries.map { it.foldNumber }.distinct().size == 31) { "Prelude requires 31 distinct folds" }
            require(entries.all { contains(it.date) }) { "Prelude dates must be in December 2027" }
            require(entries.all { catalogue.foldOn(it.date, Hemisphere.NORTH).number == it.foldNumber }) {
                "Prelude proposal must resolve to the canonical Northern December catalogue"
            }
            return PreludeSchedule(entries.sortedBy { it.date })
        }

        /** Free users keep the Prelude they explicitly set until they manually turn Edition 2028. */
        fun retainAfterPrelude(date: LocalDate, active: ActivePage?, availablePreludeIds: Set<Int>,
                               manualTurn: Boolean, ownsCurrentEdition: Boolean): PageSelection? {
            if (date <= END || manualTurn || ownsCurrentEdition) return null
            val retained = active?.takeIf { it.editionYear == YEAR && it.foldNumber in availablePreludeIds } ?: return null
            return PageSelection(retained, null, RotationMode.ALMANAC, PageStatus.FROZEN_FREE)
        }
    }
}
