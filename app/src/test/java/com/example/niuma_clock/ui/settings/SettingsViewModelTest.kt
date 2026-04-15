package com.example.niuma_clock.ui.settings

import com.example.niuma_clock.model.WorkConfig
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class SettingsViewModelTest {
    @Test
    fun `buildPreviewState returns hourly wage and daily work hours`() {
        val preview = SettingsViewModel.buildPreviewState(
            config = WorkConfig(
                monthlySalary = 4200,
                workDays = 21,
                startTime = "9:00",
                endTime = "18:00",
                restTimeHours = 1f,
                userSystem = "双休",
                paySalaryDay = 5
            )
        )

        assertEquals("25.00", preview.hourlyWageText)
        assertEquals("8.0 小时", preview.dailyWorkHoursText)
        assertEquals("按 21 天计薪", preview.workDaySummaryText)
    }

    @Test
    fun `buildPreviewState recalculates hourly wage and workday summary when system changes`() {
        val preview = SettingsViewModel.buildPreviewState(
            config = WorkConfig(
                monthlySalary = 4200,
                workDays = 21,
                startTime = "9:00",
                endTime = "18:00",
                restTimeHours = 1f,
                userSystem = "单休",
                paySalaryDay = 5
            ),
            previewDate = LocalDate.of(2026, 4, 10),
            holidayDays = emptyList()
        )

        assertEquals("20.19", preview.hourlyWageText)
        assertEquals("按本月预计 26 天计薪（单休）", preview.workDaySummaryText)
    }
}
