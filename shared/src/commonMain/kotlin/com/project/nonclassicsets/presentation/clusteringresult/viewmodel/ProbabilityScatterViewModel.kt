package com.project.nonclassicsets.presentation.clusteringresult.viewmodel

import androidx.lifecycle.ViewModel
import com.project.nonclassicsets.domain.repository.FuzzySetRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class ProbabilityScatterViewModel(setRepo: FuzzySetRepository) : ViewModel() {
    val outcome = setRepo.lastResult
}
