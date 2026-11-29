package com.project.nonclassicsets.domain.model

import androidx.compose.runtime.Immutable
import kotlin.math.sqrt

enum class DistributionCriterion { LENGTH, WEIGHTED_LENGTH }

enum class CutPosition { LEFT, MIDPOINT, RIGHT, GEOMETRIC_MEAN }

enum class ThresholdDirection { GREATER, LESS }

fun DistributionCriterion.score(cut: AlphaCut, position: CutPosition): Double {
    val length = cut.right - cut.left
    if (this == DistributionCriterion.LENGTH) return length
    val m = when (position) {
        CutPosition.LEFT -> cut.left
        CutPosition.MIDPOINT -> cut.left + length / 2.0
        CutPosition.RIGHT -> cut.right
        CutPosition.GEOMETRIC_MEAN -> geometricMean(cut.left, cut.right)
    }
    return geometricMean(length, m)
}

private fun geometricMean(first: Double, second: Double): Double {
    val product = first * second
    if (product.isFinite() && product > 0.0) return sqrt(product)
    return sqrt(first) * sqrt(second)
}

@Immutable
data class DistributionFilter(
    val criterion: DistributionCriterion = DistributionCriterion.LENGTH,
    val position: CutPosition = CutPosition.MIDPOINT,
    val direction: ThresholdDirection = ThresholdDirection.GREATER,
    val alpha2: Double = 0.7
) {
    init {
        require(alpha2 in 0.0..1.0) { "α₂ must be in [0, 1]" }
    }

    fun applyTo(outcome: ClusteringOutcome): DistributionSelection {
        val scores = buildMap {
            for (cluster in outcome.clusters) {
                for (member in cluster.members) {
                    put(member.quantity.id, criterion.score(member.cut, position))
                }
            }
        }
        val maximum = scores.values.maxOrNull() ?: 0.0
        val threshold = alpha2 * maximum
        val selectedIds = scores.filterValues { value ->
            when (direction) {
                ThresholdDirection.GREATER -> value > threshold
                ThresholdDirection.LESS -> value < threshold
            }
        }.keys
        return DistributionSelection(scores, maximum, selectedIds)
    }
}

@Immutable
data class DistributionSelection(
    val scores: Map<String, Double>,
    val maximum: Double,
    val selectedIds: Set<String>
)
