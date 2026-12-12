package com.project.nonclassicsets.domain.model

import androidx.compose.runtime.Immutable
import com.gaalex.mathcore.interval.Interval

@Immutable
data class AlphaCut(
    val left: Double,
    val right: Double
)

internal fun AlphaCut.toInterval(): Interval = Interval(left, right)

@Immutable
data class QuantityWithCut(
    val quantity: FuzzyQuantity,
    val mode: Double,
    val cut: AlphaCut
)
