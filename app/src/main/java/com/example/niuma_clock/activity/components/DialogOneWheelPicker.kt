package com.example.niuma_clock.activity.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.example.niuma_clock.ui.ClockHandwriting
import com.example.niuma_clock.ui.ClockCard
import com.example.niuma_clock.ui.ClockBlue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.commandiron.wheel_picker_compose.core.WheelTextPicker
import com.example.niuma_clock.storage.AccountSharedPreference
import com.example.niuma_clock.ui.theme.Niuma_clockTheme

@Composable
fun DialogOneWheelPicker(
    type: Int = 0,
    onConfirm: (Any) -> Unit, onCancel: () -> Unit
) {
    val handwriting = ClockHandwriting

    val leftBtnColor = ButtonDefaults.buttonColors(containerColor = ClockBlue)
    val rightBtnColor = ButtonDefaults.buttonColors(containerColor = ClockCard)

    val leftBorderColor = ClockBlue
    val rightBorderColor = ClockBlue

    val titleText: String
    val options: List<String>
    val startIndex: Int

    if (type == 0) {
        titleText = "请选择发薪日"
        options = listOf("1", "5", "10", "15", "20", "25", "30")
        startIndex = options.indexOf(AccountSharedPreference.getPaySalaryDay().toString()).takeIf { it >= 0 } ?: 0
    } else {
        titleText = "请选择休息时间"
        options = listOf("0", "1", "1.5", "2", "2.5", "3")
        val restTime = AccountSharedPreference.getRestTime()
        startIndex = options.indexOfFirst { it.toFloat() == restTime }
            .takeIf { it >= 0 } ?: 0
    }
    val result = remember(type, options, startIndex) {
        mutableStateOf(DialogInputRules.initialPickerResult(type, options, startIndex))
    }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .width(500.dp)
                .wrapContentHeight()
                .padding(start = 25.dp, end = 25.dp)
                .clip(
                    RoundedCornerShape(15.dp, 15.dp, 15.dp, 15.dp)
                )
                .background(ClockCard)
                .imePadding()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(0.3f, fill = false)
                    .fillMaxWidth()
                    .padding(top = 15.dp)
            ) {
                Text(
                    text = titleText,
                    style = TextStyle(
                        fontFamily = handwriting,
                        fontSize = 18.sp
                    ),
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 15.dp, start = 15.dp)
                )

                WheelTextPicker(
                    texts = options,
                    rowCount = 3,
                    style = TextStyle(fontFamily = handwriting, color = ClockBlue),
                    size = DpSize(150.dp, 150.dp),
                    startIndex = startIndex,
                    onScrollFinished = { snappedIndex ->
                        result.value = if (type == 0) {
                            options[snappedIndex].toInt()
                        } else {
                            options[snappedIndex].toFloat()
                        }
                        null
                    },
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 10.dp)
                )
            }
            Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(0.4f, fill = false)
                        .fillMaxWidth()
                        .padding(bottom = 15.dp)
                ) {
                    Row (
                        horizontalArrangement = Arrangement.SpaceAround,
                        modifier = Modifier
                            .fillMaxWidth()
                    ){
                        Button(
                            colors = leftBtnColor,
                            border = BorderStroke(
                                width = 2.dp,
                                color = leftBorderColor,
                            ),
                            onClick = { onCancel()}
                        ) {
                            Text(text = "取消", color = Color.White)
                        }
                        Button(
                            colors = rightBtnColor,
                            border = BorderStroke(
                                width = 2.dp,
                                color = rightBorderColor,
                            ),
                            onClick = { onConfirm(result.value) }
                        ) {
                            Text(text = "确定", color = ClockBlue)
                        }
                    }
                }
            }
        }
    }


@Preview(showBackground = true)
@Composable
fun DialogPaySalaryUi() {
    Niuma_clockTheme {
        DialogOneWheelPicker(
            onConfirm = {},
            onCancel = {}
        )
    }
}
