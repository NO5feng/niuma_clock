package com.example.niuma_clock.ui.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Home: ImageVector
    get() {
        if (_undefined != null) {
            return _undefined!!
        }
        _undefined = ImageVector.Builder(
            name = "Home",
            defaultWidth = 15.dp,
            defaultHeight = 15.dp,
            viewportWidth = 15f,
            viewportHeight = 15f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)),
                fillAlpha = 1.0f,
                stroke = null,
                strokeAlpha = 1.0f,
                strokeLineWidth = 1.0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 1.0f,
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(7.07926f, 0.222253f)
                curveTo(7.3128f, -0.0074f, 7.6873f, -0.0074f, 7.9208f, 0.2223f)
                lineTo(14.6708f, 6.86227f)
                curveTo(14.907f, 7.0946f, 14.9101f, 7.4745f, 14.6778f, 7.7108f)
                curveTo(14.4454f, 7.947f, 14.0655f, 7.9501f, 13.8293f, 7.7177f)
                lineTo(13f, 6.90201f)
                verticalLineTo(12.5f)
                curveTo(13f, 12.7761f, 12.7762f, 13f, 12.5f, 13f)
                horizontalLineTo(2.50002f)
                curveTo(2.2239f, 13f, 2f, 12.7761f, 2f, 12.5f)
                verticalLineTo(6.90201f)
                lineTo(1.17079f, 7.71773f)
                curveTo(0.9346f, 7.9501f, 0.5547f, 7.947f, 0.3223f, 7.7108f)
                curveTo(0.0899f, 7.4745f, 0.093f, 7.0946f, 0.3293f, 6.8623f)
                lineTo(7.07926f, 0.222253f)
                close()
                moveTo(7.50002f, 1.49163f)
                lineTo(12f, 5.91831f)
                verticalLineTo(12f)
                horizontalLineTo(10f)
                verticalLineTo(8.49999f)
                curveTo(10f, 8.2239f, 9.7762f, 8f, 9.5f, 8f)
                horizontalLineTo(6.50002f)
                curveTo(6.2239f, 8f, 6f, 8.2239f, 6f, 8.5f)
                verticalLineTo(12f)
                horizontalLineTo(3.00002f)
                verticalLineTo(5.91831f)
                lineTo(7.50002f, 1.49163f)
                close()
                moveTo(7.00002f, 12f)
                horizontalLineTo(9.00002f)
                verticalLineTo(8.99999f)
                horizontalLineTo(7.00002f)
                verticalLineTo(12f)
                close()
            }
        }.build()
        return _undefined!!
    }

private var _undefined: ImageVector? = null
