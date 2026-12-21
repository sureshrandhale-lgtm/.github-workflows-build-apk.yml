package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.data.CaseVault
import com.example.game.model.DifficultyTier
import com.example.game.model.GameMode
import com.example.game.model.MysteryCase
import com.example.ui.components.TacticalBadge
import com.example.ui.components.TacticalSectionHeader
import com.example.ui.components.drawableRes
import com.example.ui.components.formatTimer
import com.example.ui.state.AppDestination
import com.example.ui.state.MindHunterUiState
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.InvestigationAmber
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.VerifiedEmerald

@Composable
fun CasesHubScreen(
    state: MindHunterUiState,
    onSelectMode: (GameMode) -> Unit,
    onSelectDifficulty: (DifficultyTier) -> Unit,
    onShowBriefing: (MysteryCase) -> Unit,
    onDismissBriefing: () -> Unit,
    onLaunchCase: (MysteryCase, GameMode, DifficultyTier, Boolean) -> Unit,
    onLaunchDaily: () -> Unit,
    onRefreshCasePack: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val displayedCases = when (state.selectedMode) {
        GameMode.STORY, GameMode.FREE, GameMode.TIME_CHALLENGE -> state.allCases.filter { it.isStoryCase }
        GameMode.ENDLESS -> state.allCases.filter { it.isGenerated && !it.id.startsWith("daily_") }
        GameMode.DAILY -> state.allCases.filter { it.id.startsWith("daily_") }
        else -> emptyList()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TacticalSectionHeader(
                eyebrow = "CASE BRIEFING ROOM",
                title = "Investigations & Modes",
                trailing = {
                    TacticalBadge(
                        label = "${state.storyCasesSolvedCount}/3 CORE SOLVED",
                        accent = if (state.refreshUnlocked) VerifiedEmerald else InvestigationAmber,
                    )
                },
            )
        }

        // All 7 Game Modes Selector
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GameMode.entries) { mode ->
                    val selected = mode == state.selectedMode
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            if (selected) 1.5.dp else 1.dp,
                            if (selected) ElectricBlue else MaterialTheme.colorScheme.outline,
                        ),
                        modifier = Modifier
                            .clickable { onSelectMode(mode) }
                            .testTag("mode_chip_${mode.name}"),
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) ElectricBlue else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        )
                    }
                }
            }
        }

        // Mode tagline + Difficulty Tier selector
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(state.selectedMode.tagline, style = MaterialTheme.typography.bodyMedium, color = ElectricBlue)
                    Text("DIFFICULTY TIER (SCALES HINTS, XP & TIMER)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(DifficultyTier.entries) { tier ->
                            val selected = tier == state.selectedDifficulty
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) InvestigationAmber else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clickable { onSelectDifficulty(tier) }
                                    .testTag("difficulty_${tier.name}"),
                            ) {
                                Text(
                                    text = "L${tier.level} ${tier.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MidnightAbyss else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Hints: ${state.selectedDifficulty.maxHints}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("XP: ${state.selectedDifficulty.xpMultiplier}x", style = MaterialTheme.typography.labelSmall, color = VerifiedEmerald)
                        if (state.selectedMode == GameMode.TIME_CHALLENGE) {
                            Text("Clock: ${formatTimer(state.selectedDifficulty.timeLimitSeconds)}", style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
                        }
                    }
                }
            }
        }

        // Refresh Case Pack Banner (Core user request: refresh after solving deep 3 cases!)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (state.refreshUnlocked) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    1.dp,
                    if (state.refreshUnlocked) InvestigationAmber else MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(14.dp),
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (state.refreshUnlocked) Icons.Rounded.Refresh else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = InvestigationAmber,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (state.refreshUnlocked) "Case Pack Refresh Ready (Pack #${state.profile.refreshGeneration})" else "Case Pack Refresh (Solve 3 Story Cases)",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Text(
                            text = if (state.refreshUnlocked) {
                                "Generate 3 brand-new deterministic offline cases with verified contradictions & solutions."
                            } else {
                                "Complete Cases 1, 2, and 3 (${state.storyCasesSolvedCount}/3 solved) to unlock fresh offline mysteries."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = onRefreshCasePack,
                        enabled = state.refreshUnlocked,
                        colors = ButtonDefaults.buttonColors(containerColor = InvestigationAmber, contentColor = MidnightAbyss),
                        modifier = Modifier.testTag("refresh_case_pack_button"),
                    ) {
                        Text("Refresh")
                    }
                }
            }
        }

        // Special interactive mode redirect panels
        if (state.selectedMode == GameMode.MASTER_MIND) {
            item {
                SpecialModeCard(
                    title = "Master Mind Challenge",
                    subtitle = "4 escalating logic encounters against the recurring scripted rival. No AI—pure deductive skill.",
                    action = "Enter Signal Chamber",
                    accent = InvestigationAmber,
                    onClick = { onNavigate(AppDestination.MasterMind) },
                    testTag = "open_master_mind_button",
                )
            }
        } else if (state.selectedMode == GameMode.EVIDENCE_LAB) {
            item {
                SpecialModeCard(
                    title = "Evidence Analysis Lab",
                    subtitle = "Practice ciphers, alibi matrix elimination, spectrometer matches, and timeline repair drills.",
                    action = "Open Lab Drills",
                    accent = ElectricBlue,
                    onClick = { onNavigate(AppDestination.EvidenceLab) },
                    testTag = "open_evidence_lab_button",
                )
            }
        } else if (state.selectedMode == GameMode.DAILY && displayedCases.isEmpty()) {
            item {
                SpecialModeCard(
                    title = "Today's Offline Case File",
                    subtitle = "Generated deterministically from today's date seed—100% playable offline in airplane mode.",
                    action = "Open Daily File",
                    accent = VerifiedEmerald,
                    onClick = onLaunchDaily,
                    testTag = "generate_daily_case_button",
                )
            }
        } else if (state.selectedMode == GameMode.ENDLESS && displayedCases.isEmpty()) {
            item {
                SpecialModeCard(
                    title = "Endless Mystery Vault",
                    subtitle = if (state.refreshUnlocked) {
                        "Tap Refresh above to generate 3 brand-new deterministic cases."
                    } else {
                        "Solve the 3 deep Story Mode cases first to unlock the Refresh Case Vault."
                    },
                    action = if (state.refreshUnlocked) "Generate Pack Now" else "Return to Story Mode",
                    accent = ElectricBlue,
                    onClick = {
                        if (state.refreshUnlocked) onRefreshCasePack() else onSelectMode(GameMode.STORY)
                    },
                    testTag = "endless_action_button",
                )
            }
        }

        // Case Cards
        items(displayedCases, key = { it.id }) { mysteryCase ->
            val progress = state.caseProgressMap[mysteryCase.id]
            val solved = progress?.status == "SOLVED"
            val storyIndex = CaseVault.storyCases.indexOfFirst { it.id == mysteryCase.id }
            val unlocked = !mysteryCase.isStoryCase ||
                state.selectedMode == GameMode.FREE ||
                storyIndex <= 0 ||
                state.caseProgressMap[CaseVault.storyCases[storyIndex - 1].id]?.status == "SOLVED"

            CaseDossierCard(
                mysteryCase = mysteryCase,
                solved = solved,
                unlocked = unlocked,
                endingGrade = progress?.endingGrade,
                discoveredCount = state.discoveredEvidenceMap[mysteryCase.id]?.size ?: 0,
                isTimeChallenge = state.selectedMode == GameMode.TIME_CHALLENGE,
                onClick = { onShowBriefing(mysteryCase) },
            )
        }
    }

    // Briefing & Launch Modal
    state.briefingCase?.let { bc ->
        val progress = state.caseProgressMap[bc.id]
        val hasProgress = progress != null
        AlertDialog(
            onDismissRequest = onDismissBriefing,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                Column {
                    TacticalBadge(label = "${bc.code} · ${bc.category.uppercase()}", accent = ElectricBlue)
                    Spacer(Modifier.height(6.dp))
                    Text(bc.title, style = MaterialTheme.typography.headlineMedium)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    bc.openingBriefing.forEachIndexed { idx, line ->
                        Text("${idx + 1}. $line", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    bc.masterMindNote?.let { note ->
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = "MASTER MIND NOTE: \"$note\"",
                                style = MaterialTheme.typography.labelSmall,
                                color = InvestigationAmber,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (hasProgress && progress.status == "SOLVED") {
                        OutlinedButton(
                            onClick = { onLaunchCase(bc, state.selectedMode, state.selectedDifficulty, true) },
                            modifier = Modifier.testTag("replay_case_button"),
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Replay")
                        }
                    }
                    Button(
                        onClick = { onLaunchCase(bc, state.selectedMode, state.selectedDifficulty, false) },
                        modifier = Modifier.testTag("launch_case_button"),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (hasProgress && progress.status != "SOLVED") "Resume" else "Investigate")
                    }
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onDismissBriefing) { Text("Close") }
            },
        )
    }
}

@Composable
private fun CaseDossierCard(
    mysteryCase: MysteryCase,
    solved: Boolean,
    unlocked: Boolean,
    endingGrade: String?,
    discoveredCount: Int,
    isTimeChallenge: Boolean,
    onClick: () -> Unit,
) {
    val backdrop = mysteryCase.rooms.firstOrNull()?.backdrop?.drawableRes()
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            1.dp,
            when {
                solved -> VerifiedEmerald.copy(alpha = 0.65f)
                unlocked -> MaterialTheme.colorScheme.outline
                else -> MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = unlocked, onClick = onClick)
            .testTag("case_card_${mysteryCase.id}"),
    ) {
        Column {
            if (backdrop != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)),
                ) {
                    Image(
                        painter = painterResource(id = backdrop),
                        contentDescription = mysteryCase.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, MidnightAbyss.copy(alpha = 0.88f))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TacticalBadge(
                            label = mysteryCase.code,
                            accent = if (mysteryCase.isGenerated) InvestigationAmber else ElectricBlue,
                        )
                        if (solved) {
                            TacticalBadge(
                                label = "SOLVED · GRADE ${endingGrade ?: "A"}",
                                accent = VerifiedEmerald,
                                icon = Icons.Rounded.CheckCircle,
                            )
                        } else if (!unlocked) {
                            TacticalBadge(label = "LOCKED", accent = InvestigationAmber, icon = Icons.Rounded.Lock)
                        } else if (isTimeChallenge) {
                            TacticalBadge(label = "TIMED", accent = InvestigationAmber, icon = Icons.Rounded.Timer)
                        }
                    }
                    Text(
                        text = mysteryCase.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                    )
                }
            }
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(mysteryCase.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
                Text(mysteryCase.synopsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "L${mysteryCase.baseDifficulty.level} ${mysteryCase.baseDifficulty.label} · ${mysteryCase.suspects.size} suspects · ${discoveredCount}/${mysteryCase.evidence.size} clues",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "+${mysteryCase.xpReward} XP",
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricBlue,
                    )
                }
            }
        }
    }
}

@Composable
private fun SpecialModeCard(
    title: String,
    subtitle: String,
    action: String,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = accent)
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleLarge)
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = MidnightAbyss),
                modifier = Modifier.testTag(testTag),
            ) {
                Text(action, fontWeight = FontWeight.Bold)
            }
        }
    }
}
