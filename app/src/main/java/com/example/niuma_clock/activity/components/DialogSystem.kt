package com.example.niuma_clock.activity.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.niuma_clock.ui.theme.Niuma_clockTheme

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogSystem(
    onConfirm: (String) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val blue = ContextCompat.getColor(context, R.color.deepBlue)
    val chineseFort = FontFamily(Font(R.font.text_font_chinese, FontWeight.Normal))


    ModalBottomSheet(
        onDismissRequest = onCancel,
        containerColor = Color.White
    ) {
        Box(
            modifier = Modifier
                .height(250.dp)

        ) {
            Column(
                Modifier.fillMaxWidth(),
            ) {
                Row (
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .clickable { onConfirm("双休") }
                ) {
                    Text(
                        text = "双休",
                        color = Color(blue),
                        style = TextStyle(
                            fontFamily = chineseFort,
                            fontSize = 18.sp
                        )
                    )
                }
                Row (
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .clickable { onConfirm("单休") }
                ) {
                    Text(
                        text = "单休",
                        color = Color(blue),
                        style = TextStyle(
                            fontFamily = chineseFort,
                            fontSize = 18.sp
                        )
                    )
                }
                Row (
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .clickable { onConfirm("核动力牛马 (不休息)") }
                ) {
                    Text(
                        text = "核动力牛马 (不休息)",
                        color = Color(blue),
                        style = TextStyle(
                            fontFamily = chineseFort,
                            fontSize = 18.sp
                        )
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun DialogSystemUi() {
    Niuma_clockTheme {
        DialogSystem(
            onConfirm = {},
            onCancel = {}
        )
    }
}