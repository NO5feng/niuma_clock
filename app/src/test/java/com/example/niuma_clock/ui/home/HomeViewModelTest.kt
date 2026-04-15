package com.example.niuma_clock.ui.home

import com.example.niuma_clock.model.WorkConfig
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime

class HomeViewModelTest {
    @Test
    fun `buildTickerState returns earned salary and countdown for work day`() {
        val state = HomeViewModel.buildTickerState(
            config = WorkConfig(
                monthlySalary = 4200,
                workDays = 21,
                startTime = "9:00",
                endTime = "18:00",
                restTimeHours = 1f,
                userSystem = "双休",
                paySalaryDay = 5
            ),
            isWorkDay = true,
            now = LocalTime.of(14, 0)
        )

        assertEquals("100.00", state.earnedToday)
        assertEquals(4, state.hoursLeft)
        assertEquals(0, state.minutesLeft)
        assertEquals(0, state.secondsLeft)
    }

    @Test
    fun `buildTickerState zeroes values on rest day`() {
        val state = HomeViewModel.buildTickerState(
            config = WorkConfig(
                monthlySalary = 4200,
                workDays = 21,
                startTime = "9:00",
                endTime = "18:00",
                restTimeHours = 1f,
                userSystem = "双休",
                paySalaryDay = 5
            ),
            isWorkDay = false,
            now = LocalTime.of(14, 0)
        )

        assertEquals("0.00", state.earnedToday)
        assertEquals(0, state.hoursLeft)
        assertEquals(0, state.minutesLeft)
        assertEquals(0, state.secondsLeft)
    }
}
