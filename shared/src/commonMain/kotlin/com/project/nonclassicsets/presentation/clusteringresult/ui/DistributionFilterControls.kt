package com.project.nonclassicsets.presentation.clusteringresult.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.project.nonclassicsets.domain.model.CutPosition
import com.project.nonclassicsets.domain.model.DistributionCriterion
import com.project.nonclassicsets.domain.model.DistributionFilter
import com.project.nonclassicsets.domain.model.ThresholdDirection
import com.project.nonclassicsets.presentation.shared.FuzzyTextField
import com.project.nonclassicsets.presentation.shared.PrimaryButton
import com.project.nonclassicsets.presentation.shared.SegmentedSwitch
import com.project.nonclassicsets.presentation.shared.toDoubleInput
import kotlinx.serialization.Serializable
import nonclassicsets.shared.generated.resources.Res
import nonclassicsets.shared.generated.resources.tuning_alpha2
import nonclassicsets.shared.generated.resources.tuning_apply
import nonclassicsets.shared.generated.resources.tuning_criterion
import nonclassicsets.shared.generated.resources.tuning_direction
import nonclassicsets.shared.generated.resources.tuning_geometric
import nonclassicsets.shared.generated.resources.tuning_greater
import nonclassicsets.shared.generated.resources.tuning_invalid_alpha2
import nonclassicsets.shared.generated.resources.tuning_left
import nonclassicsets.shared.generated.resources.tuning_length
import nonclassicsets.shared.generated.resources.tuning_less
import nonclassicsets.shared.generated.resources.tuning_midpoint
import nonclassicsets.shared.generated.resources.tuning_position
import nonclassicsets.shared.generated.resources.tuning_right
import nonclassicsets.shared.generated.resources.tuning_weighted_length
import org.jetbrains.compose.resources.stringResource

@Serializable
internal data class DistributionFilterInput(
    val criterion: DistributionCriterion = DistributionCriterion.LENGTH,
    val position: CutPosition = CutPosition.MIDPOINT,
    val direction: ThresholdDirection = ThresholdDirection.GREATER,
    val alpha2Input: String = "0,7",
) {
    fun toFilterOrNull(): DistributionFilter? {
        val alpha2 = alpha2Input.toDoubleInput()?.takeIf { it in 0.0..1.0 } ?: return null
        return DistributionFilter(criterion, position, direction, alpha2)
    }
}

@Serializable
internal data class DistributionTuningState(
    val fineTuning: Boolean = false,
    val input: DistributionFilterInput = DistributionFilterInput(),
    val applied: DistributionFilterInput? = null,
    val showSubset: Boolean = false,
)

private val DistributionCriterion.label
    get() = when (this) {
        DistributionCriterion.LENGTH -> Res.string.tuning_length
        DistributionCriterion.WEIGHTED_LENGTH -> Res.string.tuning_weighted_length
    }

private val CutPosition.label
    get() = when (this) {
        CutPosition.LEFT -> Res.string.tuning_left
        CutPosition.MIDPOINT -> Res.string.tuning_midpoint
        CutPosition.RIGHT -> Res.string.tuning_right
        CutPosition.GEOMETRIC_MEAN -> Res.string.tuning_geometric
    }

@Composable
internal fun DistributionFilterControls(
    input: DistributionFilterInput,
    onInputChange: (DistributionFilterInput) -> Unit,
    onApply: () -> Unit,
) {
    val filter = input.toFilterOrNull()
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            FilterOptions(
                modifier = Modifier.weight(1f),
                title = stringResource(Res.string.tuning_criterion),
                options = DistributionCriterion.entries.map { stringResource(it.label) },
                selectedIndex = input.criterion.ordinal,
                onSelect = { onInputChange(input.copy(criterion = DistributionCriterion.entries[it])) }
            )
            FilterOptions(
                modifier = Modifier.weight(1f),
                title = stringResource(Res.string.tuning_direction),
                options = ThresholdDirection.entries.map { direction ->
                    stringResource(
                        when (direction) {
                            ThresholdDirection.GREATER -> Res.string.tuning_greater
                            ThresholdDirection.LESS -> Res.string.tuning_less
                        }
                    )
                },
                selectedIndex = input.direction.ordinal,
                onSelect = { onInputChange(input.copy(direction = ThresholdDirection.entries[it])) }
            )
        }
        if (input.criterion == DistributionCriterion.WEIGHTED_LENGTH) {
            FilterOptions(
                title = stringResource(Res.string.tuning_position),
                options = CutPosition.entries.map { stringResource(it.label) },
                selectedIndex = input.position.ordinal,
                onSelect = { onInputChange(input.copy(position = CutPosition.entries[it])) }
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FuzzyTextField(
                modifier = Modifier.width(216.dp),
                value = input.alpha2Input,
                onValueChange = { onInputChange(input.copy(alpha2Input = it)) },
                label = stringResource(Res.string.tuning_alpha2),
                error = if (filter == null) stringResource(Res.string.tuning_invalid_alpha2) else null
            )
            PrimaryButton(
                text = stringResource(Res.string.tuning_apply),
                enabled = filter != null,
                onClick = onApply
            )
        }
    }
}

@Composable
private fun FilterOptions(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        SegmentedSwitch(options = options, selectedIndex = selectedIndex, onSelect = onSelect)
    }
}
