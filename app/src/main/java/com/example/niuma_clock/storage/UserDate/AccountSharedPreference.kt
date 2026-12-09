package com.example.niuma_clock.storage

import com.example.niuma_clock.model.WorkConfig

object AccountSharedPreference: ZSharedPreference(module = "Account") {
    private const val KEY_USER_MONTHLY_SALARY = "user_monthly_salary"
    private const val KEY_USER_WORKING_HOURS = "user_working_hours"
    private const val KEY_USER_GO_TO_WORK_DATE = "user_go_to_work_date"
    private const val KEY_USER_AFTER_WORK_DATE = "user_after_work_date"
    private const val KEY_USER_WORKING_SYSTEM = "user_working_system"
    private const val KEY_DATA_MONTH = "data_month"
    private const val KEY_DATA_YEAR = "data_year"
    private const val KEY_PAY_SALARY_DAY = "pay_salary_day"
    private const val KEY_WORK_DAY = "work_day"
    private const val KEY_REST_TIME = "rest_time"

    fun loadWorkConfig(): WorkConfig = WorkConfig(
        monthlySalary = getUserMonthlySalary(),
        workDays = getWorkDay(),
        startTime = getUserGoToWork().orEmpty(),
        endTime = getUserAfterWork().orEmpty(),
        restTimeHours = getRestTime(),
        userSystem = getUserSystem(),
        paySalaryDay = getPaySalaryDay()
    )

    fun getUserMonthlySalary(): Int {
        return getIntValue(KEY_USER_MONTHLY_SALARY, 3000)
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

    fun getDataYear(): Int {
        return getIntValue(KEY_DATA_YEAR, 0)
    }

    fun setDataYear(year: Int) {
        setIntValue(KEY_DATA_YEAR, year)
    }

    fun getPaySalaryDay(): Int {
        return getIntValue(KEY_PAY_SALARY_DAY, 5)
    }

    fun setPaySalaryDay(day: Int) {
        setIntValue(KEY_PAY_SALARY_DAY, day)
    }

    fun getWorkDay(): Int {
        return getIntValue(KEY_WORK_DAY, 20)
    }

    fun setWorkDay(day: Int) {
        setIntValue(KEY_WORK_DAY, day)
    }

    fun getRestTime(): Float {
        return getFloatValue(KEY_REST_TIME, 2.0f)
    }

    fun setRestTime(time: Float) {
        setFloatValue(KEY_REST_TIME, time)
    }
}
