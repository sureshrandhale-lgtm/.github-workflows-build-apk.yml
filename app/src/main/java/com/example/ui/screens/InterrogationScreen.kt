package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.model.MysteryCase
import com.example.game.model.SceneBackdrop
import com.example.ui.components.ParallaxDepthScene
import com.example.ui.components.TacticalBadge
import com.example.ui.state.MindHunterUiState
import com.example.ui.theme.ContradictionCrimson
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.InvestigationAmber
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.VerifiedEmerald

@Composable
fun InterrogationScreen(
    mysteryCase: MysteryCase,
    initialSuspectId: String?,
    state: MindHunterUiState,
    onBack: () -> Unit,
    onChooseDialogue: (String, String) -> Unit,
    onPresentEvidence: (String, String) -> Pair<String, Boolean>,
    onDismissContradictionFlash: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var selectedSuspectId by remember(mysteryCase.id) {
        mutableStateOf(
            initialSuspectId?.takeIf { id -> mysteryCase.suspects.any { it.id == id } }
                ?: mysteryCase.suspects.first().id
        )
    }
    var showPresentSheet by remember { mutableStateOf(false) }
    var lastEvidenceReply by remember(selectedSuspectId) { mutableStateOf<Pair<String, Boolean>?>(null) }

    val suspect = mysteryCase.suspects.firstOrNull { it.id == selectedSuspectId } ?: mysteryCase.suspects.first()
    val dialogueState = state.dialoguesMap[mysteryCase.id]?.firstOrNull { it.suspectId == suspect.id }
    val currentNodeId = dialogueState?.currentNodeId ?: suspect.startNodeId
    val currentNode = suspect.nodes[currentNodeId] ?: suspect.nodes.values.first()
    val reliability = dialogueState?.reliability ?: suspect.initialReliability
    val exposedIds = dialogueState?.exposedContradictionIdsCsv
        ?.split(",")?.filter { it.isNotBlank() }?.toSet().orEmpty()
    val recordedIds = dialogueState?.recordedStatementIdsCsv
        ?.split(",")?.filter { it.isNotBlank() }?.toSet().orEmpty()

    val discoveredIds = state.discoveredEvidenceMap[mysteryCase.id]?.map { it.evidenceId }?.toSet().orEmpty()
    val availableEvidence = mysteryCase.evidence.filter { it.id in discoveredIds }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("interrogate_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                        Column {
                            Text("INTERROGATION CHAMBER", style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
                            Text(mysteryCase.title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    TacticalBadge(
                        label = "${exposedIds.size} CAUGHT",
                        accent = if (exposedIds.isNotEmpty()) ContradictionCrimson else ElectricBlue,
                        icon = Icons.Rounded.Bolt,
                    )
                }
            }

            // Suspect Selector Pills
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(mysteryCase.suspects, key = { it.id }) { s ->
                        val active = s.id == suspect.id
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                if (active) 1.5.dp else 1.dp,
                                if (active) InvestigationAmber else MaterialTheme.colorScheme.outline,
                            ),
                            modifier = Modifier
                                .clickable {
                                    selectedSuspectId = s.id
                                    lastEvidenceReply = null
                                }
                                .testTag("suspect_tab_${s.id}"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = if (active) InvestigationAmber else ElectricBlue, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.name, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Atmospheric Interrogation Scene + Suspect Profile Overlay
            item {
                ParallaxDepthScene(
                    backdrop = SceneBackdrop.INTERROGATION,
                    contentDescription = "Interrogation chamber with ${suspect.name}",
                    graphicsQuality = state.settings.graphicsQuality,
                    reducedMotion = state.settings.reducedMotion,
                    modifier = Modifier.fillMaxWidth().height(176.dp),
                    overlayContent = {
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                TacticalBadge(label = suspect.accentTag, accent = ElectricBlue)
                                TacticalBadge(label = suspect.personality.uppercase(), accent = InvestigationAmber)
                            }
                            Column {
                                Text(suspect.name, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                                Text("${suspect.role} · Alibi: ${suspect.alibiClaim}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(6.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Statement Consistency (Fact-Based)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("$reliability%", style = MaterialTheme.typography.labelSmall, color = if (reliability < 55) ContradictionCrimson else VerifiedEmerald)
                                }
                                LinearProgressIndicator(
                                    progress = { reliability / 100f },
                                    color = if (reliability < 55) ContradictionCrimson else VerifiedEmerald,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth().height(5.dp),
                                )
                            }
                        }
                    },
                )
            }

            // Current Suspect Dialogue Line
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${suspect.name.uppercase()} · SCRIPTED TRANSCRIPT", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        Text("\"${currentNode.speakerLine}\"", style = MaterialTheme.typography.bodyLarge)
                        currentNode.recordableStatement?.let { rec ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                                    Icon(Icons.Rounded.FactCheck, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Logged: $rec", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }

            // Evidence Presentation Response Banner
            lastEvidenceReply?.let { (reply, isContradiction) ->
                item {
                    val accent = if (isContradiction) ContradictionCrimson else InvestigationAmber
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = accent.copy(alpha = 0.14f),
                        border = BorderStroke(1.2.dp, accent),
                        modifier = Modifier.fillMaxWidth().testTag("evidence_reaction_card"),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isContradiction) "CONTRADICTION EXPOSED!" else "RESPONSE TO EVIDENCE",
                                style = MaterialTheme.typography.labelLarge,
                                color = accent,
                            )
                            Text("\"$reply\"", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // Present Evidence Button
            item {
                Button(
                    onClick = { showPresentSheet = true },
                    colors = ButtonDefaults.buttonColors(containerColor = InvestigationAmber, contentColor = MidnightAbyss),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("present_evidence_button"),
                ) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Present Evidence (${availableEvidence.size} clues ready)", fontWeight = FontWeight.Bold)
                }
            }

            // Branching Dialogue Choices
            if (currentNode.choices.isNotEmpty()) {
                item {
                    Text("QUESTIONING BRANCHES", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                }
                items(currentNode.choices, key = { it.id }) { choice ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                lastEvidenceReply = null
                                onChooseDialogue(suspect.id, choice.nextNodeId)
                            }
                            .testTag("dialogue_choice_${choice.id}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(14.dp),
                        ) {
                            Text(choice.prompt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Spacer(Modifier.width(8.dp))
                            TacticalBadge(label = choice.tag.uppercase(), accent = ElectricBlue)
                        }
                    }
                }
            } else {
                item {
                    OutlinedButton(
                        onClick = {
                            lastEvidenceReply = null
                            onChooseDialogue(suspect.id, suspect.startNodeId)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Restart Interview Branch")
                    }
                }
            }

            // Statement & Exposed Contradictions Comparison Log
            if (recordedIds.isNotEmpty() || exposedIds.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("COMPARISON LOG (NON-PSYCHOLOGICAL FACTS)", style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
                            Text("Note: Consistency tracks verifiable mismatches between quotes and evidence—never facial expressions.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            exposedIds.forEach { cid ->
                                val rule = mysteryCase.contradictions.firstOrNull { it.id == cid }
                                if (rule != null) {
                                    Text("• ${rule.explanation}", style = MaterialTheme.typography.bodySmall, color = ContradictionCrimson)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dramatic Contradiction Overlay
        AnimatedVisibility(
            visible = state.contradictionFlashTitle != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            state.contradictionFlashTitle?.let { desc ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MidnightAbyss.copy(alpha = 0.94f),
                    border = BorderStroke(2.dp, ContradictionCrimson),
                    modifier = Modifier.padding(24.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = ContradictionCrimson, modifier = Modifier.size(36.dp))
                        Text("CONTRADICTION EXPOSED", style = MaterialTheme.typography.headlineMedium, color = ContradictionCrimson)
                        Text(desc, style = MaterialTheme.typography.bodyMedium)
                        Button(
                            onClick = onDismissContradictionFlash,
                            colors = ButtonDefaults.buttonColors(containerColor = ContradictionCrimson),
                        ) {
                            Text("Record & Continue")
                        }
                    }
                }
            }
        }
    }

    // Present Evidence Modal Picker
    if (showPresentSheet) {
        AlertDialog(
            onDismissRequest = { showPresentSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Present Evidence to ${suspect.name}", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (availableEvidence.isEmpty()) {
                        Text("No evidence collected yet. Explore the crime scene first!", style = MaterialTheme.typography.bodySmall)
                    } else {
                        availableEvidence.forEach { ev ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showPresentSheet = false
                                        lastEvidenceReply = onPresentEvidence(suspect.id, ev.id)
                                    }
                                    .testTag("present_ev_${ev.id}"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(12.dp),
                                ) {
                                    Text(ev.code, style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
                                    Spacer(Modifier.width(8.dp))
                                    Text(ev.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                OutlinedButton(onClick = { showPresentSheet = false }) { Text("Cancel") }
            },
        )
    }
}
