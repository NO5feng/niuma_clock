package com.example.niuma_clock.utils.numRoller

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.niuma_clock.R
import com.hadi.numericroller.rememberWheelScrollState

@Composable
fun DigitRoller(
    digit: Char,
    fontSize: Int = 60,
    canAnimate: Boolean,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    val wheelScrollState = rememberWheelScrollState()
    LaunchedEffect(digit, canAnimate) {
        if (!wheelScrollState.isInitialized) return@LaunchedEffect
        val index = getDigitIndex(digit)
        if (canAnimate) wheelScrollState.animateScrollToIndex(index)
        else           wheelScrollState.scrollToIndex(index)
    }

    Layout(
        modifier = modifier.clipToBounds(),
        measurePolicy = { measurables, constraints ->
            val placeables = measurables.map { it.measure(constraints) }
            val maxH = placeables.maxOf { it.height }
            val maxW = placeables.maxOf { it.width }
            wheelScrollState.updateItemHeight(maxH)
            layout(maxW, maxH) {
                var offsetY = wheelScrollState.value
                placeables.forEach { p ->
                    val y = offsetY + (maxH - p.height)
                    p.placeRelative((maxW - p.width) / 2, y)
                    offsetY += maxH
                }
            }
        },
        content = {
            getWheelItems().forEach { ch ->
                Text(
                    text = ch.toString(),
                    fontSize = fontSize.sp,
                    color = textColor,
                    style = getCharacterTextStyle_digital()
                )
            }
        }
    )
}

@Composable
fun getCharacterTextStyle_digital() =
    TextStyle(fontFamily = FontFamily(Font(R.font.text_font_digital, FontWeight.Normal)))

private fun getWheelItems(): List<String> {
    return listOf("", *(0..9).map { it.toString() }.toTypedArray())
}

private fun getDigitIndex(digit: Char): Int {
    return getWheelItems().indexOfFirst { it == digit.toString() }
}

//@Composable
//private fun DigitWheelPreview() {
//    DigitRoller(digit = '8', canAnimate = false)
//}