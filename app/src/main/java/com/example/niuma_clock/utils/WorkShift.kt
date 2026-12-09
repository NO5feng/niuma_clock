package com.example.niuma_clock.utils

import com.example.niuma_clock.model.WorkConfig
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.Locale
import kotlin.math.roundToLong

internal class WorkShift private constructor(
    val start: LocalTime,
    val end: LocalTime,
    private val breakSeconds: Long
) {
    val paidSeconds: Long = workSecondsAt(end)

    fun workSecondsAt(time: LocalTime): Long = paidWorkSeconds(start, minOf(time, end), breakSeconds)

    companion object {
        private val timeFormat = DateTimeFormatter.ofPattern("H:mm", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT)

        fun parse(value: String): LocalTime? = try {
            LocalTime.parse(value, timeFormat)
        } catch (_: DateTimeParseException) {
            null
        }

        fun from(config: WorkConfig): WorkShift? {
            val start = parse(config.startTime) ?: return null
            val end = parse(config.endTime) ?: return null
            if (end <= start) return null
            return WorkShift(start, end, asBreakSeconds(config.restTimeHours))
        }

        fun asBreakSeconds(hours: Float): Long =
            if (hours.isFinite()) (hours.toDouble().coerceIn(0.0, 24.0) * 3600).roundToLong() else 0L

        fun paidWorkSeconds(
            start: LocalTime,
            end: LocalTime,
            breakSeconds: Long,
            lunchStart: LocalTime = LocalTime.NOON
        ): Long {
            val from = start.toSecondOfDay().toLong()
            val until = end.toSecondOfDay().toLong()
            if (until <= from) return 0
            val lunch = lunchStart.toSecondOfDay().toLong()
            val overlap = (minOf(until, lunch + breakSeconds) - maxOf(from, lunch)).coerceAtLeast(0)
            return until - from - overlap
        }
    }
}
