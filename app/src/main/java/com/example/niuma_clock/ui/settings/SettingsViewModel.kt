package com.example.niuma_clock.ui.settings

import androidx.lifecycle.ViewModel
import com.example.niuma_clock.model.WorkConfig
import com.example.niuma_clock.storage.AccountSharedPreference
import com.example.niuma_clock.storage.HolidayDay
import com.example.niuma_clock.storage.HolidayLocalStore
import com.example.niuma_clock.utils.WorkMetrics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

class SettingsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(buildState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun updateSalary(monthlySalary: Int) {
        AccountSharedPreference.setUserMonthlySalary(monthlySalary)
        reload()
    }

    fun updateWorkingTime(startTime: String, endTime: String) {
        AccountSharedPreference.setUserGoToWork(startTime)
        AccountSharedPreference.setUserAfterWork(endTime)
        reload()
    }

    fun updateSystem(userSystem: String) {
        AccountSharedPreference.setUserSystem(userSystem)
        reload()
    }

    fun updatePaySalaryDay(day: Int) {
        AccountSharedPreference.setPaySalaryDay(day)
        reload()
    }

    fun updateRestTime(restTime: Float) {
        AccountSharedPreference.setRestTime(restTime)
        reload()
    }

    private fun reload() {
        _uiState.value = buildState()
    }

    private fun buildState(): SettingsUiState {
        val previewDate = LocalDate.now()
        val config = WorkConfig(
            monthlySalary = AccountSharedPreference.getUserMonthlySalary(),
            workDays = AccountSharedPreference.getWorkDay(),
            startTime = AccountSharedPreference.getUserGoToWork().orEmpty(),
            endTime = AccountSharedPreference.getUserAfterWork().orEmpty(),
            restTimeHours = AccountSharedPreference.getRestTime(),
            userSystem = AccountSharedPreference.getUserSystem(),
            paySalaryDay = AccountSharedPreference.getPaySalaryDay()
        )
        val holidayDays = HolidayLocalStore.loadMonth(previewDate.year, previewDate.monthValue).orEmpty()
        return SettingsUiState(
            config = config,
            preview = buildPreviewState(
                config = config,
                previewDate = previewDate,
                holidayDays = holidayDays
            )
        )
    }

    companion object {
        internal fun buildPreviewState(
            config: WorkConfig,
            previewDate: LocalDate? = null,
            holidayDays: List<HolidayDay>? = null
        ): SettingsPreviewState {
            val estimatedWorkDays = if (previewDate != null) {
                WorkMetrics.estimatedWorkDays(config, previewDate, holidayDays.orEmpty())
            } else {
                config.workDays
            }
            val workDaySummary = if (previewDate != null) {
                "按本月预计 ${estimatedWorkDays} 天计薪（${config.userSystem.orEmpty()}）"
            } else {
                "按 ${config.workDays} 天计薪"
            }

            return SettingsPreviewState(
                hourlyWageText = WorkMetrics.hourlyRate(config, estimatedWorkDays),
                dailyWorkHoursText = WorkMetrics.formatDailyHours(WorkMetrics.dailyWorkHours(config)),
                workDaySummaryText = workDaySummary
            )
        }
    }
}
