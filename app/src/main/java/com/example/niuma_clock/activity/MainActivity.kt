package com.example.niuma_clock.activity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.niuma_clock.storage.AccountSharedPreference
import com.example.niuma_clock.storage.HolidayLocalStore
import com.example.niuma_clock.storage.HolidayManager
import com.example.niuma_clock.ui.HomeScreenContainer
import com.example.niuma_clock.ui.theme.Niuma_clockTheme
import com.example.niuma_clock.utils.HolidayUtils.calculateEarnedSalary
import com.example.niuma_clock.utils.HolidayUtils.calculateHourlyRate
import com.example.niuma_clock.utils.HolidayUtils.daysUntilSalary
import com.example.niuma_clock.utils.HolidayUtils.getDayDescription
import com.example.niuma_clock.utils.HolidayUtils.getNextHolidayDaysStr
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    private var shouldReloadOnResume by mutableStateOf(false)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()
        enableEdgeToEdge()

        setContent {
            Niuma_clockTheme {
                val context = this@MainActivity
                var todayStatus by remember { mutableStateOf<Int?>(null) }
                var loading by remember { mutableStateOf(true) }
                var errorMessage by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(shouldReloadOnResume) {
                    if (shouldReloadOnResume) {
                        loadTodayStatus(LocalDate.now(),
                            onStatusLoaded = { status, error ->
                                todayStatus = status
                                errorMessage = error
                                loading = false
                                shouldReloadOnResume = false
                            }
                        )
                    }
                }

                LaunchedEffect(Unit) {
                    loadTodayStatus(LocalDate.now(),
                        onStatusLoaded = { status, error ->
                            todayStatus = status
                            errorMessage = error
                            loading = false
                        }
                    )
                }

                errorMessage?.let { msg ->
                    LaunchedEffect(msg) {
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                }

                HomeScreenContainer(
                    loading = loading,
                    onClickSettings = {
                        startActivity(Intent(this, SettingsActivity::class.java))
                    },
                    todayText = getDayDescription(),
                    hourlyWageText = calculateHourlyRate(),
                    holidayText = getNextHolidayDaysStr(),
                    paySalaryDayText = daysUntilSalary(),
                    monthlyIncomeText = calculateEarnedSalary()
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        shouldReloadOnResume = true
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private suspend fun loadTodayStatus(
        today: LocalDate,
        onStatusLoaded: (Int?, String?) -> Unit
    ) {
        var status: Int?
        var error: String? = null
        val currentMonth = today.monthValue
        try {
            try {
                HolidayManager.ensureMonthCached(today.year, currentMonth)
                AccountSharedPreference.setMonthData(currentMonth)
            } catch (e: Exception) {
                Log.d("获取日期数据", "拉取异常: $e")
            }

            val day = HolidayManager.getDayFromCache(today)
            status = day?.status ?: 0
        } catch (e: Exception) {
            error = e.message ?: "加载失败"
            val cached = HolidayLocalStore.loadMonth(today.year, currentMonth)
            val day = cached?.firstOrNull { it.date == today.toString() }
            status = day?.status ?: 0
        }

        onStatusLoaded(status, error)
    }
}