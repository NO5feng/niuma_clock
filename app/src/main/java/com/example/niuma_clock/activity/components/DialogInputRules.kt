package com.example.niuma_clock.activity.components

object DialogInputRules {
    fun parseMonthlySalary(input: String): Int? {
        val digits = input.filter { it.isDigit() }
        return digits.takeIf { it.isNotEmpty() }?.toInt()
    }

    fun initialPickerResult(type: Int, options: List<String>, startIndex: Int): Any {
        val safeIndex = startIndex.coerceIn(options.indices)
        return if (type == 0) {
            options[safeIndex].toInt()
        } else {
            options[safeIndex].toFloat()
        }
    }
}
