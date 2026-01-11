package com.example.mybank.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun SimpleLineChart(
    dataPoints: List<Double>,
    lineColor: Color = Color(0xFF00E5FF),
    modifier: Modifier = Modifier.fillMaxWidth().height(200.dp)
) {
    if (dataPoints.size < 2) return

    val animationProgress = remember { Animatable(0f) }
    LaunchedEffect(dataPoints) {
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1500)
        )
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val maxVal = (dataPoints.maxOrNull() ?: 1.0).coerceAtLeast(1.0)
        val minVal = (dataPoints.minOrNull() ?: 0.0).coerceAtMost(maxVal - 1.0)
        val range = (maxVal - minVal).coerceAtLeast(1.0)

        fun toX(index: Int): Float = (index.toFloat() / (dataPoints.size - 1)) * width
        fun toY(value: Double): Float = (height - ((value - minVal) / range * height).toFloat()).coerceIn(0f, height)

        val points = dataPoints.mapIndexed { index, value ->
            Offset(toX(index), toY(value))
        }

        val path = Path().apply {
            if (points.isNotEmpty()) {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val prev = points[i - 1]
                    val curr = points[i]
                    val cp1 = Offset(prev.x + (curr.x - prev.x) / 2f, prev.y)
                    val cp2 = Offset(prev.x + (curr.x - prev.x) / 2f, curr.y)
                    cubicTo(cp1.x, cp1.y, cp2.x, cp2.y, curr.x, curr.y)
                }
            }
        }

        val measure = PathMeasure()
        measure.setPath(path, false)
        val animatedPath = Path()
        measure.getSegment(0f, measure.length * animationProgress.value, animatedPath, true)

        val fillPath = Path().apply {
            addPath(animatedPath)
            if (points.isNotEmpty()) {
                val lastIdx = ((points.size - 1) * animationProgress.value).toInt().coerceIn(0, points.size - 1)
                lineTo(points[lastIdx].x, height)
                lineTo(points.first().x, height)
                close()
            }
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.2f), Color.Transparent),
                startY = 0f,
                endY = height
            )
        )

        drawPath(
            path = animatedPath,
            color = lineColor,
            style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
