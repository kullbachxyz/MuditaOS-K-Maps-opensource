package com.mudita.kompakt.commonUi.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mudita.kompakt.commonUi.colorBlack

// Strich und Lücke wie in den Systemapps des Kompakt: 2,25 dp Strich, 1,9 dp Lücke.
private val DASH_LENGTH = 2.25.dp
private val GAP_LENGTH = 1.9.dp

/**
 * Gestrichelte Haarlinie zwischen gleichrangigen Zeilen.
 *
 * Gezeichnet über den nativen Canvas mit abgeschaltetem Anti-Aliasing — Compose bietet
 * dafür keinen Schalter, und auf einem 1-Bit-Panel ist ein grau verlaufener Strich
 * schlechter lesbar als ein harter.
 */
@Composable
fun DashedHorizontalDivider(
    modifier: Modifier = Modifier,
    color: Color = colorBlack,
    strokeWidth: Dp = Dp.Hairline,
) {
    Canvas(modifier.fillMaxWidth().height(if (strokeWidth == Dp.Hairline) 1.dp else strokeWidth)) {
        val paint = dashPaint(color, if (strokeWidth == Dp.Hairline) 1f else strokeWidth.toPx())
        val y = size.height / 2f
        drawIntoCanvas { it.nativeCanvas.drawLine(0f, y, size.width, y, paint) }
    }
}

/** Dasselbe senkrecht. */
@Composable
fun DashedVerticalDivider(
    modifier: Modifier = Modifier,
    color: Color = colorBlack,
    strokeWidth: Dp = Dp.Hairline,
) {
    Canvas(modifier.fillMaxHeight().width(if (strokeWidth == Dp.Hairline) 1.dp else strokeWidth)) {
        val paint = dashPaint(color, if (strokeWidth == Dp.Hairline) 1f else strokeWidth.toPx())
        val x = size.width / 2f
        drawIntoCanvas { it.nativeCanvas.drawLine(x, 0f, x, size.height, paint) }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.dashPaint(
    color: Color,
    stroke: Float,
) = android.graphics.Paint().apply {
    isAntiAlias = false
    isDither = false
    this.color = color.toArgb()
    style = android.graphics.Paint.Style.STROKE
    strokeWidth = stroke
    pathEffect = android.graphics.DashPathEffect(
        floatArrayOf(DASH_LENGTH.toPx(), GAP_LENGTH.toPx()),
        0f,
    )
}
