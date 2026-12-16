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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cultivation.ObservationDimension
import com.example.engine.AstrologyTranslationEngine
import com.example.engine.InspectorTarget
import com.example.engine.ZodiacFrame
import com.example.ontology.MacroDimension
import com.example.ui.components.RaveBodyGraphSection
import com.example.ui.viewmodel.PerspectiveUiState
import com.example.ui.viewmodel.SynthesisUiState

@Composable
fun TwinAndFourChartScreen(
    uiState: PerspectiveUiState,
    onSelectFrame: (ZodiacFrame) -> Unit,
    onSelectInspector: (InspectorTarget?) -> Unit,
    onToggleSubstructure: () -> Unit,
    onOpenAddProfile: () -> Unit,
    onSelectPrimaryProfile: (Long) -> Unit,
    onAddObservation: (ObservationDimension, String, String, Int?, Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scroll = rememberScrollState()
    var obsCategory by remember { mutableStateOf(ObservationDimension.OBSERVED_BEHAVIOR) }
    var obsTitle by remember { mutableStateOf("") }
    var obsDetail by remember { mutableStateOf("") }
    var obsGateText by remember { mutableStateOf("") }
    var obsDelta by remember { mutableDoubleStateOf(0.5) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .verticalScroll(scroll)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Profile Switcher Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.primaryProfile?.name ?: "Digital Twin",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "${uiState.primaryProfile?.birthDate ?: ""} ${uiState.primaryProfile?.birthTime ?: ""} · ${uiState.primaryProfile?.placeLabel?.ifBlank { uiState.primaryProfile.timezoneId } ?: ""}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onOpenAddProfile,
                    modifier = Modifier.testTag("add_profile_icon_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonAdd,
                        contentDescription = "Add profile",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            if (uiState.profiles.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    uiState.profiles.forEach { p ->
                        FilterChip(
                            selected = p.id == uiState.primaryProfile?.id,
                            onClick = { onSelectPrimaryProfile(p.id) },
                            label = { Text(p.name) },
                        )
                    }
                }
            }

            when (val synState = uiState.synthesisState) {
                is SynthesisUiState.Calculating -> {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text("Calculating VSOP87 + Chiron ephemeris across 4 zodiac frames...")
                        }
                    }
                }

                is SynthesisUiState.Error -> {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Text(
                            text = synState.message,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }

                is SynthesisUiState.Ready -> {
                    val synthesis = synState.synthesis
                    val activeChart = synthesis.chartsByFrame.getValue(uiState.selectedFrame)

                    // Epistemic Boundary Banner
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), MaterialTheme.shapes.medium),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "CALCULATED POTENTIAL (4-CHART BASELINE)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Text(
                                text = synthesis.multidimensionalSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "5D Baseline [M,E,B,D,S]: ${synthesis.baseline5DVector.joinToString(" · ")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            Text(
                                text = synthesis.epistemicBoundaryNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // 4-Chart Frame Switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ZodiacFrame.entries.forEach { frame ->
                            FilterChip(
                                selected = frame == uiState.selectedFrame,
                                onClick = { onSelectFrame(frame) },
                                label = { Text(frame.shortLabel) },
                                modifier = Modifier.testTag("frame_chip_${frame.id}"),
                            )
                        }
                    }

                    // Active Frame Summary
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "${uiState.selectedFrame.label} · ${uiState.selectedFrame.roleTitle}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${activeChart.type.name} · ${activeChart.authority.name} · Profile ${activeChart.profile.code} · ${activeChart.definition.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Cross: ${activeChart.incarnationCross.formatted}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    OutlinedButton(onClick = onToggleSubstructure) {
                        Text(if (uiState.showSubstructure) "Hide substructure" else "Show substructure")
                    }
                    // Interactive BodyGraph Canvas
                    RaveBodyGraphSection(
                        chart = activeChart,
                        selectedInspector = uiState.inspectorTarget,
                        onSelectInspector = onSelectInspector,
                    )

                    // Inspector readout when user taps a gate, center, channel, or planet
                    uiState.inspectorTarget?.let { target ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f), MaterialTheme.shapes.medium),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                when (target) {
                                    is InspectorTarget.Gate -> {
                                        val hex = AstrologyTranslationEngine.booleanInfoForGate(target.gate.gate)
                                        Text(
                                            text = "Gate ${target.gate.gate} · ${target.gate.name} (${target.gate.center.displayName})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                        Text(
                                            text = "Hexagram ${hex.binaryBottomToTop} · Lower: ${hex.lowerTrigram.name} / Upper: ${hex.upperTrigram.name} · Lo Shu ${hex.loShuPairSum} · Complement Gate ${hex.complementGate}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = target.gate.keyword,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    is InspectorTarget.Center -> {
                                        val isDef = target.centerId in activeChart.definedCenters
                                        Text(
                                            text = "${target.centerId.displayName} (${if (isDef) "Defined" else "Open / Undefined"})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                        Text(
                                            text = if (isDef) "Consistent fixed wave & baseline processing in ${uiState.selectedFrame.shortLabel}." else "Receptive conditioning field — amplifies environmental signals.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    is InspectorTarget.Channel -> {
                                        Text(
                                            text = "Channel ${target.channel.id} · ${target.channel.name}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                        Text(
                                            text = "${target.channel.circuitGroup} / ${target.channel.subCircuit} — ${target.channel.userLine}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    is InspectorTarget.Activation -> {
                                        val hex = AstrologyTranslationEngine.booleanInfoForGate(target.activation.gate)
                                        Text(
                                            text = "${target.layerLabel}: ${target.activation.body.symbol} ${target.activation.body.displayName} -> ${if (uiState.showSubstructure) target.activation.fullSubstructure else "Gate ${target.activation.gate}"}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                        Text(
                                            text = "Longitude ${"%.2f".format(target.activation.lonDeg)}° · Binary ${hex.binaryBottomToTop} · Yang ${hex.yangCount}/Yin ${hex.yinCount}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Cross-Frame Boolean Synthesis Deltas
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Four-Chart Boolean Hexagram Deltas",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            synthesis.frameComparisons.forEach { cmp ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = "${cmp.targetFrame.label} (${cmp.sharedGateCount} shared gates · ${cmp.sharedChannelCount} shared channels)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = "P-Sun: G${cmp.personalitySunDelta.baseGate} -> G${cmp.personalitySunDelta.targetGate} | XOR ${cmp.personalitySunDelta.xorMask} (Hamming ${cmp.personalitySunDelta.hammingDistance})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                SynthesisUiState.NeedsOnboarding -> Unit
            }

            // Empirical Observations Ledger (strictly separated from Calculated Potential)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f), MaterialTheme.shapes.medium),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Science,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = "DIGITAL TWIN · EMPIRICAL OBSERVATIONS",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = "Record real-world behaviors, developed skills, environmental influences, and emerging interests to refine your twin without overwriting your birth baseline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ObservationDimension.entries.forEach { cat ->
                            FilterChip(
                                selected = cat == obsCategory,
                                onClick = { obsCategory = cat },
                                label = { Text(cat.label) },
                            )
                        }
                    }

                    OutlinedTextField(
                        value = obsTitle,
                        onValueChange = { obsTitle = it },
                        label = { Text("Observed Event or Pattern") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("obs_title_input"),
                    )
                    OutlinedTextField(
                        value = obsDetail,
                        onValueChange = { obsDetail = it },
                        label = { Text("Context / Empirical Note") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = obsGateText,
                            onValueChange = { obsGateText = it },
                            label = { Text("Gate # (opt)") },
                            singleLine = true,
                            modifier = Modifier.weight(0.45f),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Alignment Delta: ${"%.2f".format(obsDelta)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Slider(
                                value = obsDelta.toFloat(),
                                onValueChange = { obsDelta = it.toDouble() },
                                valueRange = -1f..1f,
                            )
                        }
                    }
                    Button(
                        onClick = {
                            onAddObservation(
                                obsCategory,
                                obsTitle,
                                obsDetail,
                                obsGateText.toIntOrNull()?.coerceIn(1, 64),
                                obsDelta,
                            )
                            obsTitle = ""
                            obsDetail = ""
                            obsGateText = ""
                        },
                        modifier = Modifier.fillMaxWidth().testTag("log_observation_btn"),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null)
                        Text("  Log Empirical Observation")
                    }

                    if (uiState.twinObservations.isEmpty()) {
                        Text(
                            text = "No empirical observations logged yet. Your twin currently reflects only calculated potential.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        uiState.twinObservations.take(8).forEach { obs ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = obs.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "${"%.2f".format(obs.deltaScore)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary,
                                    )
                                }
                                Text(
                                    text = "${obs.observationCategory} · ${obs.linkedAddressUri}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                if (obs.detail.isNotBlank()) {
                                    Text(
                                        text = obs.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
