package com.gaalex.mathcore.fuzzy

import com.gaalex.mathcore.interval.Interval

interface FuzzyValue : FuzzySet {
    suspend fun alphaCut(alpha: Double): Interval
}
