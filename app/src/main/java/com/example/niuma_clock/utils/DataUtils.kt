package com.example.niuma_clock.utils

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import com.example.niuma_clock.storage.AccountSharedPreference
import com.example.niuma_clock.storage.HolidayDay
import com.example.niuma_clock.storage.HolidayLocalStore
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale


object HolidayUtils {
    private val monthNames = arrayOf(
        "一月", "二月", "三月", "四月", "五月", "六月",
        "七月", "八月", "九月", "十月", "十一月", "十二月"
    )

    @RequiresApi(Build.VERSION_CODES.O)
    fun getDayDescription(): String {
        val date = LocalDate.now()
        val year = date.year
        val month = date.monthValue
        val day = date.dayOfMonth

        if (!HolidayLocalStore.hasMonth(year, month)) {
            return "${monthNames[month - 1]} $day ${date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.CHINA)} (无数据)"
        }

        val days = HolidayLocalStore.loadMonth(year, month)
            ?: return "${monthNames[month - 1]} $day (解析失败)"
        val dayInfo = days.find { it.date == date.toString() }

        val week = when (date.dayOfWeek.value) {
            1 -> "周一"
            2 -> "周二"
            3 -> "周三"
            4 -> "周四"
            5 -> "周五"
            6 -> "周六"
            7 -> "周日"
            else -> ""
        }

        val statusStr = when (dayInfo?.status) {
            0 -> "工作日"
            1 -> "周末休息日"
            2 -> "补班"
            3 -> "法定节假日"
            else -> "未知"
        }

        return "${monthNames[month - 1]} $day $week $statusStr"
    }

    /**
     * 获取下一个假期距离今天的天数字符串
     * @return 例如 "0" 表示今天是假期，"2" 表示还有两天，查询不到时返回 "-"
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun getNextHolidayDaysStr(): String {
        val today = LocalDate.now()
        val nowTime = LocalTime.now()

        val endTimeStr = AccountSharedPreference.getUserAfterWork()
        val formatter = DateTimeFormatter.ofPattern("H:mm")
        val endTime = try { LocalTime.parse(endTimeStr, formatter) } catch (e: Exception) { null }

        // 如果已经下班，从明天开始算
        val startDate = if (endTime != null && nowTime.isAfter(endTime)) {
            today.plusDays(1)
        } else {
            today
        }

        val currentMonthDays = HolidayLocalStore.loadMonth(startDate.year, startDate.monthValue)
        val nextMonthDays = HolidayLocalStore.loadMonth(startDate.year, startDate.monthValue + 1)

        if (currentMonthDays == null && nextMonthDays == null) return "-"

        val allDays = (currentMonthDays.orEmpty() + nextMonthDays.orEmpty())
        val userSystem = AccountSharedPreference.getUserSystem() ?: "双休"

        fun isRestDay(day: HolidayDay): Boolean {
            if (day.status == 2) return false
            if (day.status == 3) return true

            val date = LocalDate.of(day.year, day.month, day.day)
            val weekday = date.dayOfWeek.value // 1=Mon ... 7=Sun

            return when (userSystem) {
                "双休" -> day.status == 1 || weekday == 6 || weekday == 7
                "单休" -> day.status == 1 || weekday == 7
                "核动力牛马 (不休息)" -> day.status == 1  // 仅国家节假日算休息，status==1(周末休息日) 保留
                else -> day.status == 1 || weekday == 6 || weekday == 7
            }
        }

        val nextHoliday = allDays
            .filter { !LocalDate.of(it.year, it.month, it.day).isBefore(startDate) }
            .firstOrNull { isRestDay(it) }

        return nextHoliday?.let {
            ChronoUnit.DAYS.between(today, LocalDate.of(it.year, it.month, it.day)).toString()
        } ?: "-"
    }

    // 计算发薪日
    @RequiresApi(Build.VERSION_CODES.O)
    fun daysUntilSalary(): Int {
        val today = LocalDate.now()
        val salaryDay = AccountSharedPreference.getPaySalaryDay()
        val userSystem = AccountSharedPreference.getUserSystem() ?: "双休"

        var nextSalaryDate = if (today.dayOfMonth <= salaryDay) {
            today.withDayOfMonth(
                if (salaryDay <= today.lengthOfMonth()) salaryDay else today.lengthOfMonth()
            )
        } else {
            val nextMonth = today.plusMonths(1)
            nextMonth.withDayOfMonth(
                if (salaryDay <= nextMonth.lengthOfMonth()) salaryDay else nextMonth.lengthOfMonth()
            )
        }

        while (true) {
            val monthData = HolidayLocalStore.loadMonth(nextSalaryDate.year, nextSalaryDate.monthValue)
            val dayInfo = monthData?.find { it.day == nextSalaryDate.dayOfMonth }
            val weekday = nextSalaryDate.dayOfWeek.value

            val isHoliday = when (userSystem) {
                "双休" -> dayInfo?.isCountryHoliday() ?: (weekday == 6 || weekday == 7)
                "单休" -> dayInfo?.isCountryHoliday() ?: (weekday == 7)
                "核动力牛马 (不休息)" -> dayInfo?.isCountryHoliday() ?: false
                else -> dayInfo?.isCountryHoliday() ?: (weekday == 6 || weekday == 7)
            }

            if (!isHoliday) break
            nextSalaryDate = nextSalaryDate.minusDays(1)
        }

        return ChronoUnit.DAYS.between(today, nextSalaryDate).toInt()
    }

    /**
     * 计算本月已赚工资（不包含今天）
     */
    @SuppressLint("DefaultLocale")
    @RequiresApi(Build.VERSION_CODES.O)
    fun calculateEarnedSalary(): String {
        val today = LocalDate.now()
        val year = today.year
        val month = today.monthValue
        val monthData = HolidayLocalStore.loadMonth(year, month) ?: return "0.00"

        // 本月总工作日（status == 0 或 status == 2 视为工作日）
        val totalWorkDays = monthData.count { it.status == 0 || it.status == 2 }
        if (totalWorkDays <= 0) return "0.00"

        // 月薪 & 日薪
        val monthlySalary = AccountSharedPreference.getUserMonthlySalary()
        val dailySalary = monthlySalary.toDouble() / totalWorkDays

        val passedWorkDays = monthData.count { day ->
            val date = LocalDate.of(day.year, day.month, day.day)
            date.isBefore(today) && (day.status == 0 || day.status == 2)
        }

        val earned = dailySalary * passedWorkDays
        return String.format(Locale.getDefault(), "%.2f", earned)
    }

    /**
     * 计算时薪
     */
    @SuppressLint("DefaultLocale")
    @RequiresApi(Build.VERSION_CODES.O)
    fun calculateHourlyRate(): String {
        val startTimeStr = AccountSharedPreference.getUserGoToWork()
        val endTimeStr = AccountSharedPreference.getUserAfterWork()

        val formatter = DateTimeFormatter.ofPattern("H:mm")
        val startTime = try { LocalTime.parse(startTimeStr, formatter) } catch (e: Exception) { return "0.00" }
        val endTime = try { LocalTime.parse(endTimeStr, formatter) } catch (e: Exception) { return "0.00" }

        var hoursWorked = java.time.Duration.between(startTime, endTime).toMinutes().toDouble() / 60.0

        val restTime = AccountSharedPreference.getRestTime()
        hoursWorked -= restTime

        if (hoursWorked <= 0) return "0.00"

        val monthlySalary = AccountSharedPreference.getUserMonthlySalary()
        val workDays = AccountSharedPreference.getWorkDay()
        if (workDays <= 0) return "0.00"

        val dailySalary = monthlySalary.toDouble() / workDays
        val hourlyRate = dailySalary / hoursWorked

        return String.format("%.2f", hourlyRate)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun calculateWorkedHours(
        startTime: LocalTime,
        now: LocalTime,
        restHours: Float,
        lunchStart: LocalTime = LocalTime.of(12, 0) // 默认午休从12:00开始
    ): Double {
        val lunchEnd = lunchStart.plusHours(restHours.toLong())
        val rawWorkedMinutes = Duration.between(startTime, now).toMinutes().coerceAtLeast(0)

        val effectiveWorkedMinutes = when {
            now.isBefore(lunchStart) -> rawWorkedMinutes
            now.isBefore(lunchEnd) -> Duration.between(startTime, lunchStart).toMinutes()
            else -> rawWorkedMinutes - Duration.between(lunchStart, lunchEnd).toMinutes()
        }

        return effectiveWorkedMinutes.toDouble() / 60.0
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun isTodayWorkDay(): Boolean {
        val today = LocalDate.now()
        val userSystem = AccountSharedPreference.getUserSystem() ?: "双休"

        val monthData = HolidayLocalStore.loadMonth(today.year, today.monthValue).orEmpty()
        val dayInfo = monthData.find { it.day == today.dayOfMonth }
        val weekday = today.dayOfWeek.value // 1=Mon ... 7=Sun

        return when (userSystem) {
            "双休" -> {
                when (dayInfo?.status) {
                    0, 2 -> true   // 工作日/补班
                    1, 3 -> false  // 周末休息/法定假
                    else -> weekday in 1..5
                }
            }
            "单休" -> {
                when (dayInfo?.status) {
                    0, 2 -> true
                    1 -> weekday != 7   // 周六上班，周日休
                    3 -> false
                    else -> weekday != 7
                }
            }
            "核动力牛马" -> {
                when (dayInfo?.status) {
                    0, 2 -> true
                    1 -> true          // 周末也上班
                    3 -> false
                    else -> true
                }
            }
            else -> {
                // 默认按双休算
                when (dayInfo?.status) {
                    0, 2 -> true
                    1, 3 -> false
                    else -> weekday in 1..5
                }
            }
        }
    }

}
