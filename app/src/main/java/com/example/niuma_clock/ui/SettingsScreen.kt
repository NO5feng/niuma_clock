package com.example.niuma_clock.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.niuma_clock.R
import com.example.niuma_clock.ui.theme.Niuma_clockTheme

@Composable
fun SettingsUi(
    onClickMoney:() -> Unit, onClickDate:() -> Unit,
    onClickSystem:() -> Unit, onClickPaySalary:() -> Unit, onClickRestTime:() -> Unit,
    moneyText: String,
    dateText: String,
    systemText: String,
    paySalaryDay: Int,
    restTime: String,
    previewHourlyWage: String,
    previewDailyHours: String,
    previewWorkDaySummary: String
) {
    val context = LocalContext.current
    val chineseFort = FontFamily(Font(R.font.text_font_chinese, FontWeight.Normal))
    val blue = ContextCompat.getColor(context, R.color.deepBlue)
    val grey = ContextCompat.getColor(context, R.color.grey)
    val scrollState = rememberScrollState()


    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(Color(blue))
    ) {
        Image(
            painter = painterResource(id = R.drawable.cattle),
            contentDescription = "Settings",
            modifier = Modifier
                .padding(top = 100.dp)
                .size(150.dp)
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(start = 20.dp, end = 20.dp, top = 50.dp, bottom = 10.dp)
                .fillMaxWidth()
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            Row (
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 10.dp)
                    .background(
                        shape = RoundedCornerShape(8.dp), // 圆角形状
                        color = Color(grey)
                    )
                    .clickable { onClickMoney() }
            ) {
                Text(
                    text = "月薪：",
                    style = TextStyle(
                        fontFamily = chineseFort,
                        fontSize=18.sp
                    ),
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 15.dp, start = 15.dp)
                )
                Text(
                    text = "$moneyText ￥",
                    style = TextStyle(
                        fontFamily = chineseFort,
                        fontSize=18.sp
                    ),
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 15.dp, end = 15.dp)
                )
            }

            Row (
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 10.dp)
                    .background(
                        shape = RoundedCornerShape(8.dp), // 圆角形状
                        color = Color(grey)
                    )
                    .clickable { onClickPaySalary() }
            ) {
                Text(
                    text = "发薪日：",
                    style = TextStyle(
                        fontFamily = chineseFort,
                        fontSize=18.sp
                    ),
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 15.dp, start = 15.dp)
                )
                Text(
                    text = "$paySalaryDay 号",
                    style = TextStyle(
                        fontFamily = chineseFort,
                        fontSize=18.sp
                    ),
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 15.dp, end = 15.dp)
                )
            }

            Row (
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 10.dp)
                    .background(
                        shape = RoundedCornerShape(8.dp), // 圆角形状
                        color = Color(grey)
                    )
                    .clickable { onClickDate() }
            ) {
                Text(
                    text = "工作时间：",
                    style = TextStyle(
                        fontFamily = chineseFort,
                        fontSize=18.sp
                    ),
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 15.dp, start = 15.dp)
                )
                Text(
                    text = dateText,
                    style = TextStyle(
                        fontFamily = chineseFort,
                        fontSize=18.sp
                    ),
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 15.dp, end = 15.dp)
                )
            }

            Row (
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 10.dp)
                    .background(
                        shape = RoundedCornerShape(8.dp), // 圆角形状
                        color = Color(grey)
                    )
                    .clickable { onClickRestTime() }
            ) {
                Text(
                    text = "午休时间：",
                    style = TextStyle(
                        fontFamily = chineseFort,
                        fontSize=18.sp
                    ),
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 15.dp, start = 15.dp)
                )
                Text(
                    text = "$restTime 小时",
                    style = TextStyle(
                        fontFamily = chineseFort,
                        fontSize=18.sp
                    ),
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 15.dp, end = 15.dp)
                )
            }

            Row (
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 20.dp)
                    .background(
                        shape = RoundedCornerShape(8.dp), // 圆角形状
                        color = Color(grey)
                    )
                    .clickable { onClickSystem() }
            ) {
                Text(
                    text = "工作制度：",
                    style = TextStyle(
                        fontFamily = chineseFort,
                        fontSize=18.sp
                    ),
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 15.dp, start = 15.dp)
                )
                Text(
                    text = systemText,
                    style = TextStyle(
                        fontFamily = chineseFort,
                        fontSize=18.sp
                    ),
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 15.dp, end = 15.dp)
                )
            }

        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 24.dp)
                .fillMaxWidth()
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            Text(
                text = "预估结果",
                style = TextStyle(
                    fontFamily = chineseFort,
                    fontSize = 20.sp
                ),
                modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
            )
            Text(
                text = "修改设置后，这里会同步更新",
                style = TextStyle(
                    fontFamily = chineseFort,
                    fontSize = 14.sp,
                    color = Color.Gray
                ),
                modifier = Modifier.padding(bottom = 12.dp)
            )
            PreviewRow(label = "预计时薪", value = "￥$previewHourlyWage", grey = grey, font = chineseFort)
            PreviewRow(label = "日工作时长", value = previewDailyHours, grey = grey, font = chineseFort)
            PreviewRow(label = "计薪规则", value = previewWorkDaySummary, grey = grey, font = chineseFort)
        }
    }
}

@Composable
private fun PreviewRow(label: String, value: String, grey: Int, font: FontFamily) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 8.dp)
            .background(
                shape = RoundedCornerShape(8.dp),
                color = Color(grey)
            )
    ) {
        Text(
            text = "$label：",
            style = TextStyle(
                fontFamily = font,
                fontSize = 18.sp
            ),
            modifier = Modifier.padding(top = 15.dp, bottom = 15.dp, start = 15.dp)
        )
        Text(
            text = value,
            style = TextStyle(
                fontFamily = font,
                fontSize = 18.sp
            ),
            modifier = Modifier.padding(top = 15.dp, bottom = 15.dp, end = 15.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsPreview() {
    Niuma_clockTheme {
        SettingsUi(
            onClickMoney = {},
            onClickDate = {},
            onClickSystem = {},
            onClickPaySalary = {},
            onClickRestTime = {},
            moneyText = "9999",
            dateText = "9:00 - 18:00",
            systemText = "双休",
            restTime = "2",
            paySalaryDay = 5,
            previewHourlyWage = "25.00",
            previewDailyHours = "8.0 小时",
            previewWorkDaySummary = "按 21 天计薪"
        )
    }
}
