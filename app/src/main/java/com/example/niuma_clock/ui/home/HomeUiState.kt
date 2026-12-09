package com.example.niuma_clock.ui.home

data class HomeUiState(
    val loading: Boolean = true,
    val todayText: String = "",
    val hourlyWageText: String = "0.00",
    val holidayText: String = "-",
    val paySalaryDayText: Int? = null,
    val monthlyIncomeText: String = "0.00",
    val earnedToday: String = "0.00",
    val hoursLeft: Int = 0,
    val minutesLeft: Int = 0,
    val secondsLeft: Int = 0,
    val errorMessage: String? = null,
)
