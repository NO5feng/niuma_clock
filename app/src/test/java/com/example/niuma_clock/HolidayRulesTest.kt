package com.example.niuma_clock

import com.example.niuma_clock.utils.HolidayRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class HolidayRulesTest {
    @Test
    fun `nuclear work mode string with suffix is treated as always work unless national holiday`() {
        assertTrue(
            HolidayRules.isWorkDay(
                dayStatus = 1,
                weekday = 6,
                userSystem = "核动力牛马 (不休息)"
            )
        )
    }

    @Test
    fun `worked hours keeps half hour lunch break`() {
        val workedHours = HolidayRules.calculateWorkedHours(
            startTime = LocalTime.of(9, 0),
            now = LocalTime.of(14, 0),
            restHours = 1.5f
        )

        assertEquals(3.5, workedHours, 0.0001)
    }

    @Test
    fun `next month handles december rollover`() {
        assertEquals(2026 to 1, HolidayRules.nextMonth(2025, 12))
        assertEquals(2025 to 11, HolidayRules.previousMonth(2025, 12))
    }

    @Test
    fun `nuclear work mode salary day only skips national holiday`() {
        assertFalse(
            HolidayRules.isSalaryHoliday(
                isCountryHoliday = false,
                weekday = 7,
                userSystem = "核动力牛马 (不休息)"
            )
        )
        assertTrue(
            HolidayRules.isSalaryHoliday(
                isCountryHoliday = true,
                weekday = 3,
                userSystem = "核动力牛马 (不休息)"
            )
        )
    }

    @Test
    fun `single rest schedule treats saturday weekend status as workday`() {
        assertTrue(
            HolidayRules.isWorkDay(
                dayStatus = 1,
                weekday = 6,
                userSystem = "单休"
            )
        )
        assertFalse(
            HolidayRules.isRestDay(
                dayStatus = 1,
                weekday = 6,
                userSystem = "单休"
            )
        )
    }
}
