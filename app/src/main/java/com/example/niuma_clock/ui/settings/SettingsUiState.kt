package com.example.niuma_clock.ui.settings

import com.example.niuma_clock.model.WorkConfig

data class SettingsPreviewState(
    val hourlyWageText: String = "0.00",
    val dailyWorkHoursText: String = "0.0 小时",
    val workDaySummaryText: String = "按 0 天计薪",
)

data class SettingsUiState(
    val config: WorkConfig = WorkConfig(
        monthlySalary = 3000,
        workDays = 20,
        startTime = "9:00",
        endTime = "18:00",
        restTimeHours = 2.0f,
        userSystem = "双休",
        paySalaryDay = 5
    ),
    val preview: SettingsPreviewState = SettingsPreviewState(),
) {
    val moneyText: String get() = config.monthlySalary.toString()
    val dateText: String get() = "${config.startTime} - ${config.endTime}"
    val systemText: String get() = config.userSystem.orEmpty()
    val paySalaryDay: Int get() = config.paySalaryDay
    val restTimeText: String get() = config.restTimeHours.toString()
}
