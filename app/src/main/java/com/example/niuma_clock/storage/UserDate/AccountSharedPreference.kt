package com.example.niuma_clock.storage

object AccountSharedPreference: ZSharedPreference(module = "Account") {
    private const val KEY_USER_MONTHLY_SALARY = "user_monthly_salary"
    private const val KEY_USER_WORKING_HOURS = "user_working_hours"
    private const val KEY_USER_GO_TO_WORK_DATE = "user_go_to_work_date"
    private const val KEY_USER_AFTER_WORK_DATE = "user_after_work_date"
    private const val KEY_USER_WORKING_SYSTEM = "user_working_system"
    private const val KEY_DATA_MONTH = "data_month"

    fun getUserMonthlySalary(): Int {
        return getIntValue(KEY_USER_MONTHLY_SALARY, 0)
    }

    fun setUserMonthlySalary(money: Int) {
        setIntValue(KEY_USER_MONTHLY_SALARY, money)
    }

    fun getUserWorkingHours(): Float {
        return getFloatValue(KEY_USER_WORKING_HOURS, 0f)
    }

    fun setUserWorkingHours(date: Float) {
        setFloatValue(KEY_USER_WORKING_HOURS, date)
    }

    fun getUserSystem(): String? {
        return getStringValue(KEY_USER_WORKING_SYSTEM, "双休")
    }

    fun setUserSystem(type: String) {
        // 默认 1：双休 2：单休 3：不休
        setStringValue(KEY_USER_WORKING_SYSTEM, type)
    }

    fun getUserGoToWork(): String? {
        return getStringValue(KEY_USER_GO_TO_WORK_DATE, "9:00")
    }

    fun setUserGoToWork(date: String) {
        setStringValue(KEY_USER_GO_TO_WORK_DATE, date)
    }

    fun getUserAfterWork(): String? {
        return getStringValue(KEY_USER_AFTER_WORK_DATE, "18:00")
    }

    fun setUserAfterWork(date: String) {
        setStringValue(KEY_USER_AFTER_WORK_DATE, date)
    }

    fun getMonthData(): Int {
        return getIntValue(KEY_DATA_MONTH, 0)
    }

    fun setMonthData(month: Int) {
        setIntValue(KEY_DATA_MONTH, month)
    }
}