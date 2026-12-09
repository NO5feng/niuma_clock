package com.example.niuma_clock.storage

import com.example.niuma_clock.utils.HolidayRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.YearMonth

/** Existing MMKV month keys remain unchanged. Each month can refresh independently. */
object HolidayManager {
    private val loader = HolidayMonthLoader(
        read = { HolidayLocalStore.loadMonth(it.year, it.monthValue) },
        write = { month, days -> HolidayLocalStore.saveMonth(month.year, month.monthValue, days) },
        fetch = { HolidayRepository.fetchMonthData(it.year, it.monthValue) }
    )

    internal suspend fun readAround(month: YearMonth): List<HolidayDay> = withContext(Dispatchers.IO) {
        listOf(month.minusMonths(1), month, month.plusMonths(1)).flatMap(loader::readCached)
    }

    internal suspend fun ensureMonth(month: YearMonth): Boolean = withContext(Dispatchers.IO) {
        loader.ensure(month)
    }
}
