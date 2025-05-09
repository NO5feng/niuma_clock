package com.example.niuma_clock.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import com.example.niuma_clock.R
import com.example.niuma_clock.ui.theme.Niuma_clockTheme

@Composable
fun SplashUi() {
    val context = LocalContext.current
    val imageLogo = painterResource(id = R.drawable.welcome)
    val backgroundColor = ContextCompat.getColor(context, R.color.deepBlue)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(backgroundColor))
    ) {
        Image(
            painter = imageLogo,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SplashPreview() {
    Niuma_clockTheme {
        SplashUi()
    }
}