package com.example.niuma_clock.utils.numRoller

import android.annotation.SuppressLint
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.EaseOutExpo
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.hadi.numericroller.AnimationTracker

@SuppressLint("RememberReturnType")
@Composable
fun NumericRoller(
    number: Int,
    fontSize: Int = 60,
    modifier: Modifier = Modifier,
    textColor: Color = Color.White
) {
    val digitsArray = generateDigitsArray(number)
    val animationTracker = remember { AnimationTracker() }
    LaunchedEffect(number) { animationTracker.numberOfTrackedInputChanges++ }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = modifier.animateContentSize(getSizeChangeAnimationSpec()),
            verticalAlignment = Alignment.Bottom
        ) {
            digitsArray.forEach { character ->
                DigitRoller(
                    digit = character,
                    canAnimate = animationTracker.canAnimate,
                    fontSize = fontSize,
                    textColor = textColor
                )
            }
        }
    }
}

@SuppressLint("RememberReturnType")
@Composable
fun NumericRollerDouble(
    number: Double,
    decimalPlaces: Int = 2,
    fontSize: Int = 60,
    modifier: Modifier = Modifier,
    textColor: Color = Color.White
) {
    val formatPattern = if (decimalPlaces <= 0) "%.0f" else "%.${decimalPlaces}f"
    val formatted = String.format(java.util.Locale.getDefault(), formatPattern, number)
    val digitsArray = generateDigitsDoubleArray(formatted)
    val animationTracker = remember { AnimationTracker() }
    LaunchedEffect(formatted) { animationTracker.numberOfTrackedInputChanges++ }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = modifier.animateContentSize(getSizeChangeAnimationSpec()),
            verticalAlignment = Alignment.Bottom
        ) {
            digitsArray.forEach { character ->
                if (character == '.') {
                    Text(
                        text = ".",
                        fontSize = fontSize.sp,
                        color = textColor,
                        style = getCharacterTextStyle_digital()
                    )
                } else {
                    DigitRoller(
                        digit = character,
                        canAnimate = animationTracker.canAnimate,
                        fontSize = fontSize,
                        textColor = textColor
                    )
                }
            }
        }
    }
}

@Composable
private fun generateDigitsDoubleArray(numberStr: String): CharArray {
    // 右对齐（原实现是倒序），保持一致
    return numberStr.toCharArray().reversedArray()
}


fun getSizeChangeAnimationSpec(): FiniteAnimationSpec<IntSize> {
    return tween(2000, easing = EaseOutExpo)
}

@Composable
private fun generateDigitsArray(price: Int): CharArray {
    val rawDigitsArray = price.toString().toCharArray().reversedArray()
    return rawDigitsArray
}