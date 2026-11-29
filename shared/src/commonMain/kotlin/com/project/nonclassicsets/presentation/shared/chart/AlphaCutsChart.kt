package com.project.nonclassicsets.presentation.shared.chart

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import com.project.nonclassicsets.domain.model.AlphaCut
import com.project.nonclassicsets.presentation.shared.format

val AlphaCutsBoundsWidth = 124.dp

@Immutable
data class AlphaCutBar(
    val label: String,
    val cut: AlphaCut,
    val color: Color
)

@Composable
fun AlphaCutRow(
    bar: AlphaCutBar,
    viewport: ChartViewport,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 28.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            Canvas(Modifier.fillMaxWidth().height(12.dp)) {
                if (size.width <= ChartStartAxisWidth.toPx()) return@Canvas
                val plot = viewport.projection(size.width, ChartStartAxisWidth.toPx(), layoutDirection)
                val a = plot.pixelAt(bar.cut.left, size.width)
                val b = plot.pixelAt(bar.cut.right, size.width)
                clipRect(left = plot.leftFraction * size.width, right = plot.rightFraction * size.width) {
                    if (a == b) {
                        drawCircle(bar.color, radius = 2.dp.toPx(), center = Offset(a, center.y))
                    } else {
                        drawLine(bar.color, Offset(a, center.y), Offset(b, center.y), strokeWidth = 4.dp.toPx())
                    }
                }
            }
            Text(
                text = bar.label,
                modifier = Modifier.width(ChartStartAxisWidth),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = bar.cut.format(),
            modifier = Modifier.width(AlphaCutsBoundsWidth).padding(start = 4.dp, end = 12.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
