package com.project.nonclassicsets.presentation.clusteringresult.ui

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.project.nonclassicsets.domain.model.InclusionPoint
import com.project.nonclassicsets.presentation.shared.formatDecimal
import nonclassicsets.shared.generated.resources.Res
import nonclassicsets.shared.generated.resources.scatter_description
import org.jetbrains.compose.resources.stringResource
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

private const val TickIntervals = 4

@Composable
internal fun InclusionScatterChart(
    modifier: Modifier,
    highlighted: List<InclusionPoint>,
    remaining: List<InclusionPoint>,
    threshold: Double?,
) {
    val xMax = remember(highlighted, remaining) {
        axisMaximum((highlighted + remaining).maxOf { it.width })
    }
    val xLabels = tickLabels(xMax)
    val yLabels = tickLabels(1.0)
    val colors = MaterialTheme.colorScheme
    val description = stringResource(Res.string.scatter_description, highlighted.size + remaining.size)
    Canvas(modifier.semantics { contentDescription = description }) {
        val gap = 8.dp.toPx()
        val left = yLabels.maxOf { it.size.width } + gap
        val right = size.width - xLabels.last().size.width / 2f - gap
        val top = yLabels.last().size.height / 2f + gap
        val bottom = size.height - xLabels.maxOf { it.size.height } - gap
        if (right <= left || bottom <= top) return@Canvas

        fun xPixel(value: Double) = left + (value / xMax).toFloat() * (right - left)
        fun yPixel(probability: Double) = bottom - probability.toFloat() * (bottom - top)

        for (index in 0..TickIntervals) {
            val fraction = index.toFloat() / TickIntervals
            val x = left + fraction * (right - left)
            val y = bottom - fraction * (bottom - top)
            val lineColor = if (index == 0) colors.outline else colors.outlineVariant.copy(alpha = 0.55f)
            drawLine(lineColor, Offset(x, top), Offset(x, bottom), 1.dp.toPx())
            drawLine(lineColor, Offset(left, y), Offset(right, y), 1.dp.toPx())
            val xLabel = xLabels[index]
            val yLabel = yLabels[index]
            drawText(xLabel, topLeft = Offset(x - xLabel.size.width / 2f, bottom + gap))
            drawText(yLabel, topLeft = Offset(left - gap - yLabel.size.width, y - yLabel.size.height / 2f))
        }
        threshold?.let { drawThreshold(colors.tertiary, left, right, yPixel(it)) }
        remaining.forEach {
            drawMarker(colors.outline, false, Offset(xPixel(it.width), yPixel(it.probability)))
        }
        highlighted.forEach {
            drawMarker(colors.primary, true, Offset(xPixel(it.width), yPixel(it.probability)))
        }
    }
}

private fun axisMaximum(value: Double): Double {
    if (value == 0.0) return 1.0
    val magnitude = 10.0.pow(floor(log10(value)))
    if (magnitude == 0.0) return value
    val multiplier = listOf(1, 2, 4, 8, 10).firstOrNull { it * magnitude >= value } ?: return value
    return (multiplier * magnitude).takeIf { it.isFinite() } ?: value
}

@Composable
private fun tickLabels(maximum: Double): List<TextLayoutResult> {
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    return remember(maximum, style, measurer) {
        List(TickIntervals + 1) { index ->
            val value = maximum * (index.toDouble() / TickIntervals)
            val raw = value.toString()
            val label = if ('E' in raw) {
                raw.substringBefore('E').toDouble().formatDecimal(2) + "e" + raw.substringAfter('E')
            } else {
                value.formatDecimal(4)
            }
            measurer.measure(label, style)
        }
    }
}

private fun DrawScope.drawMarker(color: Color, highlighted: Boolean, position: Offset) {
    drawCircle(
        color = color,
        radius = if (highlighted) 4.dp.toPx() else 3.5.dp.toPx(),
        center = position,
        style = if (highlighted) Fill else Stroke(1.5.dp.toPx())
    )
}

private fun DrawScope.drawThreshold(color: Color, left: Float, right: Float, y: Float) {
    drawLine(
        color, Offset(left, y), Offset(right, y), strokeWidth = 1.5.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))
    )
}
