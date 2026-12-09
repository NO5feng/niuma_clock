package com.example.niuma_clock.utils

import com.example.niuma_clock.storage.HolidayDay
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

internal class WorkCalendar(days: List<HolidayDay>) {
    private val statuses = buildMap {
        for (day in days) {
            if (day.status !in 0..3) continue
            val date = runCatching { LocalDate.of(day.year, day.month, day.day) }.getOrNull() ?: continue
            put(date, day.status)
        }
    }

    fun isWorkDay(date: LocalDate, userSystem: String?): Boolean =
        HolidayRules.isWorkDay(statuses[date], date.dayOfWeek.value, userSystem)

    fun describe(date: LocalDate, userSystem: String?): String {
        val weekday = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")[date.dayOfWeek.value - 1]
        val status = when (statuses[date]) {
            2 -> "补班"
            3 -> "法定节假日"
            null -> if (isWorkDay(date, userSystem)) "工作日（估算）" else "休息日（估算）"
            else -> if (isWorkDay(date, userSystem)) "工作日" else "休息日"
        }
        return "${date.monthValue}月 ${date.dayOfMonth}日 $weekday $status"
    }

    fun daysUntilRest(today: LocalDate, fromTomorrow: Boolean, userSystem: String?): Int? {
        val firstOffset = if (fromTomorrow) 1 else 0
        return (firstOffset..62).firstOrNull { !isWorkDay(today.plusDays(it.toLong()), userSystem) }
    }

    fun daysUntilPayday(today: LocalDate, dayOfMonth: Int, userSystem: String?): Int? {
        val month = YearMonth.from(today)
        for (offset in 0L..2L) {
            val payMonth = month.plusMonths(offset)
            val payday = payMonth.atDay(dayOfMonth.coerceIn(1, payMonth.lengthOfMonth()))
            for (daysEarlier in 0L..31L) {
                val candidate = payday.minusDays(daysEarlier)
                if (candidate < today) break
                if (isWorkDay(candidate, userSystem)) return ChronoUnit.DAYS.between(today, candidate).toInt()
            }
        }
        return null
    }
}
