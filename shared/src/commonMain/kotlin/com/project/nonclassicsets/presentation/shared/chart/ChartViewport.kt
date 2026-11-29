package com.project.nonclassicsets.presentation.shared.chart

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.LayoutDirection
import com.patrykandpatrick.vico.compose.cartesian.CartesianDrawingContext
import com.patrykandpatrick.vico.compose.cartesian.decoration.Decoration

class ChartViewport(private val scale: ChartScale) : Decoration {
    private var measured by mutableStateOf<PlotProjection?>(null)

    override fun drawOverLayers(context: CartesianDrawingContext) = with(context) {
        val bounds = layerBounds
        val unitsPerPixel = ranges.xStep / layerDimensions.xSpacing * layoutDirectionMultiplier
        val start = if (isLtr) bounds.left else bounds.right
        val minXPixel = start + layoutDirectionMultiplier * layerDimensions.startPadding - scroll
        measured = PlotProjection(
            leftX = ranges.minX + (bounds.left - minXPixel) * unitsPerPixel,
            rightX = ranges.minX + (bounds.right - minXPixel) * unitsPerPixel,
            leftFraction = bounds.left / canvasWidth,
            rightFraction = bounds.right / canvasWidth,
        )
    }

    internal fun projection(width: Float, axisWidth: Float, direction: LayoutDirection): PlotProjection {
        measured?.let { return it }
        val axisFraction = axisWidth / width
        return if (direction == LayoutDirection.Ltr) {
            PlotProjection(scale.xMin, scale.xMax, axisFraction, 1f)
        } else {
            PlotProjection(scale.xMax, scale.xMin, 0f, 1f - axisFraction)
        }
    }
}

internal data class PlotProjection(
    val leftX: Double,
    val rightX: Double,
    val leftFraction: Float,
    val rightFraction: Float,
) {
    fun pixelAt(x: Double, width: Float): Float {
        val fraction = (x - leftX) / (rightX - leftX)
        return (leftFraction + fraction * (rightFraction - leftFraction)).toFloat() * width
    }
}
