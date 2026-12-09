package com.example.niuma_clock.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.niuma_clock.R
import com.example.niuma_clock.ui.home.HomeUiState
import com.example.niuma_clock.ui.icon.Settings
import com.example.niuma_clock.utils.numRoller.RollingAmount

@Composable
fun HomeScreenContainer(uiState: HomeUiState, onClickSettings: () -> Unit) {
    Column(Modifier.fillMaxSize().background(ClockPaper).statusBarsPadding().navigationBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 22.dp, end = 18.dp, top = 8.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.cattle),
                contentDescription = null,
                // The transparent asset puts more of the outline below its center.
                modifier = Modifier.offset(y = (-2).dp).size(32.dp),
                colorFilter = ColorFilter.tint(ClockBlue)
            )
            Spacer(Modifier.width(11.dp))
            ClockHeading(stringResource(R.string.app_name), Modifier.weight(1f))
            IconButton(onClick = onClickSettings, modifier = Modifier.background(ClockBlueWash, CircleShape)) {
                Icon(Settings, "设置", tint = ClockBlue, modifier = Modifier.offset(y = (-0.5).dp).size(23.dp))
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 5.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PayDisplay(uiState)
            CountdownDisplay(uiState)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HorizonCard("距离假期", uiState.holidayText, ClockBlueWash, Modifier.weight(1f))
                HorizonCard("距离发薪", uiState.paySalaryDayText?.toString() ?: "-", ClockGoldWash, Modifier.weight(1f))
            }
            ClockPanel {
                Row(
                    Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        ClockHeading("本月收入")
                        Text("不含今天", color = ClockMuted, fontSize = 12.sp)
                    }
                    Text("¥${uiState.monthlyIncomeText}", color = ClockInk, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun PayDisplay(state: HomeUiState) {
    ClockPanel(color = ClockNavy, borderColor = ClockNavy) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            ClockHeading("今天已赚", Modifier.weight(1f), color = ClockOnBlue)
            Text(
                if (state.loading) "读取中" else "按秒计薪",
                color = ClockOnBlue, fontSize = 12.sp,
                modifier = Modifier.background(ClockScreen, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
        BoxWithConstraints(
            Modifier.fillMaxWidth().background(ClockScreen, RoundedCornerShape(14.dp))
                .border(1.dp, ClockOnBlue.copy(alpha = .14f), RoundedCornerShape(14.dp))
                .padding(horizontal = 11.dp, vertical = 7.dp)
        ) {
            val scale = LocalDensity.current.fontScale
            val size = ((maxWidth.value - 64f * scale) /
                (state.earnedToday.length.coerceAtLeast(4) * .66f * scale)).toInt().coerceIn(12, 60)
            CenteredMoney(state.earnedToday, size, ClockGold)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(state.todayText.ifBlank { "正在读取今日班次" }, Modifier.weight(1f).padding(end = 9.dp),
                color = ClockOnBlue, fontSize = 12.sp)
            Text("时薪 ¥${state.hourlyWageText}", color = ClockOnBlue, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun CountdownDisplay(state: HomeUiState) {
    ClockPanel {
        ClockHeading(stringResource(R.string.tv_off_duty_time))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TimeTile(state.hoursLeft, "时", Modifier.weight(1f))
            TimeTile(state.minutesLeft, "分", Modifier.weight(1f))
            TimeTile(state.secondsLeft, "秒", Modifier.weight(1f))
        }
    }
}

@Composable
private fun TimeTile(value: Int, label: String, modifier: Modifier) {
    Column(
        modifier.background(ClockBlueWash, RoundedCornerShape(13.dp)).padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RollingAmount(value.toString().padStart(2, '0'), fontSize = 32, textColor = ClockNavy)
        Text(label, color = ClockMuted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 3.dp))
    }
}

@Composable
private fun HorizonCard(label: String, value: String, tint: Color, modifier: Modifier) {
    ClockPanel(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Box(Modifier.size(11.dp).background(tint, CircleShape).border(1.dp, ClockMuted.copy(alpha = .35f), CircleShape))
            Text(label, color = ClockMuted, fontFamily = ClockHandwriting, fontSize = 17.sp, lineHeight = 22.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(when (value) { "-" -> "—"; "0" -> "今天"; else -> value }, color = ClockInk, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
            if (value != "-" && value != "0") Text("天", color = ClockMuted, fontSize = 12.sp)
        }
    }
}
// The amount owns the centerline. The currency mark sits outside it, not inside a centered row.
@Composable
private fun CenteredMoney(amount: String, digitSize: Int, color: Color) {
    Layout(
        modifier = Modifier.fillMaxWidth(),
        content = {
            Text("¥", color = color, fontSize = 19.sp)
            RollingAmount(amount = amount, fontSize = digitSize, textColor = color)
        }
    ) { children, parent ->
        val gap = 8.dp.roundToPx()
        val symbol = children[0].measure(Constraints(maxWidth = parent.maxWidth, maxHeight = parent.maxHeight))
        val digits = children[1].measure(Constraints(
            maxWidth = (parent.maxWidth - 2 * (symbol.width + gap)).coerceAtLeast(0),
            maxHeight = parent.maxHeight
        ))
        val height = maxOf(symbol.height, digits.height)
        layout(parent.maxWidth, height) {
            val left = (parent.maxWidth - digits.width) / 2
            digits.place(left, (height - digits.height) / 2)
            symbol.place(left - gap - symbol.width, (height - symbol.height) / 2)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    HomeScreenContainer(
        HomeUiState(loading = false, todayText = "12月 9日 周三 工作日", earnedToday = "68.42",
            hourlyWageText = "25.00", hoursLeft = 3, minutesLeft = 8, secondsLeft = 12,
            holidayText = "3", paySalaryDayText = 7, monthlyIncomeText = "1200.00"),
        onClickSettings = {}
    )
}
