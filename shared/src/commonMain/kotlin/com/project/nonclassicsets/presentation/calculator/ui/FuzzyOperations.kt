package com.project.nonclassicsets.presentation.calculator.ui

sealed interface FuzzyOperations {
    object Idle : FuzzyOperations

    sealed interface RealOperation : FuzzyOperations {
        object Plus : RealOperation
        object Minus : RealOperation
        object Multiply : RealOperation
        object Divide : RealOperation
    }

    sealed interface LogicalOperation : FuzzyOperations {
        object Intersection : LogicalOperation
        object Union : LogicalOperation
        object Complement : LogicalOperation
        object Difference : LogicalOperation
    }
}
