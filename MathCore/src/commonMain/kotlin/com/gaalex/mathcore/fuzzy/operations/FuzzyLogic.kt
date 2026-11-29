package com.gaalex.mathcore.fuzzy.operations

import com.gaalex.mathcore.fuzzy.FuzzySet

class FuzzyLogic {
    fun intersection(a: FuzzySet, b: FuzzySet): FuzzySet =
        FuzzySet { x -> minOf(a.membership(x), b.membership(x)) }

    fun union(a: FuzzySet, b: FuzzySet): FuzzySet =
        FuzzySet { x -> maxOf(a.membership(x), b.membership(x)) }

    fun complement(a: FuzzySet): FuzzySet =
        FuzzySet { x -> 1.0 - a.membership(x) }

    fun difference(a: FuzzySet, b: FuzzySet): FuzzySet = intersection(a, complement(b))
}
