package com.project.nonclassicsets.presentation.calculator.viewmodel

import androidx.lifecycle.ViewModel
import com.project.nonclassicsets.domain.model.FuzzyCalculation
import com.project.nonclassicsets.domain.model.FuzzyQuantity
import com.project.nonclassicsets.domain.usecases.MathUseCase
import com.project.nonclassicsets.presentation.calculator.state.CalculatorViewModelState
import com.project.nonclassicsets.presentation.calculator.ui.FuzzyOperations
import com.project.nonclassicsets.presentation.calculator.viewmodel.CalculatorViewModelCommands.ChangeParameters
import com.project.nonclassicsets.presentation.shared.chart.CURVE_POINTS
import com.project.nonclassicsets.presentation.shared.chart.chartScaleBetween
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class CalculatorViewModel(
    private val mathUseCase: MathUseCase
) : ViewModel() {
    private val _state = MutableStateFlow<CalculatorViewModelState?>(null)
    val state = _state.asStateFlow()

    suspend fun onEvent(event: CalculatorViewModelCommands) {
        when (event) {
            is ChangeParameters -> changeParameters(event)
        }
    }

    private suspend fun changeParameters(parameters: ChangeParameters) {
        _state.value = null
        val first = if (parameters.firstK1 != null && parameters.firstK2 != null) {
            FuzzyQuantity(id = "1", name = "1", k1 = parameters.firstK1, k2 = parameters.firstK2)
        } else return
        val second = if (parameters.secondK1 != null && parameters.secondK2 != null) {
            FuzzyQuantity(id = "2", name = "2", k1 = parameters.secondK1, k2 = parameters.secondK2)
        } else null
        if (second == null && parameters.operation != FuzzyOperations.LogicalOperation.Complement) return

        _state.value = withContext(Dispatchers.Default) {
            mathUseCase.calculate(first, second, parameters.operation).getOrNull()?.let { chartState(parameters, it) }
        }
    }

    private fun chartState(parameters: ChangeParameters, calculation: FuzzyCalculation): CalculatorViewModelState? {
        val scale = chartScaleBetween(calculation.plotRange.left, calculation.plotRange.right)
        if (scale.span <= 0.0 || !scale.span.isFinite()) return null

        return try {
            val curve = List(CURVE_POINTS) { calculation.value.membership(scale.xAt(it, CURVE_POINTS)) }
            CalculatorViewModelState(parameters, calculation.value, curve, scale)
        } catch (_: ArithmeticException) {
            null
        }
    }

}
