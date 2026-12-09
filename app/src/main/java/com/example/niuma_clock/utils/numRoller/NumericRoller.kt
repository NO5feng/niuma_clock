package com.example.niuma_clock.utils.numRoller

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.example.niuma_clock.ui.ClockDigits
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

@Composable
fun NumericRoller(
    number: Int,
    fontSize: Int = 60,
    modifier: Modifier = Modifier,
    textColor: Color = Color.White
) = RollingAmount(number.toString(), fontSize, modifier, textColor)

@Composable
fun RollingAmount(
    amount: String,
    fontSize: Int = 60,
    modifier: Modifier = Modifier,
    textColor: Color = Color.White
) {
    // Keep the decimal text from WorkMetrics intact; do not parse/format it again in the view.
    // Read from right to left so place values retain their positions when the number gains digits.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = modifier.clearAndSetSemantics { contentDescription = amount },
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (index in amount.lastIndex downTo 0) {
                val character = amount[index]
                if (character.isDigit()) {
                    AnimatedContent(
                        targetState = character,
                        modifier = Modifier.clipToBounds(),
                        transitionSpec = {
                            slideInVertically(tween(180)) { it } togetherWith
                                slideOutVertically(tween(180)) { -it }
                        },
                        label = "digit"
                    ) { digit ->
                        Text(digit.toString(), fontSize = fontSize.sp, color = textColor, fontFamily = ClockDigits)
                    }
                } else {
                    Text(character.toString(), fontSize = fontSize.sp, color = textColor, fontFamily = ClockDigits)
                }
            }
        }
    }
}
