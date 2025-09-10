package com.example.niuma_clock.utils

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.niuma_clock.storage.HolidayLocalStore
import java.time.LocalDate
import java.time.format.TextStyle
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

        // 如果本地没有这个月份的数据，直接返回默认提示
        if (!HolidayLocalStore.hasMonth(year, month)) {
            return "${monthNames[month - 1]} $day ${date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.CHINA)} (无数据)"
        }

        // 如果本地有，加载出来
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
}
