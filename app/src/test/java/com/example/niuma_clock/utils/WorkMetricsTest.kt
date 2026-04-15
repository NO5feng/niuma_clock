package com.example.niuma_clock.utils

import com.example.niuma_clock.model.WorkConfig
import com.example.niuma_clock.storage.HolidayDay
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class WorkMetricsTest {
    @Test
    fun `estimatedWorkDays counts makeup work day for double rest schedule`() {
        val workDays = WorkMetrics.estimatedWorkDays(
            config = WorkConfig(
                monthlySalary = 13440,
                workDays = 20,
                startTime = "9:00",
                endTime = "18:00",
                restTimeHours = 1f,
                userSystem = "双休",
                paySalaryDay = 5
            ),
            previewDate = LocalDate.of(2026, 4, 10),
            holidayDays = listOf(
                HolidayDay("2026-04-12", 2026, 4, 12, 2)
            )
        )

        assertEquals(23, workDays)
    }

    @Test
    fun `monthlyEarnedSalary counts saturday as workday for single rest schedule`() {
        val earnedSalary = WorkMetrics.monthlyEarnedSalary(
            config = WorkConfig(
                monthlySalary = 2600,
                workDays = 20,
                startTime = "9:00",
                endTime = "18:00",
                restTimeHours = 1f,
                userSystem = "单休",
                paySalaryDay = 5
            ),
            today = LocalDate.of(2026, 4, 6),
            holidayDays = emptyList()
        )

        assertEquals("400.00", earnedSalary)
    }
}
