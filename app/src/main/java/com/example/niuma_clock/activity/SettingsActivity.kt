package com.example.niuma_clock.activity

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.niuma_clock.activity.components.DialogMoney
import com.example.niuma_clock.storage.AccountSharedPreference
import com.example.niuma_clock.ui.SettingsUi
import com.example.niuma_clock.ui.theme.Niuma_clockTheme

class SettingsActivity : ComponentActivity() {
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
                    moneyText = AccountSharedPreference.getUserMonthlySalary().toString()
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
            }
        }
    }
}