package com.example.niuma_clock.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val ClockPaper = Color(0xFFF4F1EB)
internal val ClockCard = Color(0xFFFFFCF6)
internal val ClockLine = Color(0xFFE0DBD0)
internal val ClockInk = Color(0xFF223247)
internal val ClockMuted = Color(0xFF526073)
internal val ClockBlue = Color(0xFF355676)
internal val ClockNavy = Color(0xFF293F59)
internal val ClockScreen = Color(0xFF1D3047)
internal val ClockGold = Color(0xFFF1CB82)
internal val ClockBlueWash = Color(0xFFE4EBF1)
internal val ClockGoldWash = Color(0xFFF5E9D1)
internal val ClockOnBlue = Color(0xFFDDE7EF)
internal val ClockCardShape = RoundedCornerShape(20.dp)

@Composable
internal fun ClockPanel(
    modifier: Modifier = Modifier,
    color: Color = ClockCard,
    borderColor: Color = ClockLine,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier.fillMaxWidth().clip(ClockCardShape).background(color).border(1.dp, borderColor, ClockCardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
        content = content
    )
}

@Composable
internal fun ClockHeading(text: String, modifier: Modifier = Modifier, color: Color = ClockInk) {
    Text(text, modifier, color = color, fontFamily = ClockHandwriting, fontSize = 25.sp, lineHeight = 30.sp)
}
