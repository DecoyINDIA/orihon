package com.orihon.core

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class PageTurnTest {
    private val catalogue = catalogueFixture()
    private val first = LocalDate.of(2028, 1, 1)
    private val active = ActivePage(2028, 1, first)
    private val all = (1..366).toSet()
    private fun select(
        date: LocalDate = first.plusDays(1),
        available: Set<Int> = all,
        activePage: ActivePage? = active,
        mode: RotationMode = RotationMode.ALMANAC,
    ) = DailyPageSelector.select(
        catalogue, 2028, date, Hemisphere.NORTH, mode,
        available, activePage, 9L,
    )

    @Test fun `wallpaper automatically selects the next day`() {
        assertEquals(PageStatus.READY, select().status)
        assertEquals(2, select().active!!.foldNumber)
    }
    @Test fun `almanac wraps from December to January after the catalogue year`() {
        assertEquals(366, select(date = LocalDate.of(2029, 12, 31)).active!!.foldNumber)
        val result = select(date = LocalDate.of(2030, 1, 1))
        assertEquals(RotationMode.ALMANAC, result.mode)
        assertEquals(2028, result.active!!.editionYear)
        assertEquals(1, result.active.foldNumber)
    }
    @Test fun `midyear install can use the current date before the catalogue year`() {
        val installDate = LocalDate.of(2026, 7, 8)
        val result = select(date = installDate, activePage = null)
        assertEquals(PageStatus.READY, result.status)
        assertEquals(catalogue.foldOn(installDate, Hemisphere.NORTH).number, result.active!!.foldNumber)
        assertEquals(installDate, result.active.selectedOn)
    }
    @Test fun `missing asset keeps actual old label separate from expected fold`() {
        val result = select(available = setOf(1))
        assertEquals(PageStatus.UPDATE_REQUIRED, result.status)
        assertEquals(1, result.active!!.foldNumber)
        assertEquals(2, result.expectedFoldNumber)
        assertTrue(result.needsUpdate)
    }
    @Test fun `no available content returns explicit empty state`() {
        val result = select(available = emptySet(), activePage = null)
        assertNull(result.active)
        assertEquals(PageStatus.NO_CONTENT, result.status)
        assertEquals(2, result.expectedFoldNumber)
    }
    @Test fun `wallpaper can select the Shuffle deck`() {
        val result = select(mode = RotationMode.SHUFFLE)
        assertEquals(RotationMode.SHUFFLE, result.mode)
        assertEquals(result.active!!.foldNumber, result.shuffleState!!.lastFoldNumber)
    }
}
