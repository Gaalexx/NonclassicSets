package com.project.nonclassicsets.domain.model

import androidx.compose.runtime.Immutable
import kotlin.math.pow

@Immutable
data class InclusionPoint(
    val member: QuantityWithCut,
    val width: Double,
    val probability: Double
) {
    fun exceeds(threshold: Double): Boolean = probability > threshold
}

fun ClusteringOutcome.inclusionPoints(): List<InclusionPoint> {
    val members = clusters.flatMap { it.members }
    val weights = members.map { it.inclusionWeight() }
    val maximum = weights.maxWithOrNull(compareBy({ it.exponent }, { it.significand })) ?: return emptyList()
    return members.mapIndexed { index, member ->
        InclusionPoint(member, width = member.cut.toInterval().width, probability = weights[index].relativeTo(maximum))
    }
}

// Keep the binary exponent separate so even products outside the Double range can be compared.
private data class BinaryWeight(val significand: Double, val exponent: Int) {
    fun relativeTo(maximum: BinaryWeight): Double {
        if (significand == 0.0) return 0.0
        val ratio = significand / maximum.significand
        // The extra factor of two preserves rounding at the smallest subnormal probability.
        return (ratio / 2.0) * 2.0.pow(exponent - maximum.exponent + 1)
    }
}

private fun QuantityWithCut.inclusionWeight(): BinaryWeight {
    val sum = cut.left + cut.right
    if (mode == 0.0 || sum == 0.0) return BinaryWeight(0.0, Int.MIN_VALUE)
    // Keep the midpoint's factor of one half in its exponent (including subnormal endpoints).
    val overflow = !sum.isFinite()
    val scaledSum = if (overflow) cut.toInterval().midpoint else sum
    val sumExponent = positiveBinaryExponent(scaledSum)
    val modeExponent = positiveBinaryExponent(mode)
    val product = (scaledSum / 2.0.pow(sumExponent)) * (mode / 2.0.pow(modeExponent))
    val exponent = sumExponent + modeExponent - if (overflow) 0 else 1
    return if (product >= 2.0) BinaryWeight(product / 2.0, exponent + 1) else BinaryWeight(product, exponent)
}

// floor(log2(value)), including subnormals, with no rounding near powers of two.
private fun positiveBinaryExponent(value: Double): Int {
    val bits = value.toBits()
    val biasedExponent = (bits ushr 52).toInt()
    return if (biasedExponent == 0) -1074 + (63 - bits.countLeadingZeroBits()) else biasedExponent - 1023
}
