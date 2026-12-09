package com.example.niuma_clock.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.niuma_clock.R

@Composable
fun SettingsUi(
    onClickMoney: () -> Unit, onClickDate: () -> Unit,
    onClickSystem: () -> Unit, onClickPaySalary: () -> Unit, onClickRestTime: () -> Unit,
    moneyText: String, dateText: String, systemText: String, paySalaryDay: Int, restTime: String,
    previewHourlyWage: String, previewDailyHours: String, previewWorkDaySummary: String,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(ClockPaper).statusBarsPadding().navigationBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.background(ClockBlueWash, CircleShape)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回", tint = ClockBlue)
            }
            Spacer(Modifier.width(10.dp))
            ClockHeading("设置", Modifier.weight(1f))
            Image(painterResource(R.drawable.horse), null, Modifier.size(39.dp))
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 5.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ClockPanel(color = ClockNavy, borderColor = ClockNavy) {
                ClockHeading("这份班值多少", color = ClockOnBlue)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PreviewValue("预计时薪", "¥$previewHourlyWage", Modifier.weight(1f), highlight = true)
                    PreviewValue("每日有效工时", previewDailyHours, Modifier.weight(1f))
                }
                HorizontalDivider(color = ClockOnBlue.copy(alpha = .18f))
                Text(previewWorkDaySummary, color = ClockOnBlue, fontSize = 13.sp)
            }
            ClockPanel {
                ClockHeading("工资")
                PreferenceRow("月薪", "¥$moneyText", onClickMoney)
                HorizontalDivider(color = ClockLine)
                PreferenceRow("发薪日", "每月 $paySalaryDay 日", onClickPaySalary)
            }
            ClockPanel {
                ClockHeading("班次")
                PreferenceRow("工作时间", dateText, onClickDate)
                HorizontalDivider(color = ClockLine)
                PreferenceRow("午休时长", "${restTime.removeSuffix(".0")} 小时", onClickRestTime)
                HorizontalDivider(color = ClockLine)
                PreferenceRow("工作制度", systemText, onClickSystem)
            }
        }
    }
}

@Composable
private fun PreviewValue(label: String, value: String, modifier: Modifier, highlight: Boolean = false) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = ClockOnBlue, fontSize = 13.sp)
        Text(value, color = if (highlight) ClockGold else ClockOnBlue, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PreferenceRow(label: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = ClockInk, fontSize = 15.sp, modifier = Modifier.weight(1f).padding(end = 9.dp))
        Text(value, color = ClockBlue, fontSize = 14.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1.3f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = ClockMuted, modifier = Modifier.size(19.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() {
    SettingsUi({}, {}, {}, {}, {}, "3000", "9:00 - 18:00", "双休", 5, "2.0", "18.63", "7.0 小时",
        "按本月预计 23 天计薪（双休）", onBack = {})
}
