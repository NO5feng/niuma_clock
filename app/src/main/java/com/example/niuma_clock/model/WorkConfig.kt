package com.example.niuma_clock.model

data class WorkConfig(
    val monthlySalary: Int,
    val workDays: Int,
    val startTime: String,
    val endTime: String,
    val restTimeHours: Float,
    val userSystem: String?,
    val paySalaryDay: Int
)
