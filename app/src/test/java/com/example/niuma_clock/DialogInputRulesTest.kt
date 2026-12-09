package com.example.niuma_clock

import com.example.niuma_clock.activity.components.DialogInputRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DialogInputRulesTest {
    @Test
    fun `salary input returns null when empty`() {
        assertNull(DialogInputRules.parseMonthlySalary(""))
    }

    @Test
    fun `salary input keeps digits only`() {
        assertEquals(6800, DialogInputRules.parseMonthlySalary("6,800元"))
    }

    @Test
    fun `picker result defaults to highlighted salary day`() {
        val result = DialogInputRules.initialPickerResult(
            type = 0,
            options = listOf("1", "5", "10"),
            startIndex = 1
        )

        assertEquals(5, result)
    }

    @Test
    fun `picker result defaults to highlighted rest time`() {
        val result = DialogInputRules.initialPickerResult(
            type = 1,
            options = listOf("0", "1", "1.5"),
            startIndex = 2
        )

        assertEquals(1.5f, result)
    }

    @Test fun `overflowing salary is rejected`() {
        assertNull(DialogInputRules.parseMonthlySalary("99999999999999"))
    }
}
