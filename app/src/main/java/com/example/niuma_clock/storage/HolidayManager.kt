package com.example.niuma_clock.storage

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.niuma_clock.utils.HolidayRepository
import com.example.niuma_clock.utils.HolidayRules
import java.time.LocalDate

object HolidayManager {
    /**
     * 确保给定 year/month 的数据已缓存：
     * - 若本地已有则直接返回本地数据
     * - 否则请求网络，保存到 MMKV，并返回
     *
     * 若网络失败并且本地没有，则抛出异常
     */
    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun ensureMonthCached(year: Int, month: Int): List<HolidayDay> {
        // 1. 如果本地已有，直接返回
        HolidayLocalStore.loadMonth(year, month)?.let {
            AccountSharedPreference.setMonthData(month)
            AccountSharedPreference.setDataYear(year)
            AccountSharedPreference.setWorkDay(it.count { day -> day.status == 0 || day.status == 2 })
            return it
        }

        // 2. 本地没有 → 清理旧数据
        val oldMonth = AccountSharedPreference.getMonthData()
        val oldYear = AccountSharedPreference.getDataYear()
        if (oldYear > 0 && oldMonth in 1..12 && (oldYear != year || oldMonth != month)) {
            // 删除旧的缓存
            HolidayLocalStore.deleteMonth(oldYear, oldMonth)
            val (oldNextYear, oldNextMonth) = HolidayRules.nextMonth(oldYear, oldMonth)
            HolidayLocalStore.deleteMonth(oldNextYear, oldNextMonth)
        }

        // 3. 拉取新的数据
        val monthData = HolidayRepository.fetchMonthData(year, month)
        val (nextYear, nextMonth) = HolidayRules.nextMonth(year, month)
        val nextMonthDate = HolidayRepository.fetchMonthData(nextYear, nextMonth)

        // 4. 存储 & 更新当前月份记录
        HolidayLocalStore.saveMonth(year, month, monthData)
        HolidayLocalStore.saveMonth(nextYear, nextMonth, nextMonthDate)
        AccountSharedPreference.setMonthData(month)
        AccountSharedPreference.setDataYear(year)

        // 5. 统计工作日天数
        val workDaysCount = monthData.count { it.status == 0 || it.status == 2 }
        AccountSharedPreference.setWorkDay(workDaysCount)

        return monthData
    }

    /**
     * 给定 LocalDate（如 2025-09-10），从缓存中返回匹配的 HolidayDay（或 null）
     * （若缓存不存在，不会自动网络请求）
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun getDayFromCache(date: LocalDate): HolidayDay? {
        val year = date.year
        val month = date.monthValue
        val list = HolidayLocalStore.loadMonth(year, month) ?: return null
        val dateStr = date.toString() // "YYYY-MM-DD"
        return list.firstOrNull { it.date == dateStr }
    }
}
