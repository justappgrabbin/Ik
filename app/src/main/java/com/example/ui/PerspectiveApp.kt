package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BubbleChart
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.CultivationAndSocialScreen
import com.example.ui.screens.KnowledgeAndOntologyScreen
import com.example.ui.screens.LabAndComputeScreen
import com.example.ui.screens.OnboardingAndProfileForm
import com.example.ui.screens.SwarmAndUniverseScreen
import com.example.ui.screens.TwinAndFourChartScreen
import com.example.ui.viewmodel.PerspectiveViewModel
import com.example.ui.viewmodel.SynthesisUiState

private enum class AppDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    TWIN("twin", "Twin", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    CULTIVATE("cultivate", "Cultivate", Icons.Filled.SelfImprovement, Icons.Outlined.SelfImprovement),
    KNOWLEDGE("knowledge", "Knowledge", Icons.Filled.Hub, Icons.Outlined.Hub),
    LAB("lab", "Lab", Icons.Filled.Science, Icons.Outlined.Science),
    VERSE("verse", "U&I Verse", Icons.Filled.BubbleChart, Icons.Outlined.BubbleChart),
}

@Composable
fun PerspectiveApp(
    viewModel: PerspectiveViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentDest by remember { mutableStateOf(AppDestination.TWIN) }
    var peerMode by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusBanner()
    }

    if (uiState.showProfileEditor) {
        BackHandler { viewModel.toggleProfileEditor(false) }
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
        ) { innerPadding ->
            OnboardingAndProfileForm(
                isInitialOnboarding = false,
                defaultMakePrimary = !peerMode,
                onSave = { name, date, time, tz, offset, place, goals, off, seek, primary ->
                    viewModel.saveProfile(name, date, time, tz, offset, place, goals, off, seek, primary)
                },
                onCancel = { viewModel.toggleProfileEditor(false) },
                modifier = Modifier.padding(innerPadding),
            )
        }
        return
    }

    if (uiState.synthesisState is SynthesisUiState.NeedsOnboarding && uiState.profiles.isEmpty()) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
        ) { innerPadding ->
            OnboardingAndProfileForm(
                isInitialOnboarding = true,
                defaultMakePrimary = true,
                onSave = { name, date, time, tz, offset, place, goals, off, seek, primary ->
                    viewModel.saveProfile(name, date, time, tz, offset, place, goals, off, seek, primary)
                },
                modifier = Modifier.padding(innerPadding),
            )
        }
        return
    }

    if (currentDest != AppDestination.TWIN) {
        BackHandler { currentDest = AppDestination.TWIN }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        AppDestination.entries.forEach { dest ->
                            val selected = dest == currentDest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentDest = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        AppDestination.entries.forEach { dest ->
                            val selected = dest == currentDest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentDest = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("nav_${dest.route}"),
                            )
                        }
                    }
                }

                when (currentDest) {
                    AppDestination.TWIN -> TwinAndFourChartScreen(
                        uiState = uiState,
                        onSelectFrame = viewModel::selectFrame,
                        onSelectInspector = viewModel::selectInspector,
                        onToggleSubstructure = viewModel::toggleSubstructure,
                        onOpenAddProfile = {
                            peerMode = false
                            viewModel.toggleProfileEditor(true)
                        },
                        onSelectPrimaryProfile = viewModel::selectPrimaryProfile,
                        onAddObservation = viewModel::addEmpiricalObservation,
                    )

                    AppDestination.CULTIVATE -> CultivationAndSocialScreen(
                        uiState = uiState,
                        onLogCultivation = viewModel::logCultivationChoice,
                        onOpenAddPeer = {
                            peerMode = true
                            viewModel.toggleProfileEditor(true)
                        },
                    )

                    AppDestination.KNOWLEDGE -> KnowledgeAndOntologyScreen(
                        uiState = uiState,
                        onIngest = viewModel::ingestKnowledgeArtifact,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onInspectArtifact = viewModel::inspectAddressForArtifact,
                    )

                    AppDestination.LAB -> LabAndComputeScreen(
                        uiState = uiState,
                        onCreateExperiment = viewModel::createLabExperiment,
                        onAppendExperimentObservation = viewModel::appendExperimentObservation,
                        onRunPipeline = viewModel::runPrimitivePipeline,
                        onRunSelfProbes = viewModel::runSelfProbes,
                    )

                    AppDestination.VERSE -> SwarmAndUniverseScreen(
                        uiState = uiState,
                        onStepSwarm = viewModel::stepSwarm,
                    )
                }
            }
        }
    }
}
