package com.example.radioobserver.history

/**
 * PREMIUM UI/UX V2 (2026-10-23): pure, host-tested human-friendly age bucketing
 * for HISTORY records. The stored raw millisecond age (e.g. 2,838,035) was
 * technically honest but unreadable on the history detail screen.
 *
 * The formatter is locale-neutral: it returns a [HistoryAge] value and the UI layer
 * turns it into localized text with Android plural resources.
 *
 * Rules (all pure, no android imports):
 *  - It is the age AT RECORDING TIME ("Age at recording time"), never the present
 *    elapsed time; the caller labels it accordingly.
 *  - Never fabricates precision: rounds DOWN and flags the value as approximate.
 *  - Never negative; null/unknown stays the caller's "Unknown".
 */
object HistoryAgeFormat {

    enum class Unit { LESS_THAN_MINUTE, MINUTES, HOURS, DAYS, OVER_30_DAYS }

    /** [count] is 0 for units that carry no number. [approximate] is false below one minute. */
    data class HistoryAge(val unit: Unit, val count: Int, val approximate: Boolean)

    fun bucket(ageMs: Long): HistoryAge = when {
        ageMs < MINUTE_MS -> HistoryAge(Unit.LESS_THAN_MINUTE, 0, approximate = false)
        ageMs < HOUR_MS -> HistoryAge(Unit.MINUTES, (ageMs / MINUTE_MS).toInt(), approximate = true)
        ageMs < DAY_MS -> HistoryAge(Unit.HOURS, (ageMs / HOUR_MS).toInt(), approximate = true)
        ageMs < 30 * DAY_MS -> HistoryAge(Unit.DAYS, (ageMs / DAY_MS).toInt(), approximate = true)
        else -> HistoryAge(Unit.OVER_30_DAYS, 0, approximate = true)
    }

    const val MINUTE_MS = 60_000L
    const val HOUR_MS = 3_600_000L
    const val DAY_MS = 86_400_000L
}
