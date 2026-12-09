package com.example.niuma_clock.storage

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.time.YearMonth

class HolidayMonthLoaderTest {
    private val april = YearMonth.of(2026, 4)
    private val may = april.plusMonths(1)
    private val aprilDay = HolidayDay("2026-04-01", 2026, 4, 1, 0)

    @Test fun `failure for next month does not discard a successful cached month`() = runBlocking {
        val cache = mutableMapOf<YearMonth, List<HolidayDay>>()
        val loader = HolidayMonthLoader(cache::get, { month, days -> cache[month] = days }) { month ->
            if (month == april) listOf(aprilDay) else throw IOException("offline")
        }
        assertTrue(loader.ensure(april))
        assertFalse(loader.ensure(may))
        assertEquals(listOf(aprilDay), loader.readCached(april))
    }

    @Test fun `same month concurrent refreshes share the cached result`() = runBlocking {
        val cache = mutableMapOf<YearMonth, List<HolidayDay>>()
        var fetches = 0
        val loader = HolidayMonthLoader(cache::get, { month, days -> cache[month] = days }) {
            fetches++
            delay(10)
            listOf(aprilDay)
        }
        val first = async { loader.ensure(april) }
        val second = async { loader.ensure(april) }
        assertTrue(first.await())
        assertTrue(second.await())
        assertEquals(1, fetches)
    }

    @Test fun `invalid response is not cached and the next attempt can recover`() = runBlocking {
        val cache = mutableMapOf<YearMonth, List<HolidayDay>>()
        var count = 0
        val loader = HolidayMonthLoader(cache::get, { month, days -> cache[month] = days }) {
            count++
            if (count == 1) listOf(aprilDay.copy(day = 31), aprilDay.copy(status = 90))
            else listOf(aprilDay)
        }
        assertFalse(loader.ensure(april))
        assertTrue(loader.ensure(april))
        assertEquals(listOf(aprilDay), loader.readCached(april))
    }

    @Test fun `cancellation is not swallowed as an offline result`() = runBlocking {
        val loader = HolidayMonthLoader({ null }, { _, _ -> error("Must not write") }) {
            throw CancellationException("stopped")
        }
        try {
            loader.ensure(april)
            error("Expected cancellation")
        } catch (_: CancellationException) {
            Unit
        }
    }
}
