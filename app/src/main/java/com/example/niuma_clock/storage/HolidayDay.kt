package com.example.niuma_clock.storage

data class HolidayDay(
    val date: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val status: Int
) {
    /**
     * 判断是否是假期
     * @return true 表示是假期（周末或法定节假日）
     */
    fun isHoliday(): Boolean = status == 1 || status == 3
    fun isCountryHoliday(): Boolean = status == 3
}
