package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.KnowledgeArtifactEntity
import com.example.ontology.FieldStatus
import com.example.ontology.MacroDimension
import com.example.ui.viewmodel.PerspectiveUiState

@Composable
fun KnowledgeAndOntologyScreen(
    uiState: PerspectiveUiState,
    onIngest: (title: String, rawContent: String, kind: String, preferredDim: MacroDimension?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onInspectArtifact: (KnowledgeArtifactEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var title by remember { mutableStateOf("") }
    var rawContent by remember { mutableStateOf("") }
    var preferredDim by remember { mutableStateOf<MacroDimension?>(null) }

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
            Text(
                text = "Knowledge & Ontological Addressing",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Ingest text, musical notes (e.g. 'C4 E4 G4'), or binary frames ('1010 1100'). Bantu morphology classifies shape and assigns a 13-coordinate Generative Address inside Semantic Spacetime.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // Ingestion Card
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
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Concept / Artifact Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("ingest_title_input"),
                    )
                    OutlinedTextField(
                        value = rawContent,
                        onValueChange = { rawContent = it },
                        label = { Text("Content (text, notes 'C4 E4 G4', or binary frames)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("ingest_content_input"),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FilterChip(
                            selected = preferredDim == null,
                            onClick = { preferredDim = null },
                            label = { Text("Auto Dim") },
                        )
                        MacroDimension.entries.forEach { d ->
                            FilterChip(
                                selected = preferredDim == d,
                                onClick = { preferredDim = d },
                                label = { Text("${d.displayName} (${d.question})") },
                            )
                        }
                    }
                    Button(
                        onClick = {
                            onIngest(title, rawContent, "knowledge_artifact", preferredDim)
                            title = ""
                            rawContent = ""
                        },
                        modifier = Modifier.fillMaxWidth().testTag("ingest_submit_btn"),
                    ) {
                        Icon(Icons.Outlined.Hub, contentDescription = null)
                        Text("  Address & Link in Semantic Spacetime")
                    }
                }
            }

            // Bantu Classification Readout if present
            uiState.lastBantuClassification?.let { bantu ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Bantu Noun Class: ${bantu.nounClass.displayName} (${bantu.nounClass.prefixLabel})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = "Coarse: ${bantu.coarseSignature}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Allomorphs: ${bantu.resolvedAllomorphs.entries.joinToString(" · ") { "${it.key}->${it.value}" }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Active 13-Field Generative Address & Dimensional Translation
            uiState.selectedAddress?.let { addr ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), MaterialTheme.shapes.medium),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Canonical Generative Address",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = addr.shortUri(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = "5D Coordinates [M,E,B,D,S]: ${addr.vector5D.joinToString(" · ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = addr.epistemicStatus,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            addr.fieldRows().forEach { (field, prov) ->
                                val statusColor = if (prov.status == FieldStatus.UNRESOLVED) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.secondary
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = field,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = prov.value ?: "UNRESOLVED",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusColor,
                                    )
                                }
                            }
                        }

                        if (uiState.selectedArrangements.isNotEmpty()) {
                            Text(
                                text = "Cross-Dimensional Translation (throughAll)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            uiState.selectedArrangements.forEach { arr ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    val tzNote = if (arr.tzolkinTone != null && arr.tzolkinSign != null) {
                                        " · Tzolk'in ${arr.tzolkinTone}.${arr.tzolkinSign}"
                                    } else ""
                                    Text(
                                        text = "${arr.dimension.displayName} (${arr.dimension.question}) · shape=${arr.shape}$tzNote",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    arr.layers.take(3).forEach { layer ->
                                        Text(
                                            text = layer,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    arr.unresolvedNote?.let { note ->
                                        Text(
                                            text = note,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Semantic Spacetime Spreading Activation Search
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                label = { Text("Spreading Activation Search (${uiState.spacetimeNodes.size} nodes · ${uiState.spacetimeEdgeCount} links)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("spacetime_search_input"),
            )

            uiState.searchResults.take(8).forEach { hit ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = hit.node.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "hop ${hit.hop} · ${"%.2f".format(hit.score)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    Text(
                        text = "${hit.node.kind} · ${hit.node.addressUri}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (hit.viaRelations.isNotEmpty()) {
                        Text(
                            text = "via: ${hit.viaRelations.joinToString(" -> ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (uiState.knowledgeArtifacts.isNotEmpty()) {
                Text(
                    text = "Persisted Knowledge Artifacts (tap to inspect address)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                uiState.knowledgeArtifacts.take(10).forEach { art ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
                            .clickable { onInspectArtifact(art) }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "${art.title} [${art.nounClassCode.ifBlank { "T" }}]",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${art.addressUri} (${art.unresolvedCount} unresolved fields)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
