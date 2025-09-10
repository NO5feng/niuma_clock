package com.example.niuma_clock.activity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.niuma_clock.storage.AccountSharedPreference
import com.example.niuma_clock.storage.HolidayLocalStore
import com.example.niuma_clock.storage.HolidayManager
import com.example.niuma_clock.ui.HomeScreenContainer
import com.example.niuma_clock.ui.HomeUi
import com.example.niuma_clock.ui.theme.Niuma_clockTheme
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSplashScreen()
        enableEdgeToEdge()
        setContent {
            // UI 状态：null-尚未加载，0-工作日，1-节假日，其他值按 API 定义
            var todayStatus by remember { mutableStateOf<Int?>(null) }
            var loading by remember { mutableStateOf(true) }
            var errorMessage by remember { mutableStateOf<String?>(null) }

            // 获取今天日期
            val today = LocalDate.now()
            val currentMonth = today.monthValue

            LaunchedEffect(Unit) {
                loading = true
                errorMessage = null
                try {
                    val storedMonth = try { AccountSharedPreference.getMonthData() } catch (e: Exception) { -1 }

                    if (storedMonth != currentMonth) {
                        try {
                            HolidayManager.ensureMonthCached(today.year, currentMonth)
                            try {
                                AccountSharedPreference.setMonthData(currentMonth)
                            } catch (e: Exception) {
                                Log.d("获取日期数据", "onCreate: $e")
                            }
                        } catch (fetchEx: Exception) {
                            val local = HolidayLocalStore.loadMonth(today.year, currentMonth)
                                ?: throw fetchEx
                        }
                    }

                    val day = HolidayManager.getDayFromCache(today)
                    todayStatus = day?.status ?: 0
                } catch (e: Exception) {
                    errorMessage = e.message ?: "加载失败"
                    val cached = HolidayLocalStore.loadMonth(today.year, currentMonth)
                    val day = cached?.firstOrNull { it.date == today.toString() }
                    todayStatus = day?.status ?: 0
                } finally {
                    loading = false
                }
            }

            Niuma_clockTheme {
                val context = this
                errorMessage?.let { msg ->
                    LaunchedEffect(msg) {
                        android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
                HomeScreenContainer(
                    loading = loading,
                    onClickSettings = {
                        startActivity(Intent(this, SettingsActivity::class.java))
                    },
                )
            }
        }
    }
}