package com.example.niuma_clock.storage

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import java.time.YearMonth

internal class HolidayMonthLoader(
    private val read: (YearMonth) -> List<HolidayDay>?,
    private val write: (YearMonth, List<HolidayDay>) -> Unit,
    private val fetch: suspend (YearMonth) -> List<HolidayDay>
) {
    private val lock = Mutex()

    fun readCached(month: YearMonth): List<HolidayDay> = validDays(month, read(month).orEmpty())

    suspend fun ensure(month: YearMonth): Boolean = lock.withLock {
        if (readCached(month).isNotEmpty()) return@withLock true
        val days = try {
            validDays(month, fetch(month))
        } catch (_: IOException) {
            return@withLock false
        }
        if (days.isEmpty()) return@withLock false
        write(month, days)
        true
    }

    private fun validDays(month: YearMonth, days: List<HolidayDay>): List<HolidayDay> =
        days.filter {
            it.year == month.year && it.month == month.monthValue &&
                it.day in 1..month.lengthOfMonth() && it.status in 0..3
        }.distinctBy { it.day }
}
