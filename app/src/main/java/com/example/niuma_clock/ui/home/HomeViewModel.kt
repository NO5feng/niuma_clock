package com.example.niuma_clock.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.niuma_clock.model.WorkConfig
import com.example.niuma_clock.storage.AccountSharedPreference
import com.example.niuma_clock.storage.HolidayManager
import com.example.niuma_clock.utils.Countdown
import com.example.niuma_clock.utils.WorkCalendar
import com.example.niuma_clock.utils.WorkMetrics
import com.example.niuma_clock.utils.WorkShift
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth

class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var tickerJob: Job? = null
    private var refreshJob: Job? = null
    private var snapshot: DaySnapshot? = null
    private var requestedDate: LocalDate? = null

    fun start() {
        if (tickerJob?.isActive == true) return
        refresh(LocalDate.now())
        tickerJob = viewModelScope.launch {
            while (isActive) {
                val now = LocalDateTime.now()
                val today = now.toLocalDate()
                if (today != requestedDate) refresh(today)
                snapshot?.takeIf { it.date == today }?.let { publish(it, now.toLocalTime()) }
                delay(1000L - now.nano / 1_000_000)
            }
        }
    }

    fun stop() {
        tickerJob?.cancel()
        refreshJob?.cancel()
        tickerJob = null
        refreshJob = null
    }

    fun consumeError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun refresh(date: LocalDate) {
        requestedDate = date
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            val month = YearMonth.from(date)
            val config = AccountSharedPreference.loadWorkConfig()
            var days = HolidayManager.readAround(month)
            applyCalendar(date, config, WorkCalendar(days))
            for (target in listOf(month, month.plusMonths(1))) {
                val available = HolidayManager.ensureMonth(target)
                if (available) {
                    val updated = HolidayManager.readAround(month)
                    if (updated != days) {
                        days = updated
                        applyCalendar(date, config, WorkCalendar(days))
                    }
                } else if (target == month) {
                    _uiState.update { it.copy(errorMessage = "假日数据暂不可用，已按工作制估算") }
                }
            }
        }
    }

    private fun applyCalendar(date: LocalDate, config: WorkConfig, calendar: WorkCalendar) {
        val work = WorkMetrics.monthWork(date, config.userSystem, calendar)
        val shift = WorkShift.from(config)
        val isWorkDay = calendar.isWorkDay(date, config.userSystem)
        val holiday = calendar.daysUntilRest(date, false, config.userSystem)
        snapshot = DaySnapshot(
            date = date,
            salary = config.monthlySalary,
            workDays = work.totalDays,
            shift = shift,
            isWorkDay = isWorkDay,
            todayText = calendar.describe(date, config.userSystem),
            hourlyWage = WorkMetrics.hourlyRate(config.monthlySalary, work.totalDays, shift),
            holidayBeforeEnd = holiday,
            holidayAfterEnd = if (isWorkDay) calendar.daysUntilRest(date, true, config.userSystem)
                else holiday,
            daysUntilPayday = calendar.daysUntilPayday(date, config.paySalaryDay, config.userSystem),
            monthlyIncome = WorkMetrics.monthlyEarnedSalary(config.monthlySalary, work)
        ).also { publish(it, LocalTime.now()) }
    }

    private fun publish(day: DaySnapshot, now: LocalTime) {
        val reading = tickerReading(day.salary, day.shift, day.isWorkDay, now, day.workDays)
        val afterWork = day.shift?.let { now >= it.end } == true
        _uiState.update {
            it.copy(
                loading = false,
                todayText = day.todayText,
                hourlyWageText = day.hourlyWage,
                holidayText = (if (afterWork) day.holidayAfterEnd else day.holidayBeforeEnd)?.toString() ?: "-",
                paySalaryDayText = day.daysUntilPayday,
                monthlyIncomeText = day.monthlyIncome,
                earnedToday = reading.earnedToday,
                hoursLeft = reading.countdown.hoursLeft,
                minutesLeft = reading.countdown.minutesLeft,
                secondsLeft = reading.countdown.secondsLeft
            )
        }
    }

    private data class DaySnapshot(
        val date: LocalDate,
        val salary: Int,
        val workDays: Int,
        val shift: WorkShift?,
        val isWorkDay: Boolean,
        val todayText: String,
        val hourlyWage: String,
        val holidayBeforeEnd: Int?,
        val holidayAfterEnd: Int?,
        val daysUntilPayday: Int?,
        val monthlyIncome: String
    )

    internal data class TickerReading(val earnedToday: String, val countdown: Countdown)

    companion object {
        internal fun buildTickerState(
            config: WorkConfig,
            isWorkDay: Boolean,
            now: LocalTime,
            workDays: Int = config.workDays
        ): TickerReading = tickerReading(config.monthlySalary, WorkShift.from(config), isWorkDay, now, workDays)

        private fun tickerReading(
            salary: Int,
            shift: WorkShift?,
            isWorkDay: Boolean,
            now: LocalTime,
            workDays: Int
        ): TickerReading = TickerReading(
            earnedToday = WorkMetrics.earnedToday(salary, shift, now, isWorkDay, workDays),
            countdown = WorkMetrics.countdown(shift, now, isWorkDay)
        )
    }
}
