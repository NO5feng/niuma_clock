package com.example.niuma_clock.activity.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.niuma_clock.R
import com.example.niuma_clock.ui.theme.Niuma_clockTheme

@Composable
fun DialogMoney(
    onConfirm: (Int) -> Unit, onCancel: () -> Unit
) {
    val context = LocalContext.current
    val blue = ContextCompat.getColor(context, R.color.deepBlue)
    val grey = ContextCompat.getColor(context, R.color.grey)
    val textGrey = ContextCompat.getColor(context, R.color.textGrey)
    val chineseFort = FontFamily(Font(R.font.text_font_chinese, FontWeight.Normal))

    val leftBtnColor = ButtonDefaults.buttonColors(
        containerColor = Color(blue)
    )

    val rightBtnColor = ButtonDefaults.buttonColors(
        containerColor = Color.White
    )

    val leftBorderColor = Color(blue)
    val rightBorderColor = Color(blue)

    var moneyText by remember { mutableStateOf("") }
    val parsedMoney = DialogInputRules.parseMonthlySalary(moneyText)

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .height(250.dp)
                .width(500.dp)
                .padding(start = 25.dp, end = 25.dp)
                .clip(
                    RoundedCornerShape(15.dp, 15.dp, 15.dp, 15.dp)
                )
                .background(Color.White)
                .imePadding()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(0.3f)
                    .fillMaxWidth()
                    .padding(top = 15.dp)
            ) {
                Text(
                    text = "请输入血汗钱🐮",
                    style = TextStyle(
                        fontFamily = chineseFort,
                        fontSize=18.sp
                    ),
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 15.dp, start = 15.dp)
                )
            }
            Column(
                modifier = Modifier
                    .weight(0.6f)
                    .fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 10.dp)
                        .background(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(grey)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "月薪：",
                        style = TextStyle(
                            fontFamily = chineseFort,
                            fontSize = 18.sp
                        ),
                        modifier = Modifier
                            .padding(start = 10.dp)
                    )
                    TextField(
                        value = moneyText,
                        onValueChange = { input ->
                            moneyText = input.filter { it.isDigit() }
                        },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedContainerColor = Color(grey),
                            unfocusedContainerColor = Color(grey),
                            cursorColor = Color(blue),
                            focusedLeadingIconColor = Color.Black,
                            unfocusedLeadingIconColor = Color.Black,
                            focusedPlaceholderColor = Color.Black,
                            unfocusedPlaceholderColor = Color.Black
                        ),
                        placeholder = {
                            Text(
                                text = "6000 ￥",
                                style = TextStyle(fontFamily = chineseFort, color = Color(textGrey))
                            )
                        },
                        textStyle = TextStyle(
                            fontFamily = chineseFort,
                            fontSize = 18.sp,
                            color = Color.Black
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .width(120.dp)
                            .focusRequester(focusRequester)
                    )
                }
            Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(0.4f)
                        .fillMaxWidth()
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
                            enabled = parsedMoney != null,
                            onClick = { parsedMoney?.let(onConfirm) }
                        ) {
                            Text(text = "确定", color = Color(blue))
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DialogMoneyUi() {
    Niuma_clockTheme {
        DialogMoney(
            onConfirm = {},
            onCancel = {}
        )
    }
}
