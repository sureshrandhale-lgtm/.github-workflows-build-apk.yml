package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.model.SceneBackdrop
import com.example.ui.components.ResetConfirmDialog
import com.example.ui.components.ToastBannerHost
import com.example.ui.screens.CasesHubScreen
import com.example.ui.screens.EvidenceLabScreen
import com.example.ui.screens.EvidenceViewerDialog
import com.example.ui.screens.HqScreen
import com.example.ui.screens.InterrogationScreen
import com.example.ui.screens.InvestigationBoardScreen
import com.example.ui.screens.InvestigationScreen
import com.example.ui.screens.MasterMindScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TutorialScreen
import com.example.ui.state.AppDestination
import com.example.ui.state.GameViewModel
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MindHunterTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MindHunterTheme {
                MindHunterRootApp()
            }
        }
    }
}

private data class NavTab(
    val label: String,
    val dest: AppDestination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

private val primaryTabs = listOf(
    NavTab("HQ", AppDestination.Hq, Icons.Rounded.Home, Icons.Outlined.Home, "nav_hq"),
    NavTab("Cases", AppDestination.Cases, Icons.Rounded.FolderOpen, Icons.Outlined.FolderOpen, "nav_cases"),
    NavTab("Board", AppDestination.Board, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_board"),
    NavTab("Profile", AppDestination.Profile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile"),
)

@Composable
private fun MindHunterRootApp(vm: GameViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.toast?.id) {
        if (state.toast != null) {
            delay(3_200L)
            vm.dismissToast()
        }
    }

    val isTopLevel = state.destination is AppDestination.Hq ||
        state.destination is AppDestination.Cases ||
        state.destination is AppDestination.Board ||
        state.destination is AppDestination.Profile

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail && isTopLevel) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = state.destination == tab.dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.navigateTo(tab.dest, clearStack = true) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricBlue,
                                    selectedTextColor = ElectricBlue,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(tab.tag),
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
                if (useRail && isTopLevel) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = state.destination == tab.dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.navigateTo(tab.dest, clearStack = true) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ElectricBlue,
                                    selectedTextColor = ElectricBlue,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(tab.tag),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Crossfade(targetState = state.destination, label = "screen_transition") { dest ->
                        when (dest) {
                            AppDestination.Hq -> HqScreen(
                                state = state,
                                onSelectWing = vm::selectHqWing,
                                onPerformWingAction = vm::performHqWingAction,
                                onNavigate = { vm.navigateTo(it) },
                                onLaunchDaily = vm::launchDailyCase,
                            )
                            AppDestination.Cases -> CasesHubScreen(
                                state = state,
                                onSelectMode = vm::selectMode,
                                onSelectDifficulty = vm::selectDifficulty,
                                onShowBriefing = vm::showCaseBriefing,
                                onDismissBriefing = vm::dismissBriefing,
                                onLaunchCase = vm::launchCase,
                                onLaunchDaily = vm::launchDailyCase,
                                onRefreshCasePack = vm::refreshCasePack,
                                onNavigate = { vm.navigateTo(it) },
                            )
                            AppDestination.Board -> InvestigationBoardScreen(
                                mysteryCase = state.activeCase,
                                state = state,
                                onMoveNode = { nodeId, kind, nx, ny ->
                                    vm.updateBoardNodePosition(state.activeCase.id, nodeId, kind, nx, ny)
                                },
                                onAddLink = { from, to, type ->
                                    vm.addBoardLink(state.activeCase, from, to, type)
                                },
                                onRemoveLink = { from, to ->
                                    vm.removeBoardLink(state.activeCase.id, from, to)
                                },
                                onSaveTimeline = { order, verify ->
                                    vm.saveTimelineOrder(state.activeCase, order, verify)
                                },
                                onAddNote = { title, body ->
                                    vm.addNote(state.activeCase.id, null, title, body)
                                },
                                onDeleteNote = vm::deleteNote,
                                onSubmitVerdict = { submission ->
                                    vm.submitVerdict(state.activeCase, submission)
                                },
                                onDismissVerdict = vm::dismissVerdict,
                                onOpenEvidence = { evId -> vm.openEvidenceViewer(state.activeCase.id, evId) },
                                onOpenCasePicker = { vm.navigateTo(AppDestination.Cases, clearStack = true) },
                            )
                            AppDestination.Profile -> ProfileScreen(
                                state = state,
                                onNavigate = { vm.navigateTo(it) },
                                onOpenCase = { cid -> vm.navigateTo(AppDestination.Investigation(cid)) },
                            )
                            is AppDestination.Investigation -> {
                                val mc = state.allCases.firstOrNull { it.id == dest.caseId } ?: state.activeCase
                                InvestigationScreen(
                                    mysteryCase = mc,
                                    state = state,
                                    onBack = { vm.navigateBack() },
                                    onDiscoverEvidence = { evId, x, y -> vm.discoverEvidence(mc.id, evId, x, y) },
                                    onOpenEvidence = { evId -> vm.openEvidenceViewer(mc.id, evId) },
                                    onRoomChanged = { roomId -> vm.saveLastRoom(mc.id, roomId) },
                                    onRequestHint = { vm.requestHint(mc) },
                                    onDismissHint = vm::dismissHint,
                                    onNavigate = { vm.navigateTo(it) },
                                )
                            }
                            is AppDestination.Interrogation -> {
                                val mc = state.allCases.firstOrNull { it.id == dest.caseId } ?: state.activeCase
                                InterrogationScreen(
                                    mysteryCase = mc,
                                    initialSuspectId = dest.initialSuspectId,
                                    state = state,
                                    onBack = { vm.navigateBack() },
                                    onChooseDialogue = { sid, nextNode -> vm.chooseDialogueOption(mc.id, sid, nextNode) },
                                    onPresentEvidence = { sid, evId -> vm.presentEvidenceToSuspect(mc.id, sid, evId) },
                                    onDismissContradictionFlash = vm::dismissContradictionFlash,
                                )
                            }
                            AppDestination.EvidenceLab -> EvidenceLabScreen(
                                state = state,
                                onBack = { vm.navigateBack() },
                                onSubmitAnswer = vm::submitLabAnswer,
                            )
                            AppDestination.MasterMind -> MasterMindScreen(
                                state = state,
                                onBack = { vm.navigateBack() },
                                onSubmitStage = vm::submitMasterMindStage,
                            )
                            AppDestination.Settings -> SettingsScreen(
                                state = state,
                                onBack = { vm.navigateBack() },
                                onSoundToggle = vm::setSoundEnabled,
                                onVolumeChange = vm::setSoundVolume,
                                onReducedMotionToggle = vm::setReducedMotion,
                                onHapticsToggle = vm::setHapticsEnabled,
                                onGraphicsQualityChange = vm::setGraphicsQuality,
                                onOpenTutorial = { vm.navigateTo(AppDestination.Tutorial) },
                                onRequestReset = vm::requestResetProgress,
                            )
                            AppDestination.Tutorial -> TutorialScreen(
                                onBack = { vm.navigateBack() },
                                onMarkComplete = vm::completeTutorial,
                            )
                        }
                    }

                    // Global Toast Banner Overlay
                    ToastBannerHost(
                        toast = state.toast,
                        onDismiss = vm::dismissToast,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .windowInsetsPadding(WindowInsets.statusBars),
                    )
                }
            }
        }
    }

    // Evidence Zoom Viewer Modal
    state.activeEvidenceViewerId?.let { evId ->
        val mc = state.activeCase
        val item = mc.evidence.firstOrNull { it.id == evId }
        if (item != null) {
            val roomBackdrop = mc.rooms.firstOrNull { it.id == item.sourceRoomId }?.backdrop ?: SceneBackdrop.HQ_MAIN
            val discoveredEntity = state.discoveredEvidenceMap[mc.id]?.firstOrNull { it.evidenceId == evId }
            val uncovered = discoveredEntity?.zoomSecretIdsCsv
                ?.split(",")?.filter { it.isNotBlank() }?.toSet().orEmpty()
            EvidenceViewerDialog(
                evidence = item,
                backdrop = roomBackdrop,
                uncoveredSecretIds = uncovered,
                onDiscoverZoomSecret = { sid, text -> vm.discoverZoomSecret(mc.id, evId, sid, text) },
                onAddNote = { title, body -> vm.addNote(mc.id, evId, title, body) },
                onDismiss = vm::closeEvidenceViewer,
            )
        }
    }

    // Reset Confirmation Dialog
    if (state.showResetConfirm) {
        ResetConfirmDialog(
            onConfirm = vm::confirmResetProgress,
            onDismiss = vm::cancelResetProgress,
        )
    }
}
