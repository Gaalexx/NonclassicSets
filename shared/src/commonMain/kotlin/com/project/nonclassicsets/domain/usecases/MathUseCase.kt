package com.project.nonclassicsets.domain.usecases

import com.gaalex.mathcore.fuzzy.AlphaLevelFuzzyValue
import com.project.nonclassicsets.domain.model.FuzzyCalculation
import com.project.nonclassicsets.domain.model.FuzzyQuantity
import com.project.nonclassicsets.domain.repository.FuzzyMathRepository
import com.project.nonclassicsets.presentation.calculator.ui.FuzzyOperations
import com.project.nonclassicsets.presentation.calculator.ui.FuzzyOperations.LogicalOperation
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CancellationException

@Inject
@SingleIn(AppScope::class)
class MathUseCase(
    private val mathRepo: FuzzyMathRepository
) {
    suspend fun calculate(
        first: FuzzyQuantity,
        second: FuzzyQuantity?,
        operation: FuzzyOperations
    ): Result<FuzzyCalculation> = try {
        when (operation) {
            LogicalOperation.Intersection -> mathRepo.intersection(first, requireNotNull(second))
            LogicalOperation.Union -> mathRepo.union(first, requireNotNull(second))
            LogicalOperation.Complement -> mathRepo.complement(first)
            LogicalOperation.Difference -> mathRepo.difference(first, requireNotNull(second))
            is FuzzyOperations.RealOperation -> operate(first, requireNotNull(second), operation).map {
                FuzzyCalculation(it, it.levels.first().cut)
            }
            FuzzyOperations.Idle -> Result.failure(IllegalArgumentException("Choose an operation"))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun operate(
        first: FuzzyQuantity,
        second: FuzzyQuantity,
        operation: FuzzyOperations.RealOperation
    ): Result<AlphaLevelFuzzyValue> = when (operation) {
        FuzzyOperations.RealOperation.Divide -> mathRepo.divide(first, second)
        FuzzyOperations.RealOperation.Minus -> mathRepo.subtract(first, second)
        FuzzyOperations.RealOperation.Multiply -> mathRepo.multiply(first, second)
        FuzzyOperations.RealOperation.Plus -> mathRepo.add(first, second)
    }
}
