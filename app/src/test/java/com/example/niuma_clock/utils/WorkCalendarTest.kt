package com.example.niuma_clock.utils

import com.example.niuma_clock.storage.HolidayDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class WorkCalendarTest {
    @Test fun `payday rolls forward if weekend adjustment already passed`() {
        val calendar = WorkCalendar(listOf(HolidayDay("2026-04-05", 2026, 4, 5, 1)))
        assertEquals(0, calendar.daysUntilPayday(LocalDate.of(2026, 4, 3), 5, "双休"))
        assertEquals(31, calendar.daysUntilPayday(LocalDate.of(2026, 4, 4), 5, "双休"))
    }

    @Test fun `payday caps to last day of month`() {
        val calendar = WorkCalendar(emptyList())
        assertEquals(2, calendar.daysUntilPayday(LocalDate.of(2025, 2, 26), 31, "双休"))
    }

    @Test fun `official holiday and makeup override weekend fallback`() {
        val calendar = WorkCalendar(listOf(
            HolidayDay("2026-04-04", 2026, 4, 4, 2),
            HolidayDay("2026-04-06", 2026, 4, 6, 3)
        ))
        assertEquals(2, calendar.daysUntilRest(LocalDate.of(2026, 4, 3), false, "双休"))
        assertEquals(0, calendar.daysUntilPayday(LocalDate.of(2026, 4, 4), 6, "双休"))
    }

    @Test fun `dates in different months do not override each other`() {
        val calendar = WorkCalendar(listOf(
            HolidayDay("2026-05-01", 2026, 5, 1, 3),
            HolidayDay("2026-06-01", 2026, 6, 1, 0),
            HolidayDay("bad", 2026, 6, 31, 3)
        ))
        assertEquals(false, calendar.isWorkDay(LocalDate.of(2026, 5, 1), "双休"))
        assertEquals(true, calendar.isWorkDay(LocalDate.of(2026, 6, 1), "双休"))
    }

    @Test fun `offline forecast uses work system and can omit unknown rest date`() {
        val friday = LocalDate.of(2026, 4, 3)
        val calendar = WorkCalendar(emptyList())
        assertEquals(1, calendar.daysUntilRest(friday, false, "双休"))
        assertEquals(2, calendar.daysUntilRest(friday, false, "单休"))
        assertNull(calendar.daysUntilRest(friday, false, "核动力牛马"))
    }
}
