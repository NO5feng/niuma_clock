package com.example.niuma_clock.storage

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.niuma_clock.utils.HolidayRepository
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
        HolidayLocalStore.loadMonth(year, month)?.let { return it }

        // 2. 本地没有 → 清理旧数据
        val oldMonth = AccountSharedPreference.getMonthData()
        if (oldMonth != month) {
            // 删除旧的缓存
            val currentYear = java.time.LocalDate.now().year
            HolidayLocalStore.deleteMonth(currentYear, oldMonth)
        }

        // 3. 拉取新的数据
        val fetched = HolidayRepository.fetchMonthData(year, month)

        // 4. 存储 & 更新当前月份记录
        HolidayLocalStore.saveMonth(year, month, fetched)
        AccountSharedPreference.setMonthData(month)

        return fetched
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
