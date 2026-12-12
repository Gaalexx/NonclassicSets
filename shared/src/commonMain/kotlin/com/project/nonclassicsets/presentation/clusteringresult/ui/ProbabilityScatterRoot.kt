package com.project.nonclassicsets.presentation.clusteringresult.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.nonclassicsets.presentation.clusteringresult.viewmodel.ProbabilityScatterViewModel
import dev.zacsweers.metrox.viewmodel.metroViewModel

@Composable
fun ProbabilityScatterRoot(
    onBack: () -> Unit,
    viewModel: ProbabilityScatterViewModel = metroViewModel(),
) {
    val outcome = viewModel.outcome.collectAsStateWithLifecycle().value
    if (outcome != null) {
        ProbabilityScatterPage(outcome = outcome, onBack = onBack)
    } else {
        LaunchedEffect(Unit) { onBack() }
    }
}
