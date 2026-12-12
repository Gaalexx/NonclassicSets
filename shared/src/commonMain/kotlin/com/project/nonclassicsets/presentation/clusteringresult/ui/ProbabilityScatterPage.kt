package com.project.nonclassicsets.presentation.clusteringresult.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.project.nonclassicsets.domain.model.ClusteringOutcome
import com.project.nonclassicsets.domain.model.inclusionPoints
import com.project.nonclassicsets.presentation.shared.FuzzyCard
import com.project.nonclassicsets.presentation.shared.SecondaryButton
import com.project.nonclassicsets.presentation.shared.SegmentedSwitch
import com.project.nonclassicsets.presentation.shared.toDoubleInput
import nonclassicsets.shared.generated.resources.Res
import nonclassicsets.shared.generated.resources.scatter_alpha_mode
import nonclassicsets.shared.generated.resources.scatter_back
import nonclassicsets.shared.generated.resources.scatter_count
import nonclassicsets.shared.generated.resources.scatter_custom_mode
import nonclassicsets.shared.generated.resources.scatter_custom_threshold
import nonclassicsets.shared.generated.resources.scatter_empty
import nonclassicsets.shared.generated.resources.scatter_threshold_error
import nonclassicsets.shared.generated.resources.scatter_title
import nonclassicsets.shared.generated.resources.scatter_x_axis
import nonclassicsets.shared.generated.resources.scatter_y_axis
import org.jetbrains.compose.resources.stringResource

@Composable
fun ProbabilityScatterPage(outcome: ClusteringOutcome, onBack: () -> Unit) {
    val points = remember(outcome) { outcome.inclusionPoints() }
    var customThreshold by rememberSaveable(outcome) { mutableStateOf(false) }
    var thresholdInput by rememberSaveable(outcome) { mutableStateOf("0,7") }
    val threshold = if (customThreshold) thresholdInput.toDoubleInput()?.takeIf { it in 0.0..1.0 } else outcome.alpha
    val alphaText = outcome.alpha.toString().removeSuffix(".0").replace('.', ',')
    val (highlighted, remaining) = remember(points, threshold) {
        points.partition { threshold != null && it.exceeds(threshold) }
    }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(Res.string.scatter_title), style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.weight(1f))
            SecondaryButton(text = stringResource(Res.string.scatter_back), onClick = onBack)
        }
        FuzzyCard(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SegmentedSwitch(
                    modifier = Modifier.widthIn(min = 224.dp).width(IntrinsicSize.Max),
                    options = listOf(
                        stringResource(Res.string.scatter_alpha_mode, alphaText),
                        stringResource(Res.string.scatter_custom_mode)
                    ),
                    selectedIndex = if (customThreshold) 1 else 0,
                    onSelect = { customThreshold = it == 1 }
                )
                if (customThreshold) {
                    val fieldLabel = stringResource(Res.string.scatter_custom_threshold)
                    OutlinedTextField(
                        modifier = Modifier.width(104.dp).semantics { contentDescription = fieldLabel },
                        value = thresholdInput,
                        onValueChange = { thresholdInput = it },
                        isError = threshold == null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                    )
                }
                if (threshold == null) {
                    Text(
                        stringResource(Res.string.scatter_threshold_error),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                    Spacer(Modifier.size(8.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
                    Text(
                        stringResource(Res.string.scatter_count, highlighted.size, points.size),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Text(stringResource(Res.string.scatter_y_axis), style = MaterialTheme.typography.labelLarge)
            if (points.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(stringResource(Res.string.scatter_empty))
                }
            } else {
                InclusionScatterChart(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    highlighted = highlighted,
                    remaining = remaining,
                    threshold = threshold
                )
            }
            Text(
                stringResource(Res.string.scatter_x_axis),
                modifier = Modifier.align(Alignment.CenterHorizontally),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
