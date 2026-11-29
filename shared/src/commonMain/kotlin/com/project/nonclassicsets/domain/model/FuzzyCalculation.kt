package com.project.nonclassicsets.domain.model

import com.gaalex.mathcore.fuzzy.FuzzySet
import com.gaalex.mathcore.interval.Interval

data class FuzzyCalculation(val value: FuzzySet, val plotRange: Interval)
