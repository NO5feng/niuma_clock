package com.example.niuma_clock.activity

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.niuma_clock.activity.components.DialogDate
import com.example.niuma_clock.activity.components.DialogMoney
import com.example.niuma_clock.activity.components.DialogOneWheelPicker
import com.example.niuma_clock.activity.components.DialogSystem
import com.example.niuma_clock.ui.SettingsUi
import com.example.niuma_clock.ui.settings.SettingsViewModel
import com.example.niuma_clock.ui.theme.Niuma_clockTheme

class SettingsActivity : ComponentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModels()

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        installSplashScreen()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        setContent {
            Niuma_clockTheme {
                val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()
                val showDateDialog = remember { mutableStateOf(false) }
                val showMoneyDialog = remember { mutableStateOf(false) }
                val showSystemDialog = remember { mutableStateOf(false) }
                val showPaySalaryDialog = remember { mutableStateOf(false) }
                val showRestTimeDialog = remember { mutableStateOf(false) }

                SettingsUi(
                    onBack = { finish() },
                    onClickMoney = { showMoneyDialog.value = true },
                    onClickDate = { showDateDialog.value = true },
                    onClickSystem = { showSystemDialog.value = true },
                    onClickPaySalary = { showPaySalaryDialog.value = true },
                    onClickRestTime = { showRestTimeDialog.value = true },
                    moneyText = uiState.moneyText,
                    dateText = uiState.dateText,
                    systemText = uiState.systemText,
                    paySalaryDay = uiState.paySalaryDay,
                    restTime  = uiState.restTimeText,
                    previewHourlyWage = uiState.preview.hourlyWageText,
                    previewDailyHours = uiState.preview.dailyWorkHoursText,
                    previewWorkDaySummary = uiState.preview.workDaySummaryText
                )

                if (showMoneyDialog.value) {
                    DialogMoney(
                        onConfirm = { i ->
                            settingsViewModel.updateSalary(i)
                            showMoneyDialog.value = false
                        },
                        onCancel = { showMoneyDialog.value = false }
                    )
                }

                if (showPaySalaryDialog.value) {
                    DialogOneWheelPicker(
                        onConfirm = { value ->
                            val day = value as Int
                            settingsViewModel.updatePaySalaryDay(day)
                            showPaySalaryDialog.value = false
                        },
                        onCancel = { showPaySalaryDialog.value = false }
                    )
                }

                if (showDateDialog.value) {
                    DialogDate(
                        startTimeStr = uiState.config.startTime,
                        endTimeStr = uiState.config.endTime,
                        onConfirm = { startDate, endDate ->
                            settingsViewModel.updateWorkingTime(startDate, endDate)
                            showDateDialog.value = false
                        },
                        onCancel = { showDateDialog.value = false }
                    )
                }

                if (showRestTimeDialog.value) {
                    DialogOneWheelPicker(
                        onConfirm = { value ->
                            val restTime = value as Float
                            settingsViewModel.updateRestTime(restTime)
                            showRestTimeDialog.value = false
                        },
                        onCancel = { showRestTimeDialog.value = false },
                        type = 1
                    )
                }

                if (showSystemDialog.value) {
                    DialogSystem(
                        onConfirm = {
                            showSystemDialog.value = false
                            settingsViewModel.updateSystem(it)
                        },
                        onCancel = { showSystemDialog.value = false }
                    )
                }
            }
        }
    }
}
