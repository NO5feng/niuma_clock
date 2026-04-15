package com.example.niuma_clock.utils

import java.time.Duration
import java.time.LocalTime
import java.time.YearMonth
import kotlin.math.roundToLong

object HolidayRules {
    private const val SYSTEM_TWO_DAY_OFF = "双休"
    private const val SYSTEM_SINGLE_DAY_OFF = "单休"
    private const val SYSTEM_ALWAYS_WORK = "核动力牛马 (不休息)"

    fun normalizeUserSystem(userSystem: String?): String {
        return when {
            userSystem.isNullOrBlank() -> SYSTEM_TWO_DAY_OFF
            userSystem.startsWith("核动力牛马") -> SYSTEM_ALWAYS_WORK
            userSystem == SYSTEM_SINGLE_DAY_OFF -> SYSTEM_SINGLE_DAY_OFF
            else -> SYSTEM_TWO_DAY_OFF
        }
    }

    fun isRestDay(dayStatus: Int, weekday: Int, userSystem: String?): Boolean {
        return !isWorkDay(dayStatus, weekday, userSystem)
    }

    fun isSalaryHoliday(isCountryHoliday: Boolean?, weekday: Int, userSystem: String?): Boolean {
        return when (normalizeUserSystem(userSystem)) {
            SYSTEM_TWO_DAY_OFF -> isCountryHoliday ?: (weekday == 6 || weekday == 7)
            SYSTEM_SINGLE_DAY_OFF -> isCountryHoliday ?: (weekday == 7)
            SYSTEM_ALWAYS_WORK -> isCountryHoliday ?: false
            else -> isCountryHoliday ?: (weekday == 6 || weekday == 7)
        }
    }

    fun isWorkDay(dayStatus: Int?, weekday: Int, userSystem: String?): Boolean {
        return when (normalizeUserSystem(userSystem)) {
            SYSTEM_TWO_DAY_OFF -> when (dayStatus) {
                0, 2 -> true
                1, 3 -> false
                else -> weekday in 1..5
            }

            SYSTEM_SINGLE_DAY_OFF -> when (dayStatus) {
                0, 2 -> true
                1 -> weekday != 7
                3 -> false
                else -> weekday != 7
            }

            SYSTEM_ALWAYS_WORK -> dayStatus != 3
            else -> when (dayStatus) {
                0, 2 -> true
                1, 3 -> false
                else -> weekday in 1..5
            }
        }
    }

    fun calculateWorkedHours(
        startTime: LocalTime,
        now: LocalTime,
        restHours: Float,
        lunchStart: LocalTime = LocalTime.of(12, 0)
    ): Double {
        val restMinutes = (restHours * 60).roundToLong().coerceAtLeast(0)
        val lunchEnd = lunchStart.plusMinutes(restMinutes)
        val rawWorkedMinutes = Duration.between(startTime, now).toMinutes().coerceAtLeast(0)

        val effectiveWorkedMinutes = when {
            now.isBefore(lunchStart) -> rawWorkedMinutes
            now.isBefore(lunchEnd) -> Duration.between(startTime, lunchStart).toMinutes()
            else -> rawWorkedMinutes - restMinutes
        }

        return effectiveWorkedMinutes.toDouble() / 60.0
    }

    fun nextMonth(year: Int, month: Int): Pair<Int, Int> {
        val next = YearMonth.of(year, month).plusMonths(1)
        return next.year to next.monthValue
    }

    fun previousMonth(year: Int, month: Int): Pair<Int, Int> {
        val previous = YearMonth.of(year, month).minusMonths(1)
        return previous.year to previous.monthValue
    }
}
