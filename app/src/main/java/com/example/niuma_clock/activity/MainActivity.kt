package com.example.niuma_clock.activity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.niuma_clock.ui.HomeScreenContainer
import com.example.niuma_clock.ui.home.HomeViewModel
import com.example.niuma_clock.ui.theme.Niuma_clockTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {
    private val homeViewModel: HomeViewModel by viewModels()

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )

        setContent {
            Niuma_clockTheme {
                val context = this@MainActivity
                val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()

                uiState.errorMessage?.let { msg ->
                    LaunchedEffect(msg) {
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        homeViewModel.consumeError()
                    }
                }

                HomeScreenContainer(
                    uiState = uiState,
                    onClickSettings = {
                        startActivity(Intent(this, SettingsActivity::class.java))
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        homeViewModel.start()
    }

    override fun onPause() {
        homeViewModel.stop()
        super.onPause()
    }
}
