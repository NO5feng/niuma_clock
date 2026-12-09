package com.example.niuma_clock.activity.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.example.niuma_clock.ui.ClockHandwriting
import com.example.niuma_clock.ui.ClockCard
import com.example.niuma_clock.ui.ClockBlue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.commandiron.wheel_picker_compose.WheelTimePicker
import com.example.niuma_clock.ui.theme.Niuma_clockTheme
import java.time.LocalTime
import com.example.niuma_clock.utils.WorkMetrics

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogDate(
    startTimeStr: String = "09:00",
    endTimeStr: String = "18:00",
    onConfirm: (String, String) -> Unit,
    onCancel: () -> Unit,
) {
    val handwriting = ClockHandwriting

    val leftBtnColor = ButtonDefaults.buttonColors(containerColor = ClockBlue)
    val rightBtnColor = ButtonDefaults.buttonColors(containerColor = ClockCard)
    val leftBorderColor = ClockBlue
    val rightBorderColor = ClockBlue

    val initialStartTime = remember(startTimeStr) { WorkMetrics.parseTime(startTimeStr) ?: LocalTime.of(9, 0) }
    val initialEndTime = remember(endTimeStr) { WorkMetrics.parseTime(endTimeStr) ?: LocalTime.of(18, 0) }
    var startTime by remember(initialStartTime) { mutableStateOf(initialStartTime) }
    var endTime by remember(initialEndTime) { mutableStateOf(initialEndTime) }
    val validRange = endTime > startTime

    ModalBottomSheet(
        onDismissRequest = onCancel,
        containerColor = ClockCard
    ) {
        Column(
            modifier = Modifier
                .wrapContentHeight()
                .heightIn(max = 390.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(0.4f)
                    .fillMaxWidth()
            ) {
                Row (
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Button(
                        colors = leftBtnColor,
                        border = BorderStroke(
                            width = 2.dp,
                            color = leftBorderColor,
                        ),
                        modifier = Modifier
                            .padding(start = 30.dp),
                        onClick = { onCancel() }
                    ) {
                        Text(text = "取消", color = Color.White)
                    }
                    Button(
                        colors = rightBtnColor,
                        border = BorderStroke(
                            width = 2.dp,
                            color = rightBorderColor,
                        ),
                        modifier = Modifier
                            .padding(end = 30.dp),
                        enabled = validRange,
                        onClick = { onConfirm(startTime.toString(), endTime.toString()) }
                    ) {
                        Text(text = "确定", color = ClockBlue)
                    }
                }
                if (!validRange) {
                    Text(
                        text = "下班时间须晚于上班时间（同一天）",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 30.dp)
                    )
                }
                Row (
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Text(
                        text = "上班时间",
                        style = TextStyle(
                            fontFamily = handwriting,
                            fontSize = 18.sp
                        ),
                        modifier = Modifier
                            .padding(start = 30.dp, bottom = 10.dp)
                    )
                    WheelTimePicker(
                        startTime = startTime,
                        textStyle = TextStyle(fontFamily = handwriting),
                        textColor = ClockBlue,
                        size = DpSize(150.dp, 150.dp),
                        onSnappedTime = { selectedTime ->
                            startTime = selectedTime
                        }
                    )
                }
                Row (
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Text(
                        text = "下班时间",
                        style = TextStyle(
                            fontFamily = handwriting,
                            fontSize = 18.sp
                        ),
                        modifier = Modifier
                            .padding(start = 30.dp, bottom = 10.dp)
                    )
                    WheelTimePicker(
                        startTime = endTime,
                        textStyle = TextStyle(fontFamily = handwriting),
                        textColor = ClockBlue,
                        size = DpSize(150.dp, 150.dp),
                        onSnappedTime = { selectedTime ->
                            endTime = selectedTime
                        },
                        modifier = Modifier
                            .padding(bottom = 10.dp)
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun DialogDateUi() {
    Niuma_clockTheme {
        DialogDate(
            onConfirm = { S, S2 ->

            },
            onCancel = {}
        )
    }
}