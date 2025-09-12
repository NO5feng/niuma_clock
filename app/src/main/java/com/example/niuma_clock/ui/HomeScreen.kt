package com.example.niuma_clock.ui

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.niuma_clock.R
import com.example.niuma_clock.storage.AccountSharedPreference
import com.example.niuma_clock.ui.icon.Settings
import com.example.niuma_clock.ui.theme.Niuma_clockTheme
import com.example.niuma_clock.utils.HolidayUtils.calculateWorkedHours
import com.example.niuma_clock.utils.HolidayUtils.isTodayWorkDay
import com.example.niuma_clock.utils.numRoller.NumericRoller
import com.example.niuma_clock.utils.numRoller.NumericRollerDouble
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreenContainer(
    loading: Boolean,
    onClickSettings: () -> Unit,
    todayText: String,
    hourlyWageText: String,
    holidayText: String,
    paySalaryDayText: Int,
    monthlyIncomeText: String,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        HomeUi(
            onClickSettings = onClickSettings,
            todayText = todayText,
            hourlyWageText = hourlyWageText,
            holidayText = holidayText,
            paySalaryDayText = paySalaryDayText,
            monthlyIncomeText = monthlyIncomeText
        )

        if (loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        }
    }
}

@SuppressLint("DefaultLocale")
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeUi(
    onClickSettings:() -> Unit,
    todayText: String,
    hourlyWageText: String,
    holidayText: String = "-",
    paySalaryDayText: Int,
    monthlyIncomeText: String = "0",
) {
    val context = LocalContext.current
    // Text
    val topBarTitle = context.getString(R.string.app_name)
    val offDutyTimeText = context.getString(R.string.tv_off_duty_time)
    val chineseFort = FontFamily(Font(R.font.text_font_chinese, FontWeight.Normal))

    // 颜色
    val blue = ContextCompat.getColor(context, R.color.deepBlue)
    val yellow = ContextCompat.getColor(context, R.color.moneyYellow)
    val grey = ContextCompat.getColor(context, R.color.grey)
    val topAppBarColors = TopAppBarDefaults.topAppBarColors(
        containerColor = Color(blue),
        titleContentColor = Color.White,
        scrolledContainerColor = Color(blue),
        navigationIconContentColor = Color(blue),
        actionIconContentColor = Color(blue)
    )

    var earnedToday by remember { mutableStateOf("0.00") }
    var hoursLeft by remember { mutableIntStateOf(0) }
    var minutesLeft by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        val formatter = DateTimeFormatter.ofPattern("H:mm")
        val startTimeStr = AccountSharedPreference.getUserGoToWork()
        val endTimeStr = AccountSharedPreference.getUserAfterWork()
        val restTime = AccountSharedPreference.getRestTime()

        val startTime = try { LocalTime.parse(startTimeStr, formatter) } catch (e: Exception) { null }
        val endTime = try { LocalTime.parse(endTimeStr, formatter) } catch (e: Exception) { null }

        val monthlySalary = AccountSharedPreference.getUserMonthlySalary()
        val workDays = AccountSharedPreference.getWorkDay()
        val dailySalary = if (workDays > 0) monthlySalary.toDouble() / workDays else 0.0

        while (true) {
            val now = LocalTime.now()

            if (!isTodayWorkDay()) {
                earnedToday = "0.00"
                hoursLeft = 0
                minutesLeft = 0
                secondsLeft = 0
            } else if (startTime != null && endTime != null && dailySalary > 0) {
                val totalHours = Duration.between(startTime, endTime).toMinutes().toDouble() / 60.0 - restTime
                val workedHours = calculateWorkedHours(startTime, now, restTime)

                val earned = if (workedHours > 0) dailySalary / totalHours * workedHours else 0.0
                earnedToday = String.format("%.2f", earned)

                val remaining = Duration.between(now, endTime)
                if (!remaining.isNegative) {
                    val secs = remaining.seconds
                    hoursLeft = (secs / 3600).toInt()
                    minutesLeft = ((secs % 3600) / 60).toInt()
                    secondsLeft = (secs % 60).toInt()
                } else {
                    hoursLeft = 0; minutesLeft = 0; secondsLeft = 0
                }
            }

            delay(1000)
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(blue))
    ) {
        TopAppBar(
            title = {
                Row (
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = topBarTitle,
                        style = TextStyle(
                            fontFamily = chineseFort,
                            fontSize=30.sp
                        ),
                        modifier = Modifier
                            .fillMaxHeight()
                            .wrapContentSize(Alignment.Center),

                    )
                    Icon(
                        imageVector = Settings,
                        contentDescription = "Settings",
                        modifier = Modifier
                            .padding(end = 20.dp)
                            .fillMaxHeight()
                            .wrapContentSize(Alignment.Center)
                            .clickable{ onClickSettings() }
                    )
                }
            },
            colors = topAppBarColors
        )
        Text(
            text = todayText,
            color = Color.White,
            style = TextStyle(
                fontFamily = chineseFort,
                fontSize=15.sp
            ),
            modifier = Modifier
                .padding(top = 20.dp)
                .fillMaxWidth()
                .wrapContentSize(Alignment.Center)
        )
        Text(
            text = "今天已赚",
            color = Color.White,
            style = TextStyle(
                fontFamily = chineseFort,
                fontSize=20.sp
            ),
            modifier = Modifier
                .padding(top = 20.dp)
                .fillMaxWidth()
                .wrapContentSize(Alignment.Center)
        )
        Row (
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top= 20.dp)
        ) {
            Text(
                text = "￥",
                color = Color(yellow),
                style = TextStyle(
                    fontFamily = chineseFort,
                    fontSize=30.sp,
                ),
                modifier = Modifier
                    .padding(end = 20.dp, bottom = 28.dp)
                    .wrapContentSize(Alignment.Center)
            )
            NumericRollerDouble(
                number = earnedToday.toDoubleOrNull() ?: 0.0,
                fontSize = 60,
                textColor = Color(yellow)
            )
        }
        Row (
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentSize(Alignment.Center)
        ) {
            Text(
                text = "时薪：",
                color = Color.White,
                style = TextStyle(
                    fontFamily = chineseFort,
                    fontSize=15.sp
                ),
                modifier = Modifier
                    .padding()
            )
            Text(
                text = "￥$hourlyWageText",
                color = Color(yellow),
                style = TextStyle(
                    fontFamily = chineseFort,
                    fontSize=15.sp
                ),
                modifier = Modifier
                    .padding(start = 10.dp)
            )
        }
        Text(
            text = offDutyTimeText,
            color = Color.White,
            style = TextStyle(
                fontFamily = chineseFort,
                fontSize=20.sp
            ),
            modifier = Modifier
                .padding(top = 40.dp)
                .fillMaxWidth()
                .wrapContentSize(Alignment.Center)
        )
        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
            TimeBox(hoursLeft, "时", chineseFort, blue)
            TimeBox(minutesLeft, "分", chineseFort, blue)
            TimeBox(secondsLeft, "秒", chineseFort, blue)
        }
        Column (
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(350.dp)
                .padding(top = 20.dp)
                .background(
                    shape = RoundedCornerShape(8.dp), // 圆角形状
                    color = Color.White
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
            ) {
                Text(
                    text = "距离假期：",
                    style = TextStyle(
                        fontFamily = chineseFort,
                        fontSize=18.sp
                    ),
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 15.dp, start = 15.dp)
                )
                Text(
                    text = "$holidayText  天",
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
            ) {
                Text(
                    text = "距离发薪日：",
                    style = TextStyle(
                        fontFamily = chineseFort,
                        fontSize=18.sp
                    ),
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 15.dp, start = 15.dp)
                )
                Text(
                    text = "$paySalaryDayText  天",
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
            ) {
                Text(
                    text = "本月收入：",
                    style = TextStyle(
                        fontFamily = chineseFort,
                        fontSize=18.sp
                    ),
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 15.dp, start = 15.dp)
                )
                Text(
                    text = "￥ $monthlyIncomeText",
                    style = TextStyle(
                        fontFamily = chineseFort,
                        fontSize=18.sp
                    ),
                    modifier = Modifier
                        .padding(top = 15.dp, bottom = 15.dp, end = 15.dp)
                )
            }
        }
    }
}

@Composable
fun TimeBox(value: Int, label: String, font: FontFamily, colorInt: Int) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .size(100.dp, 100.dp)
            .padding(top = 20.dp)
            .background(shape = RoundedCornerShape(8.dp), color = Color.White)
    ) {
        NumericRoller(
            number = value,
            fontSize = 30,
            textColor = Color.Black,
            modifier = Modifier.padding(top = 5.dp, bottom = 5.dp)
        )
        Text(text = label, color = Color(colorInt), style = TextStyle(fontFamily = font))
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun MainPreview() {
    Niuma_clockTheme {
        HomeUi(
            onClickSettings = {},
            todayText = "",
            hourlyWageText = "50",
            paySalaryDayText = 9,
        )
    }
}