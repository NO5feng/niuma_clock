package com.example.niuma_clock.activity

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.niuma_clock.activity.components.DialogDate
import com.example.niuma_clock.activity.components.DialogMoney
import com.example.niuma_clock.activity.components.DialogSystem
import com.example.niuma_clock.storage.AccountSharedPreference
import com.example.niuma_clock.ui.SettingsUi
import com.example.niuma_clock.ui.theme.Niuma_clockTheme

class SettingsActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        installSplashScreen()
        enableEdgeToEdge()
        setContent {
            Niuma_clockTheme {
                val showDateDialog = remember { mutableStateOf(false) }
                val showMoneyDialog = remember { mutableStateOf(false) }
                val showSystemDialog = remember { mutableStateOf(false) }

                SettingsUi(
                    onClickMoney = { showMoneyDialog.value = true },
                    onClickDate = { showDateDialog.value = true },
                    onClickSystem = { showSystemDialog.value = true },
                    moneyText = AccountSharedPreference.getUserMonthlySalary().toString(),
                    dateText = AccountSharedPreference.getUserGoToWork().toString() + " - " + AccountSharedPreference.getUserAfterWork().toString(),
                    systemText = AccountSharedPreference.getUserSystem().toString()
                )

                if (showMoneyDialog.value) {
                    DialogMoney(
                        onConfirm = { i ->
                            AccountSharedPreference.setUserMonthlySalary(i)
                            showMoneyDialog.value = false
                        },
                        onCancel = { showMoneyDialog.value = false }
                    )
                }

                if (showDateDialog.value) {
                    DialogDate(
                        startTimeStr = AccountSharedPreference.getUserGoToWork().toString(),
                        endTimeStr = AccountSharedPreference.getUserAfterWork().toString(),
                        onConfirm = { startDate, endDate ->
                            AccountSharedPreference.setUserGoToWork(startDate)
                            AccountSharedPreference.setUserAfterWork(endDate)
                            showDateDialog.value = false
                        },
                        onCancel = { showDateDialog.value = false }
                    )
                }

                if (showSystemDialog.value) {
                    DialogSystem(
                        onConfirm = {
                            showSystemDialog.value = false
                            AccountSharedPreference.setUserSystem(it)
                        },
                        onCancel = { showSystemDialog.value = false }
                    )
                }
            }
        }
    }
}