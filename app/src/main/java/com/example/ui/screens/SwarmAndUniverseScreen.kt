package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.swarm.SwarmParticleState
import com.example.ui.theme.CelestialGold
import com.example.ui.theme.TealEmpirical
import com.example.ui.theme.VioletSynthesis
import com.example.ui.viewmodel.PerspectiveUiState

private data class AxisProjection(
    val label: String,
    val xIndex: Int,
    val yIndex: Int,
    val xName: String,
    val yName: String,
)

private val PROJECTIONS = listOf(
    AxisProjection("Being × Design", 2, 3, "Being (WHO)", "Design (WHAT)"),
    AxisProjection("Movement × Evolution", 0, 1, "Movement (WHEN)", "Evolution (WHY)"),
    AxisProjection("Design × Space", 3, 4, "Design (WHAT)", "Space (WHERE)"),
)

@Composable
fun SwarmAndUniverseScreen(
    uiState: PerspectiveUiState,
    onStepSwarm: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var projIdx by remember { mutableIntStateOf(0) }
    val proj = PROJECTIONS[projIdx]
    val textMeasurer = rememberTextMeasurer()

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "U&I Verse · Agentic 5D Swarm",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Tick ${uiState.swarmTick} · ${uiState.swarmParticles.size} particles · ${uiState.swarmFormations.size} formations",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PROJECTIONS.forEachIndexed { idx, p ->
                    FilterChip(
                        selected = idx == projIdx,
                        onClick = { projIdx = idx },
                        label = { Text(p.label) },
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    val gridColor = MaterialTheme.colorScheme.outlineVariant
                    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.25f)
                            .testTag("swarm_5d_canvas"),
                    ) {
                        val pad = 28f
                        val w = size.width - pad * 2
                        val h = size.height - pad * 2

                        // 5x5 coordinate phase-space grid
                        for (i in 0..4) {
                            val gx = pad + w * (i / 4f)
                            val gy = pad + h * (i / 4f)
                            drawLine(gridColor, Offset(gx, pad), Offset(gx, pad + h), strokeWidth = 1f)
                            drawLine(gridColor, Offset(pad, gy), Offset(pad + w, gy), strokeWidth = 1f)
                        }

                        // Draw formation halos first
                        uiState.swarmFormations.forEach { f ->
                            val cx = pad + f.centroid5D.getOrElse(proj.xIndex) { 0.5 }.toFloat() * w
                            val cy = pad + (1f - f.centroid5D.getOrElse(proj.yIndex) { 0.5 }.toFloat()) * h
                            drawCircle(
                                color = TealEmpirical.copy(alpha = 0.14f),
                                radius = 44f,
                                center = Offset(cx, cy),
                            )
                            drawCircle(
                                color = TealEmpirical.copy(alpha = 0.55f),
                                radius = 44f,
                                center = Offset(cx, cy),
                                style = Stroke(width = 1.5f),
                            )
                        }

                        // Draw particles
                        uiState.swarmParticles.forEach { p ->
                            val px = pad + p.position5D.getOrElse(proj.xIndex) { 0.5 }.toFloat() * w
                            val py = pad + (1f - p.position5D.getOrElse(proj.yIndex) { 0.5 }.toFloat()) * h
                            val color: Color = when (p.state) {
                                SwarmParticleState.EXPLORING -> CelestialGold
                                SwarmParticleState.BONDED -> VioletSynthesis
                                SwarmParticleState.CRYSTALLIZED -> TealEmpirical
                            }
                            val radius = (7f + (p.resonance * 7f).toFloat())
                            drawCircle(color = color.copy(alpha = 0.28f), radius = radius * 1.6f, center = Offset(px, py))
                            drawCircle(color = color, radius = radius, center = Offset(px, py))

                            val layout = textMeasurer.measure(
                                text = p.label.take(16),
                                style = TextStyle(color = labelColor, fontSize = 10.sp),
                            )
                            drawText(
                                textLayoutResult = layout,
                                topLeft = Offset((px + 10f).coerceAtMost(size.width - layout.size.width - 4f), (py - 8f).coerceAtLeast(4f)),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(proj.xName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(proj.yName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { onStepSwarm(1) },
                    modifier = Modifier.weight(1f).testTag("swarm_step_1_btn"),
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                    Text(" Step +1")
                }
                Button(
                    onClick = { onStepSwarm(4) },
                    modifier = Modifier.weight(1f).testTag("swarm_step_4_btn"),
                ) {
                    Icon(Icons.Outlined.AutoGraph, contentDescription = null)
                    Text(" Step +4 Ticks")
                }
            }

            Text(
                text = "Distributed Agent Observations",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            uiState.agentObservations.forEach { obs ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${obs.agentName} · ${obs.roleDimension.displayName}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "${(obs.confidence * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        Text(
                            text = obs.insight,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = obs.targetAddress,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (uiState.swarmFormations.isNotEmpty()) {
                Text(
                    text = "Emergent Formations",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                uiState.swarmFormations.forEach { f ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "${f.label} (${f.dominantDimension.displayName})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = "${f.memberIds.size} nodes · coherence ${(f.coherence * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
