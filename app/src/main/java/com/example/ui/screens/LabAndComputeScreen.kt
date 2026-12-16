package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.compute.PrimitiveComputationEngine
import com.example.cultivation.EpistemicEvidenceState
import com.example.data.LabExperimentEntity
import com.example.ui.viewmodel.PerspectiveUiState

@Composable
fun LabAndComputeScreen(
    uiState: PerspectiveUiState,
    onCreateExperiment: (title: String, question: String, hypothesis: String, pipeline: String) -> Unit,
    onAppendExperimentObservation: (LabExperimentEntity, String, EpistemicEvidenceState) -> Unit,
    onRunPipeline: (List<String>, String) -> Unit,
    onRunSelfProbes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = Science Lab, 1 = Computational Engine

    var expTitle by remember { mutableStateOf("") }
    var expQuestion by remember { mutableStateOf("") }
    var expHypothesis by remember { mutableStateOf("") }
    var obsDrafts by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }

    val selectedPipeline = remember { mutableStateListOf("Tokenizer", "BantuCoarse") }
    var computeInput by remember { mutableStateOf("Gate 34 line 2 structural signal") }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    icon = { Icon(Icons.Outlined.Science, contentDescription = null) },
                ) {
                    Text("Science Lab")
                }
                SegmentedButton(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    icon = { Icon(Icons.Outlined.Calculate, contentDescription = null) },
                ) {
                    Text("Compute Engine")
                }
            }

            if (subTab == 0) {
                Text(
                    text = "Stellar Proximology & Hypothesis Lab",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Evidence states track explicit provenance (Predicted -> Observed -> Replicated -> Generalized -> Established) without conflating calculated charts with proof.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = expTitle,
                            onValueChange = { expTitle = it },
                            label = { Text("Experiment Title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("lab_title_input"),
                        )
                        OutlinedTextField(
                            value = expQuestion,
                            onValueChange = { expQuestion = it },
                            label = { Text("Research Question") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = expHypothesis,
                            onValueChange = { expHypothesis = it },
                            label = { Text("Testable Hypothesis") },
                            modifier = Modifier.fillMaxWidth().testTag("lab_hypothesis_input"),
                        )
                        Button(
                            onClick = {
                                onCreateExperiment(expTitle, expQuestion, expHypothesis, selectedPipeline.joinToString(">"))
                                expTitle = ""
                                expQuestion = ""
                                expHypothesis = ""
                            },
                            modifier = Modifier.fillMaxWidth().testTag("lab_create_btn"),
                        ) {
                            Text("Create Experiment (Predicted)")
                        }
                    }
                }

                uiState.labExperiments.forEach { exp ->
                    val currentState = runCatching { EpistemicEvidenceState.valueOf(exp.evidenceState) }
                        .getOrDefault(EpistemicEvidenceState.PREDICTED)
                    val nextState = EpistemicEvidenceState.entries
                        .getOrElse((currentState.ordinal + 1).coerceAtMost(EpistemicEvidenceState.entries.lastIndex)) {
                            EpistemicEvidenceState.ESTABLISHED
                        }
                    val draft = obsDrafts[exp.id].orEmpty()

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = exp.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = currentState.label.uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                            if (exp.question.isNotBlank()) {
                                Text("Q: ${exp.question}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (exp.hypothesis.isNotBlank()) {
                                Text("H: ${exp.hypothesis}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(
                                text = "Address: ${exp.addressUri}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (exp.observationLog.isNotBlank()) {
                                Text(
                                    text = exp.observationLog,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
                                        .padding(8.dp),
                                )
                            }
                            OutlinedTextField(
                                value = draft,
                                onValueChange = { txt -> obsDrafts = obsDrafts + (exp.id to txt) },
                                label = { Text("Record Observation -> Advance to ${nextState.label}") },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedButton(
                                onClick = {
                                    onAppendExperimentObservation(exp, draft, nextState)
                                    obsDrafts = obsDrafts - exp.id
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Log Observation (${nextState.label})")
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "Primitive Computational Engine",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Compose verified primitives (Klein ATO XNOR, DISEMINER Resolver, TemporalGate, HexCodec, Boolean Hexagram XOR, Walsh-Hadamard 8x8) and run self-probes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Select & Chain Primitives",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            PrimitiveComputationEngine.availablePrimitives.forEach { pid ->
                                val active = pid in selectedPipeline
                                FilterChip(
                                    selected = active,
                                    onClick = {
                                        if (active && selectedPipeline.size > 1) {
                                            selectedPipeline.remove(pid)
                                        } else if (!active) {
                                            selectedPipeline.add(pid)
                                        }
                                    },
                                    label = { Text(pid) },
                                )
                            }
                        }
                        Text(
                            text = "Active Pipeline: ${selectedPipeline.joinToString(" -> ")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        OutlinedTextField(
                            value = computeInput,
                            onValueChange = { computeInput = it },
                            label = { Text("Input (e.g. '1100|1010', '13|49', 'a->b,b->c|a->c', 'C4 E4 G4')") },
                            modifier = Modifier.fillMaxWidth().testTag("compute_input_field"),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { onRunPipeline(selectedPipeline.toList(), computeInput) },
                                modifier = Modifier.weight(1f).testTag("run_pipeline_btn"),
                            ) {
                                Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                                Text(" Execute")
                            }
                            OutlinedButton(
                                onClick = onRunSelfProbes,
                                modifier = Modifier.weight(1f).testTag("run_probes_btn"),
                            ) {
                                Icon(Icons.Outlined.Verified, contentDescription = null)
                                Text(" Self-Probes")
                            }
                        }

                        uiState.pipelineResult?.let { res ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                res.steps.forEach { st ->
                                    Text(
                                        text = "${st.primitiveId}: ${st.output}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Text(
                                    text = "Final: ${res.finalOutput}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Reproducible Primitive Self-Probes (${uiState.probeResults.count { it.passed }}/${uiState.probeResults.size} passed)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                uiState.probeResults.forEach { probe ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${probe.primitiveId} (${probe.sourceAttribution})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${probe.inputSample} -> ${probe.actualOutput}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = if (probe.passed) "PASS" else "FAIL",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (probe.passed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
