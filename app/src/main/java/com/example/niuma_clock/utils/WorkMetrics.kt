package com.example.niuma_clock.utils

import com.example.niuma_clock.model.WorkConfig
import com.example.niuma_clock.storage.HolidayDay
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.util.Locale

data class Countdown(
    val hoursLeft: Int = 0,
    val minutesLeft: Int = 0,
    val secondsLeft: Int = 0
) {
    companion object {
        internal fun fromSeconds(seconds: Long): Countdown {
            val remaining = seconds.coerceAtLeast(0)
            return Countdown(
                (remaining / 3600).toInt(),
                ((remaining % 3600) / 60).toInt(),
                (remaining % 60).toInt()
            )
        }
    }
}

internal data class MonthlyWork(val totalDays: Int, val completedDays: Int)

object WorkMetrics {
    fun parseTime(value: String): LocalTime? = WorkShift.parse(value)

    fun dailyWorkHours(config: WorkConfig): Double =
        (WorkShift.from(config)?.paidSeconds ?: 0L) / 3600.0

    fun hourlyRate(config: WorkConfig, workDays: Int = config.workDays): String =
        hourlyRate(config.monthlySalary, workDays, WorkShift.from(config))

    internal fun hourlyRate(salary: Int, workDays: Int, shift: WorkShift?): String {
        val seconds = shift?.paidSeconds ?: 0
        if (seconds <= 0 || workDays <= 0) return "0.00"
        return formatMoney(dailySalary(salary, workDays) * 3600 / seconds)
    }

    internal fun monthWork(
        today: LocalDate,
        userSystem: String?,
        calendar: WorkCalendar
    ): MonthlyWork {
        val month = YearMonth.from(today)
        var days = 0
        var completed = 0
        for (day in 1..month.lengthOfMonth()) {
            if (calendar.isWorkDay(month.atDay(day), userSystem)) {
                days++
                if (day < today.dayOfMonth) completed++
            }
        }
        return MonthlyWork(days, completed)
    }

    fun estimatedWorkDays(config: WorkConfig, previewDate: LocalDate, holidayDays: List<HolidayDay> = emptyList()): Int =
        monthWork(previewDate, config.userSystem, WorkCalendar(holidayDays)).totalDays

    fun monthlyEarnedSalary(config: WorkConfig, today: LocalDate, holidayDays: List<HolidayDay> = emptyList()): String =
        monthlyEarnedSalary(config.monthlySalary, monthWork(today, config.userSystem, WorkCalendar(holidayDays)))

    internal fun monthlyEarnedSalary(salary: Int, work: MonthlyWork): String =
        formatMoney(dailySalary(salary, work.totalDays) * work.completedDays)

    fun earnedToday(
        config: WorkConfig,
        now: LocalTime,
        isWorkDay: Boolean,
        workDays: Int = config.workDays
    ): String = earnedToday(config.monthlySalary, WorkShift.from(config), now, isWorkDay, workDays)

    internal fun earnedToday(salary: Int, shift: WorkShift?, now: LocalTime, isWorkDay: Boolean, workDays: Int): String {
        if (!isWorkDay || shift == null || shift.paidSeconds == 0L) return "0.00"
        return formatMoney(dailySalary(salary, workDays) * shift.workSecondsAt(now) / shift.paidSeconds)
    }

    fun countdown(config: WorkConfig, now: LocalTime, isWorkDay: Boolean): Countdown =
        countdown(WorkShift.from(config), now, isWorkDay)

    internal fun countdown(shift: WorkShift?, now: LocalTime, isWorkDay: Boolean): Countdown =
        if (!isWorkDay || shift == null) Countdown()
        else Countdown.fromSeconds(Duration.between(now, shift.end).seconds)

    fun formatDailyHours(hours: Double): String = String.format(Locale.getDefault(), "%.1f 小时", hours)

    private fun dailySalary(salary: Int, workDays: Int): Double =
        if (workDays > 0) salary.coerceAtLeast(0).toDouble() / workDays else 0.0

    // The digit roller parses this value back as a number; keep its decimal separator stable.
    private fun formatMoney(value: Double): String = String.format(Locale.ROOT, "%.2f", value)
}
