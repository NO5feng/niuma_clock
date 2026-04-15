package com.example.niuma_clock.ui.home

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.niuma_clock.model.WorkConfig
import com.example.niuma_clock.storage.AccountSharedPreference
import com.example.niuma_clock.storage.HolidayLocalStore
import com.example.niuma_clock.storage.HolidayManager
import com.example.niuma_clock.utils.HolidayRules
import com.example.niuma_clock.utils.HolidayUtils
import com.example.niuma_clock.utils.WorkMetrics
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

@RequiresApi(Build.VERSION_CODES.O)
class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var tickerJob: Job? = null

    init {
        refresh()
        startTicker()
    }

    fun refresh(today: LocalDate = LocalDate.now()) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true) }
            var errorMessage: String? = null
            val currentMonth = today.monthValue

            try {
                HolidayManager.ensureMonthCached(today.year, currentMonth)
            } catch (e: Exception) {
                errorMessage = e.message ?: "加载失败"
                HolidayLocalStore.loadMonth(today.year, currentMonth)
            }

            val config = currentConfig()
            val holidayDays = HolidayLocalStore.loadMonth(today.year, today.monthValue).orEmpty()
            val estimatedWorkDays = WorkMetrics.estimatedWorkDays(config, today, holidayDays)
            _uiState.update {
                it.copy(
                    loading = false,
                    todayText = HolidayUtils.getDayDescription(),
                    hourlyWageText = WorkMetrics.hourlyRate(config, estimatedWorkDays),
                    holidayText = HolidayUtils.getNextHolidayDaysStr(),
                    paySalaryDayText = HolidayUtils.daysUntilSalary(),
                    monthlyIncomeText = WorkMetrics.monthlyEarnedSalary(config, today, holidayDays),
                    errorMessage = errorMessage
                )
            }
            updateTicker(now = LocalTime.now(), today = today)
        }
    }

    fun consumeError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (isActive) {
                updateTicker(now = LocalTime.now(), today = LocalDate.now())
                delay(1000)
            }
        }
    }

    private fun updateTicker(now: LocalTime, today: LocalDate) {
        val config = currentConfig()
        val holidayDays = HolidayLocalStore.loadMonth(today.year, today.monthValue).orEmpty()
        val estimatedWorkDays = WorkMetrics.estimatedWorkDays(config, today, holidayDays)
        val dayStatus = HolidayManager.getDayFromCache(today)?.status
        val isWorkDay = HolidayRules.isWorkDay(dayStatus, today.dayOfWeek.value, config.userSystem)
        val tickerState = buildTickerState(config, isWorkDay, now, estimatedWorkDays)

        _uiState.update {
            it.copy(
                earnedToday = tickerState.earnedToday,
                hoursLeft = tickerState.hoursLeft,
                minutesLeft = tickerState.minutesLeft,
                secondsLeft = tickerState.secondsLeft,
                hourlyWageText = WorkMetrics.hourlyRate(config, estimatedWorkDays)
            )
        }
    }

    private fun currentConfig(): WorkConfig {
        return WorkConfig(
            monthlySalary = AccountSharedPreference.getUserMonthlySalary(),
            workDays = AccountSharedPreference.getWorkDay(),
            startTime = AccountSharedPreference.getUserGoToWork().orEmpty(),
            endTime = AccountSharedPreference.getUserAfterWork().orEmpty(),
            restTimeHours = AccountSharedPreference.getRestTime(),
            userSystem = AccountSharedPreference.getUserSystem(),
            paySalaryDay = AccountSharedPreference.getPaySalaryDay()
        )
    }

    companion object {
        internal fun buildTickerState(
            config: WorkConfig,
            isWorkDay: Boolean,
            now: LocalTime,
            workDays: Int = config.workDays
        ): HomeUiState {
            val countdown = WorkMetrics.countdown(config, now, isWorkDay)
            return HomeUiState(
                earnedToday = WorkMetrics.earnedToday(config, now, isWorkDay, workDays),
                hoursLeft = countdown.hoursLeft,
                minutesLeft = countdown.minutesLeft,
                secondsLeft = countdown.secondsLeft
            )
        }
    }
}
