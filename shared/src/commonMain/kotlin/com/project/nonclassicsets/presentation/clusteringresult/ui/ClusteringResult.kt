package com.project.nonclassicsets.presentation.clusteringresult.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.patrykandpatrick.vico.compose.cartesian.Zoom
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoZoomState
import com.project.nonclassicsets.domain.model.AlphaCut
import com.project.nonclassicsets.domain.model.Cluster
import com.project.nonclassicsets.domain.model.ClusteringOutcome
import com.project.nonclassicsets.domain.model.FuzzyQuantity
import com.project.nonclassicsets.domain.model.QuantityWithCut
import com.project.nonclassicsets.domain.model.StopMode
import com.project.nonclassicsets.presentation.clusteringresult.state.ClusteringResultViewModelState
import com.project.nonclassicsets.presentation.clusteringresult.state.ResultCurve
import com.project.nonclassicsets.presentation.clusteringresult.state.ResultRow
import com.project.nonclassicsets.presentation.clusteringresult.viewmodel.ClusteringResultViewModel
import com.project.nonclassicsets.presentation.shared.FuzzyCard
import com.project.nonclassicsets.presentation.shared.PrimaryButton
import com.project.nonclassicsets.presentation.shared.SecondaryButton
import com.project.nonclassicsets.presentation.shared.SegmentedSwitch
import com.project.nonclassicsets.presentation.shared.chart.AlphaCutBar
import com.project.nonclassicsets.presentation.shared.chart.AlphaCutRow
import com.project.nonclassicsets.presentation.shared.chart.AlphaCutsBoundsWidth
import com.project.nonclassicsets.presentation.shared.chart.ChartCurve
import com.project.nonclassicsets.presentation.shared.chart.ChartScale
import com.project.nonclassicsets.presentation.shared.chart.ChartViewport
import com.project.nonclassicsets.presentation.shared.chart.MembershipChart
import com.project.nonclassicsets.presentation.shared.formatLevel
import com.project.nonclassicsets.presentation.theme.FuzzyLabTheme
import com.project.nonclassicsets.presentation.theme.clusterColor
import dev.zacsweers.metrox.viewmodel.metroViewModel
import nonclassicsets.shared.generated.resources.Res
import nonclassicsets.shared.generated.resources.alpha_cuts
import nonclassicsets.shared.generated.resources.close
import nonclassicsets.shared.generated.resources.cluster_short
import nonclassicsets.shared.generated.resources.result_all_curves
import nonclassicsets.shared.generated.resources.result_alpha_line
import nonclassicsets.shared.generated.resources.result_cuts_at_level
import nonclassicsets.shared.generated.resources.result_selected_curves
import nonclassicsets.shared.generated.resources.result_selection_count
import nonclassicsets.shared.generated.resources.result_selection_empty
import nonclassicsets.shared.generated.resources.result_title
import nonclassicsets.shared.generated.resources.result_tuning_mode
import nonclassicsets.shared.generated.resources.scatter_open
import org.jetbrains.compose.resources.stringResource

@Composable
fun ClusteringResultRoot(
    onClose: () -> Unit = {},
    viewModel: ClusteringResultViewModel = metroViewModel(),
    onOpenScatter: () -> Unit = {},
) {
    val state = viewModel.state.collectAsStateWithLifecycle().value

    ClusteringResult(
        state = state,
        onClose = onClose,
        onOpenScatter = onOpenScatter
    )
}

@Composable
fun ClusteringResult(
    state: ClusteringResultViewModelState,
    onClose: () -> Unit = {},
    onOpenScatter: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val outcome = state.outcome
        if (outcome == null) {
            Box(modifier = Modifier.fillMaxSize()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.result_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                PrimaryButton(text = stringResource(Res.string.scatter_open), onClick = onOpenScatter)
                SecondaryButton(text = stringResource(Res.string.close), onClick = onClose)
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                ChartCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    state = state,
                    outcome = outcome
                )
                ResultSummaryCard(
                    modifier = Modifier
                        .width(320.dp)
                        .fillMaxHeight(),
                    outcome = outcome
                )
            }
        }
    }
}

@Composable
private fun ChartCard(
    modifier: Modifier = Modifier,
    state: ClusteringResultViewModelState,
    outcome: ClusteringOutcome,
) {
    val scale = state.scale
    var tuning by rememberSerializable(outcome) { mutableStateOf(DistributionTuningState()) }
    val selection = remember(outcome, tuning.applied) { tuning.applied?.toFilterOrNull()?.applyTo(outcome) }
    val curves = remember(state.curves) { state.curves.map { it.asChartCurve() } }
    val subset = remember(state.rows, state.curves, selection) {
        selection?.let { result ->
            state.curvesByQuantityId()
                .filterKeys { it in result.selectedIds }
                .values.map { it.asChartCurve() }
        }
    }

    FuzzyCard(modifier = modifier) {
        if (state.isLoading || scale == null) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        } else {
            val viewport = remember(scale) { ChartViewport(scale) }
            MembershipChart(
                modifier = Modifier.fillMaxWidth().padding(end = AlphaCutsBoundsWidth),
                curves = if (tuning.fineTuning && tuning.showSubset && subset != null) subset else curves,
                scale = scale,
                alpha = outcome.alpha,
                alphaLabel = stringResource(Res.string.result_alpha_line, outcome.alpha.formatLevel()),
                curveWidth = if (curves.size > 30) 1.2.dp else 2.5.dp,
                scrollState = rememberVicoScrollState(),
                zoomState = rememberVicoZoomState(initialZoom = Zoom.Content),
                viewport = viewport
            )
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (tuning.fineTuning) {
                    val listState = rememberLazyListState()
                    ResultList(state = listState) {
                        if (subset != null) {
                            item(key = "comparison") {
                                SelectionComparison(
                                    selected = tuning.showSubset,
                                    count = subset.size,
                                    total = curves.size,
                                    onSelect = { tuning = tuning.copy(showSubset = it) }
                                )
                            }
                        }
                        item(key = "filter") {
                            DistributionFilterControls(
                                input = tuning.input,
                                onInputChange = { tuning = tuning.copy(input = it) },
                                onApply = {
                                    tuning = tuning.copy(applied = tuning.input, showSubset = true)
                                    listState.requestScrollToItem(0)
                                }
                            )
                        }
                    }
                } else {
                    ClusterCuts(outcome, viewport)
                }
            }
        }
        SegmentedSwitch(
            options = listOf(stringResource(Res.string.alpha_cuts), stringResource(Res.string.result_tuning_mode)),
            selectedIndex = if (tuning.fineTuning) 1 else 0,
            onSelect = { tuning = tuning.copy(fineTuning = it == 1) }
        )
    }
}

private fun ResultCurve.asChartCurve() = ChartCurve(values, clusterColor(clusterNumber).content, dashed)

@Composable
private fun ClusterCuts(outcome: ClusteringOutcome, viewport: ChartViewport) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(Res.string.result_cuts_at_level, outcome.alpha.formatLevel()),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ResultList(endPadding = 0.dp) {
            items(outcome.clusters, key = { it.number }) { cluster ->
                AlphaCutRow(
                    bar = AlphaCutBar(
                        label = stringResource(Res.string.cluster_short, cluster.number),
                        cut = cluster.cut,
                        color = clusterColor(cluster.number).content
                    ),
                    viewport = viewport
                )
            }
        }
    }
}

@Composable
private fun SelectionComparison(selected: Boolean, count: Int, total: Int, onSelect: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SegmentedSwitch(
            modifier = Modifier.weight(1f),
            options = listOf(stringResource(Res.string.result_all_curves), stringResource(Res.string.result_selected_curves)),
            selectedIndex = if (selected) 1 else 0,
            onSelect = { onSelect(it == 1) }
        )
        Column {
            Text(stringResource(Res.string.result_selection_count, count, total), style = MaterialTheme.typography.titleMedium)
            if (count == 0) {
                Text(stringResource(Res.string.result_selection_empty), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private val previewRows = listOf(
    QuantityWithCut(FuzzyQuantity("A", "Величина A", 6.0, 8.0), 0.4, AlphaCut(0.161, 0.897)),
    QuantityWithCut(FuzzyQuantity("B", "Величина B", 6.2, 8.0), 0.42, AlphaCut(0.172, 0.931)),
    QuantityWithCut(FuzzyQuantity("C", "Величина C", 12.0, 8.0), 1.0, AlphaCut(0.525, 1.905)),
    QuantityWithCut(FuzzyQuantity("D", "Величина D", 22.0, 8.0), 2.0, AlphaCut(1.165, 3.552)),
)

@Preview
@Composable
private fun ClusteringResultPreview() {
    FuzzyLabTheme {
        ClusteringResult(
            state = ClusteringResultViewModelState(
                outcome = ClusteringOutcome(
                    alpha = 0.6,
                    stopMode = StopMode.ByThreshold(0.05),
                    clusters = listOf(
                        Cluster(1, previewRows.take(2)),
                        Cluster(2, listOf(previewRows[2])),
                        Cluster(3, listOf(previewRows[3])),
                    )
                ),
                rows = listOf(
                    ResultRow(previewRows[0], 1, false),
                    ResultRow(previewRows[1], 1, true),
                    ResultRow(previewRows[2], 2, false),
                    ResultRow(previewRows[3], 3, false),
                ),
                scale = ChartScale(xMax = 6.0),
                isLoading = false
            )
        )
    }
}
