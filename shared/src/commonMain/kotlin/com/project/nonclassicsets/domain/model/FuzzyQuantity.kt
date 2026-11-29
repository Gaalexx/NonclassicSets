package com.project.nonclassicsets.domain.model

import androidx.compose.runtime.Immutable
import com.gaalex.mathcore.fuzzy.FisherFuzzyValue
import com.gaalex.mathcore.fuzzy.FisherParameters

@Immutable
data class FuzzyQuantity(
    val id: String,
    val name: String?,
    val k1: Double,
    val k2: Double
)

internal fun FuzzyQuantity.toFisherValue() = FisherFuzzyValue(FisherParameters(k1, k2))

@Immutable
data class FuzzyQuantityDraft(
    val name: String?,
    val k1: Double,
    val k2: Double
)
