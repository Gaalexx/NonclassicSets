package com.project.nonclassicsets.presentation.calculator.state

import androidx.compose.runtime.Immutable
import com.gaalex.mathcore.fuzzy.FuzzySet
import com.project.nonclassicsets.presentation.calculator.viewmodel.CalculatorViewModelCommands.ChangeParameters
import com.project.nonclassicsets.presentation.shared.chart.ChartScale

@Immutable
data class CalculatorViewModelState(
    val parameters: ChangeParameters,
    val result: FuzzySet,
    val resultCurve: List<Double>,
    val resultScale: ChartScale
)
