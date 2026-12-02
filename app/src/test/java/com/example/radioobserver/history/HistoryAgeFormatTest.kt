package com.example.radioobserver.history

import com.example.radioobserver.history.HistoryAgeFormat.HistoryAge
import com.example.radioobserver.history.HistoryAgeFormat.Unit
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * PREMIUM UI/UX V2 (2026-10-23): device-free tests for the pure, locale-neutral
 * history-age bucketing (the previous UI printed raw milliseconds such as 2,838,035).
 * Localized wording is resolved by Android plural resources in the UI layer.
 */
class HistoryAgeFormatTest {

    @Test
    fun `sub-minute ages are less than one minute and not approximate`() {
        val expected = HistoryAge(Unit.LESS_THAN_MINUTE, 0, approximate = false)
        assertEquals(expected, HistoryAgeFormat.bucket(0))
        assertEquals(expected, HistoryAgeFormat.bucket(30_000))
        assertEquals(expected, HistoryAgeFormat.bucket(59_999))
    }

    @Test
    fun `minutes round down without inventing precision`() {
        assertEquals(HistoryAge(Unit.MINUTES, 1, true), HistoryAgeFormat.bucket(60_000))
        // 2,838,035 ms is about 47.3 min: 47 minutes, never 48.
        assertEquals(HistoryAge(Unit.MINUTES, 47, true), HistoryAgeFormat.bucket(2_838_035))
        assertEquals(HistoryAge(Unit.MINUTES, 59, true), HistoryAgeFormat.bucket(3_599_999))
    }

    @Test
    fun `hours and days use the largest honest unit`() {
        assertEquals(HistoryAge(Unit.HOURS, 1, true), HistoryAgeFormat.bucket(3_600_000))
        assertEquals(HistoryAge(Unit.HOURS, 3, true), HistoryAgeFormat.bucket(3 * 3_600_000 + 1_000))
        assertEquals(HistoryAge(Unit.DAYS, 1, true), HistoryAgeFormat.bucket(86_400_000))
        assertEquals(HistoryAge(Unit.DAYS, 2, true), HistoryAgeFormat.bucket(2 * 86_400_000 + 999))
    }

    @Test
    fun `invalid negative ages are bounded honestly, never negative`() {
        val expected = HistoryAge(Unit.LESS_THAN_MINUTE, 0, approximate = false)
        assertEquals(expected, HistoryAgeFormat.bucket(-5_000))
        assertEquals(expected, HistoryAgeFormat.bucket(Long.MIN_VALUE))
    }

    @Test
    fun `very large ages are bounded honestly`() {
        val expected = HistoryAge(Unit.OVER_30_DAYS, 0, approximate = true)
        assertEquals(expected, HistoryAgeFormat.bucket(45 * 86_400_000L))
    }
}
