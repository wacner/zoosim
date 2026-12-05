package com.wacner.zoosim.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.wacner.zoosim.ui.theme.AgroGreen

@Composable
fun WeightTrendChart(
    values: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = AgroGreen
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
    ) {
        if (values.size < 2) return@Canvas
        val minV = values.min()
        val maxV = values.max()
        val range = (maxV - minV).takeIf { it > 0f } ?: 1f
        val stepX = size.width / (values.size - 1)
        val path = Path()
        values.forEachIndexed { index, value ->
            val x = index * stepX
            val y = size.height - ((value - minV) / range) * size.height * 0.9f - size.height * 0.05f
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            drawCircle(
                color = lineColor,
                radius = 4f,
                center = Offset(x, y)
            )
        }
        drawPath(path, color = lineColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f))
    }
}
