package com.project.nonclassicsets.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class InclusionPointTest {
    @Test
    fun usesEachMembersCutAndModeAcrossClusters() {
        val first = member("1", 0.125, 0.875, mode = 0.5)
        val second = member("2", 1.0, 3.0, mode = 2.0)
        val third = first.copy(quantity = first.quantity.copy(id = "3"))
        val outcome = ClusteringOutcome(
            alpha = 0.0625,
            stopMode = StopMode.ByCount(2),
            clusters = listOf(Cluster(1, listOf(first, second)), Cluster(2, listOf(third)))
        )

        val points = outcome.inclusionPoints()
        assertEquals(listOf(first, second, third), points.map { it.member })
        assertEquals(listOf(0.75, 2.0, 0.75), points.map { it.width })
        assertEquals(listOf(0.0625, 1.0, 0.0625), points.map { it.probability })
        assertEquals(listOf(second), points.filter { it.exceeds(outcome.alpha) }.map { it.member })
        assertTrue(points[1].exceeds(0.9))
        assertFalse(points[1].exceeds(1.0))
    }

    @Test
    fun keepsZeroWidthCutsAtAlphaOneAndHandlesModeAtZero() {
        val members = listOf(member("1", 0.0, 0.0, mode = 0.0), member("2", 1.0, 1.0, mode = 1.0))
        val outcome = ClusteringOutcome(1.0, StopMode.ByCount(1), listOf(Cluster(1, members)))

        val points = outcome.inclusionPoints()
        assertEquals(listOf(0.0, 0.0), points.map { it.width })
        assertEquals(listOf(0.0, 1.0), points.map { it.probability })
        assertTrue(points.none { it.exceeds(outcome.alpha) })
    }

    @Test
    fun allZeroScoresGiveZeroProbability() {
        val members = listOf(member("1", 0.0, 1.0, 0.0), member("2", 0.0, 2.0, 0.0))
        val outcome = ClusteringOutcome(0.5, StopMode.ByCount(1), listOf(Cluster(1, members)))
        assertEquals(listOf(0.0, 0.0), outcome.inclusionPoints().map { it.probability })
    }

    @Test
    fun normalizesWhenRawProductsOverflowOrUnderflow() {
        for (maximum in listOf(Double.MAX_VALUE, 2 * Double.MIN_VALUE)) {
            val half = maximum / 2
            val members = listOf(member("1", maximum, maximum, maximum), member("2", half, half, half))
            val outcome = ClusteringOutcome(1.0, StopMode.ByCount(1), listOf(Cluster(1, members)))
            assertEquals(listOf(1.0, 0.25), outcome.inclusionPoints().map { it.probability })
        }
    }

    private fun member(id: String, left: Double, right: Double, mode: Double) = QuantityWithCut(
        quantity = FuzzyQuantity(id, null, k1 = mode * 4.0 + 2.0, k2 = 2.0),
        mode = mode,
        cut = AlphaCut(left, right)
    )
}
