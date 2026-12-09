package com.example.niuma_clock.utils

import com.example.niuma_clock.model.WorkConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalTime
import java.util.Locale

class WorkShiftTest {
    private val config = WorkConfig(4200, 21, "9:00", "18:00", 1f, "双休", 5)

    @Test fun `pay increases by the second but never exceeds daily pay`() {
        assertEquals("0.01", WorkMetrics.earnedToday(config, LocalTime.of(9, 0, 1), true))
        assertEquals("200.00", WorkMetrics.earnedToday(config, LocalTime.of(22, 0), true))
        assertEquals("0.00", WorkMetrics.earnedToday(config, LocalTime.of(8, 0), true))
    }

    @Test fun `paid work is flat during the break`() {
        assertEquals("75.00", WorkMetrics.earnedToday(config, LocalTime.of(12, 0), true))
        assertEquals("75.00", WorkMetrics.earnedToday(config, LocalTime.of(12, 59), true))
        assertEquals("75.00", WorkMetrics.earnedToday(config, LocalTime.of(13, 0), true))
    }

    @Test fun `only overlapping lunch reduces scheduled hours`() {
        val afternoon = config.copy(startTime = "12:30", endTime = "15:00", restTimeHours = 2f)
        assertEquals(1.0, WorkMetrics.dailyWorkHours(afternoon), 0.0)
        assertEquals("0.00", WorkMetrics.earnedToday(afternoon, LocalTime.of(12, 45), true))
        assertEquals(3.0, WorkMetrics.dailyWorkHours(config.copy(endTime = "12:00")), 0.0)
    }

    @Test fun `invalid and reversed times do not yield misleading values`() {
        assertNull(WorkMetrics.parseTime("24:00"))
        assertNull(WorkMetrics.parseTime("9:60"))
        assertEquals(Countdown(), WorkMetrics.countdown(config.copy(endTime = "8:00"), LocalTime.of(7, 0), true))
        assertEquals("0.00", WorkMetrics.hourlyRate(config.copy(startTime = "invalid")))
        assertEquals("0.00", WorkMetrics.hourlyRate(config.copy(workDays = 0)))
    }

    @Test fun `money remains readable by digit roller under a comma locale`() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY)
            assertEquals("25.00", WorkMetrics.hourlyRate(config))
            assertEquals(100.0, WorkMetrics.earnedToday(config, LocalTime.of(14, 0), true).toDouble(), 0.0)
        } finally {
            Locale.setDefault(previous)
        }
    }
}
