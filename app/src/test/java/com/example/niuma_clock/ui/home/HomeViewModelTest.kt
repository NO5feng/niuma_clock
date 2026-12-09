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
        assertEquals(4, state.countdown.hoursLeft)
        assertEquals(0, state.countdown.minutesLeft)
        assertEquals(0, state.countdown.secondsLeft)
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
        assertEquals(0, state.countdown.hoursLeft)
        assertEquals(0, state.countdown.minutesLeft)
        assertEquals(0, state.countdown.secondsLeft)
    }

    @Test
    fun `home earnings stay in step across an entire workday`() {
        val config = WorkConfig(4200, 21, "9:00", "18:00", 1f, "双休", 5)
        val expected = listOf(
            LocalTime.of(8, 59, 59) to "0.00",
            LocalTime.of(9, 0, 1) to "0.01",
            LocalTime.of(9, 1) to "0.42",
            LocalTime.NOON to "75.00",
            LocalTime.of(12, 59, 59) to "75.00",
            LocalTime.of(13, 0, 1) to "75.01",
            LocalTime.of(18, 0) to "200.00",
            LocalTime.of(23, 0) to "200.00"
        )
        expected.forEach { (time, amount) ->
            assertEquals("home amount at $time", amount, HomeViewModel.buildTickerState(config, true, time).earnedToday)
        }
    }
}
