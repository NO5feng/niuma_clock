package com.example.niuma_clock.utils

import com.example.niuma_clock.model.WorkConfig
import com.example.niuma_clock.storage.HolidayDay
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.YearMonth
import java.util.Locale

data class Countdown(
    val hoursLeft: Int = 0,
    val minutesLeft: Int = 0,
    val secondsLeft: Int = 0
)

object WorkMetrics {
    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("H:mm")

    fun parseTime(value: String): LocalTime? {
        return try {
            LocalTime.parse(value, timeFormatter)
        } catch (_: Exception) {
            null
        }
    }

    fun dailyWorkHours(config: WorkConfig): Double {
        val startTime = parseTime(config.startTime) ?: return 0.0
        val endTime = parseTime(config.endTime) ?: return 0.0
        val totalHours = Duration.between(startTime, endTime).toMinutes().toDouble() / 60.0
        return (totalHours - config.restTimeHours).coerceAtLeast(0.0)
    }

    fun hourlyRate(config: WorkConfig, workDays: Int = config.workDays): String {
        val dailyHours = dailyWorkHours(config)
        if (dailyHours <= 0.0 || workDays <= 0) return "0.00"

        val dailySalary = config.monthlySalary.toDouble() / workDays
        return formatMoney(dailySalary / dailyHours)
    }

    fun estimatedWorkDays(
        config: WorkConfig,
        previewDate: LocalDate,
        holidayDays: List<HolidayDay> = emptyList()
    ): Int {
        val holidayStatusByDay = holidayDays.associateBy({ it.day }, { it.status })
        val month = YearMonth.of(previewDate.year, previewDate.monthValue)

        return (1..month.lengthOfMonth()).count { day ->
            val date = month.atDay(day)
            HolidayRules.isWorkDay(
                dayStatus = holidayStatusByDay[day],
                weekday = date.dayOfWeek.value,
                userSystem = config.userSystem
            )
        }
    }

    fun monthlyEarnedSalary(
        config: WorkConfig,
        today: LocalDate,
        holidayDays: List<HolidayDay> = emptyList()
    ): String {
        val totalWorkDays = estimatedWorkDays(config, today, holidayDays)
        if (totalWorkDays <= 0) return "0.00"

        val holidayStatusByDay = holidayDays.associateBy({ it.day }, { it.status })
        val passedWorkDays = (1 until today.dayOfMonth).count { day ->
            val date = today.withDayOfMonth(day)
            HolidayRules.isWorkDay(
                dayStatus = holidayStatusByDay[day],
                weekday = date.dayOfWeek.value,
                userSystem = config.userSystem
            )
        }

        val dailySalary = config.monthlySalary.toDouble() / totalWorkDays
        return formatMoney(dailySalary * passedWorkDays)
    }

    fun earnedToday(
        config: WorkConfig,
        now: LocalTime,
        isWorkDay: Boolean,
        workDays: Int = config.workDays
    ): String {
        if (!isWorkDay || workDays <= 0) return "0.00"

        val startTime = parseTime(config.startTime) ?: return "0.00"
        val endTime = parseTime(config.endTime) ?: return "0.00"
        val dailyHours = dailyWorkHours(config)
        if (dailyHours <= 0.0) return "0.00"

        val workedHours = HolidayRules.calculateWorkedHours(startTime, now, config.restTimeHours)
        val dailySalary = config.monthlySalary.toDouble() / workDays
        val earned = if (workedHours > 0) dailySalary / dailyHours * workedHours else 0.0
        return formatMoney(earned)
    }

    fun countdown(config: WorkConfig, now: LocalTime, isWorkDay: Boolean): Countdown {
        if (!isWorkDay) return Countdown()

        val endTime = parseTime(config.endTime) ?: return Countdown()
        val remaining = Duration.between(now, endTime)
        if (remaining.isNegative) return Countdown()

        val secs = remaining.seconds
        return Countdown(
            hoursLeft = (secs / 3600).toInt(),
            minutesLeft = ((secs % 3600) / 60).toInt(),
            secondsLeft = (secs % 60).toInt()
        )
    }

    fun formatDailyHours(hours: Double): String {
        return String.format(Locale.getDefault(), "%.1f 小时", hours)
    }

    private fun formatMoney(value: Double): String {
        return String.format(Locale.getDefault(), "%.2f", value)
    }
}
