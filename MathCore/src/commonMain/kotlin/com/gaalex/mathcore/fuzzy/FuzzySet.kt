package com.gaalex.mathcore.fuzzy

fun interface FuzzySet {
    fun membership(x: Double): Double
}
