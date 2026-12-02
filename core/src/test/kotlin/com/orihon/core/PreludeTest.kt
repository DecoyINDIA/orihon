package com.orihon.core

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class PreludeTest {
    private val catalogue = catalogueFixture()
    private val schedule = PreludeSchedule.fromEntries((1..31).map { day ->
        val date = LocalDate.of(2027, 12, day)
        PreludeEntry(date, catalogue.foldOn(date, Hemisphere.NORTH).number)
    }, catalogue)
    private val available = (336..366).toSet()

    @Test fun `Prelude has one global fold on December first and last`() {
        assertEquals(336, schedule.foldOn(LocalDate.of(2027, 12, 1)))
        assertEquals(366, schedule.foldOn(LocalDate.of(2027, 12, 31)))
        assertNull(schedule.foldOn(LocalDate.of(2028, 1, 1)))
        assertEquals(31, schedule.entries.map { it.foldNumber }.distinct().size)
    }

    @Test fun `Prelude is manual and free with honest missing content`() {
        val first = ActivePage(2027, 336, PreludeSchedule.START)
        assertEquals(first, schedule.select(PreludeSchedule.START.plusDays(1), available, first, false).active)
        assertEquals(337, schedule.select(PreludeSchedule.START.plusDays(1), available, first, true).active!!.foldNumber)
        val missing = schedule.select(PreludeSchedule.START.plusDays(1), setOf(336), first, true)
        assertEquals(first, missing.active)
        assertEquals(337, missing.expectedFoldNumber)
        assertEquals(PageStatus.UPDATE_REQUIRED, missing.status)
    }

    @Test fun `January first never changes a free Prelude wallpaper automatically`() {
        val old = ActivePage(2027, 366, PreludeSchedule.END)
        val date = LocalDate.of(2028, 1, 1)
        val frozen = PreludeSchedule.retainAfterPrelude(date, old, available, false, false)
        assertEquals(old, frozen!!.active)
        assertEquals(PageStatus.FROZEN_FREE, frozen.status)
        assertNull(PreludeSchedule.retainAfterPrelude(date, old, available, true, false))
        val turned = DailyPageSelector.select(catalogue, 2028, date, Hemisphere.SOUTH, RotationMode.ALMANAC,
            Entitlements(), (1..366).toSet(), old, true, 1L)
        assertEquals(2028, turned.active!!.editionYear)
        assertEquals(1, turned.active!!.foldNumber)
    }

    @Test fun `owner of current Edition may automatically leave Prelude`() {
        val old = ActivePage(2027, 366, PreludeSchedule.END)
        assertNull(PreludeSchedule.retainAfterPrelude(LocalDate.of(2028, 1, 1), old, available, false, true))
    }

    @Test fun `Prelude book never reveals future days or invents missed opens`() {
        val pages = schedule.pages(catalogue, PreludeSchedule.START.plusDays(1), emptySet())
        assertNull(pages[0].fold)
        assertEquals(YearBookStatus.MISSED, pages[0].status)
        assertEquals(337, pages[1].fold!!.number)
        assertTrue(pages.drop(2).all { it.status == YearBookStatus.FUTURE && it.fold == null })
    }

    @Test(expected = IllegalArgumentException::class) fun `partial Prelude manifest is rejected`() {
        PreludeSchedule.fromEntries(schedule.entries.dropLast(1), catalogue)
    }
}
