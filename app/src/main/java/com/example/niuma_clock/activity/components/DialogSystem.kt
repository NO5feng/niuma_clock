package com.example.niuma_clock.activity.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.example.niuma_clock.ui.ClockHandwriting
import com.example.niuma_clock.ui.ClockCard
import com.example.niuma_clock.ui.ClockBlue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.niuma_clock.ui.theme.Niuma_clockTheme

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogSystem(
    onConfirm: (String) -> Unit,
    onCancel: () -> Unit
) {
    val handwriting = ClockHandwriting


    ModalBottomSheet(
        onDismissRequest = onCancel,
        containerColor = ClockCard
    ) {
        Box(
            modifier = Modifier
                .height(250.dp)

        ) {
            Column(
                Modifier.fillMaxWidth(),
            ) {
                Row (
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .clickable { onConfirm("双休") }
                ) {
                    Text(
                        text = "双休",
                        color = ClockBlue,
                        style = TextStyle(
                            fontFamily = handwriting,
                            fontSize = 18.sp
                        )
                    )
                }
                Row (
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .clickable { onConfirm("单休") }
                ) {
                    Text(
                        text = "单休",
                        color = ClockBlue,
                        style = TextStyle(
                            fontFamily = handwriting,
                            fontSize = 18.sp
                        )
                    )
                }
                Row (
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .clickable { onConfirm("核动力牛马 (不休息)") }
                ) {
                    Text(
                        text = "核动力牛马 (不休息)",
                        color = ClockBlue,
                        style = TextStyle(
                            fontFamily = handwriting,
                            fontSize = 18.sp
                        )
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun DialogSystemUi() {
    Niuma_clockTheme {
        DialogSystem(
            onConfirm = {},
            onCancel = {}
        )
    }
}