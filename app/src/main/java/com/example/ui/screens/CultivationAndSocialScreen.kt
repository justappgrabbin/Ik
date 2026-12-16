package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.Diversity3
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.SelfImprovement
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.cultivation.CultivationCatalog
import com.example.ui.viewmodel.PerspectiveUiState

@Composable
fun CultivationAndSocialScreen(
    uiState: PerspectiveUiState,
    onLogCultivation: (layerNumber: Int, osName: String, chosenAction: String, reflection: String, verdict: String) -> Unit,
    onOpenAddPeer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = Self-Cultivation, 1 = Social Resonance
    var selectedLayer by remember { mutableIntStateOf(1) }
    var reflection by remember { mutableStateOf("") }
    var verdict by remember { mutableStateOf("Aligned") }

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
                    icon = { Icon(Icons.Outlined.SelfImprovement, contentDescription = null) },
                ) {
                    Text("Self-Cultivation")
                }
                SegmentedButton(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    icon = { Icon(Icons.Outlined.Diversity3, contentDescription = null) },
                ) {
                    Text("Social Resonance")
                }
            }

            if (subTab == 0) {
                Text(
                    text = "Six-Layer Cultivation OS",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Protocols propose reversible micro-practices; your logged outcome updates your Digital Twin without altering birth constants.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                val activeProtocol = CultivationCatalog.protocols.first { it.layerNumber == selectedLayer }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CultivationCatalog.protocols.take(3).forEach { p ->
                        FilterChip(
                            selected = p.layerNumber == selectedLayer,
                            onClick = { selectedLayer = p.layerNumber },
                            label = { Text("${p.layerNumber}. ${p.osName}") },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CultivationCatalog.protocols.drop(3).forEach { p ->
                        FilterChip(
                            selected = p.layerNumber == selectedLayer,
                            onClick = { selectedLayer = p.layerNumber },
                            label = { Text("${p.layerNumber}. ${p.osName}") },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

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
                            text = "Layer ${activeProtocol.layerNumber} · ${activeProtocol.osName}: ${activeProtocol.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = activeProtocol.prompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Aligned", "Friction", "Inconclusive").forEach { v ->
                                FilterChip(
                                    selected = verdict == v,
                                    onClick = { verdict = v },
                                    label = { Text(v) },
                                )
                            }
                        }
                        OutlinedTextField(
                            value = reflection,
                            onValueChange = { reflection = it },
                            label = { Text("Outcome / Somatic Reflection") },
                            modifier = Modifier.fillMaxWidth().testTag("cultivation_reflection_input"),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = {
                                    onLogCultivation(
                                        activeProtocol.layerNumber,
                                        activeProtocol.osName,
                                        activeProtocol.targetOption,
                                        reflection,
                                        verdict,
                                    )
                                    reflection = ""
                                },
                                modifier = Modifier.weight(1f).testTag("cultivation_opt_a"),
                            ) {
                                Text(activeProtocol.targetOption)
                            }
                            OutlinedButton(
                                onClick = {
                                    onLogCultivation(
                                        activeProtocol.layerNumber,
                                        activeProtocol.osName,
                                        activeProtocol.alternativeOption,
                                        reflection,
                                        verdict,
                                    )
                                    reflection = ""
                                },
                                modifier = Modifier.weight(1f).testTag("cultivation_opt_b"),
                            ) {
                                Text(activeProtocol.alternativeOption)
                            }
                        }
                    }
                }

                if (uiState.cultivationLogs.isNotEmpty()) {
                    Text(
                        text = "Recent Cultivation Outcomes",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    uiState.cultivationLogs.take(6).forEach { log ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${log.osName} · ${log.chosenAction}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = log.outcomeVerdict,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                            if (log.reflection.isNotBlank()) {
                                Text(
                                    text = log.reflection,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Multi-Frame Resonance Network",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Evaluates electromagnetic bridges, companionship channels, and 4-frame alignment across saved profiles.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenAddPeer,
                        modifier = Modifier.testTag("add_peer_resonance_btn"),
                    ) {
                        Icon(Icons.Outlined.PersonAdd, contentDescription = null)
                        Text(" Add Peer")
                    }
                }

                if (uiState.resonanceMatches.isEmpty()) {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Add a peer or collaborator profile to compute real 4-chart resonance.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Button(onClick = onOpenAddPeer) {
                                Text("Add Peer Birth Coordinates")
                            }
                        }
                    }
                } else {
                    uiState.resonanceMatches.forEach { match ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(
                                            text = match.candidate.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = "${match.candidate.hdType} · ${match.candidate.profileCode} · ${match.candidate.authority}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        text = "${match.totalScore}%",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.secondary,
                                    )
                                }
                                Text(
                                    text = "Mechanics ${match.mechanicsScore}% · 4-Frame ${match.directionCrossScore}% · Goals ${match.goalPotentialScore}% · Location ${match.locationScore}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (match.electromagneticChannels.isNotEmpty()) {
                                    Text(
                                        text = "Electromagnetic: ${match.electromagneticChannels.joinToString(", ")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                if (match.companionshipChannels.isNotEmpty()) {
                                    Text(
                                        text = "Companionship: ${match.companionshipChannels.joinToString(", ")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                    )
                                }
                                Text(
                                    text = match.crossAndMultiFrameNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = match.suggestedExchange,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
