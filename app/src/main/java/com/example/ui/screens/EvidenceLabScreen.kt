package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.example.game.data.CaseVault
import com.example.ui.components.TacticalBadge
import com.example.ui.state.MindHunterUiState
import com.example.ui.theme.ContradictionCrimson
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.InvestigationAmber
import com.example.ui.theme.VerifiedEmerald

@Composable
fun EvidenceLabScreen(
    state: MindHunterUiState,
    onBack: () -> Unit,
    onSubmitAnswer: (String, Boolean, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var selectedPuzzleId by remember { mutableStateOf(CaseVault.labPuzzles.first().id) }
    var selectedChoiceIdx by remember(selectedPuzzleId) { mutableIntStateOf(-1) }
    var submittedResult by remember(selectedPuzzleId) { mutableStateOf<Boolean?>(null) }

    val puzzle = CaseVault.labPuzzles.firstOrNull { it.id == selectedPuzzleId } ?: CaseVault.labPuzzles.first()
    val solvedCount = CaseVault.labPuzzles.count { state.completedActivitiesMap[it.id]?.solvedCorrectly == true }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("lab_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text("EVIDENCE ANALYSIS LAB", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        Text("Logic & Cipher Drills", style = MaterialTheme.typography.titleLarge)
                    }
                }
                TacticalBadge(label = "$solvedCount/${CaseVault.labPuzzles.size} SOLVED", accent = VerifiedEmerald, icon = Icons.Rounded.Science)
            }
        }

        // Puzzle Picker Cards
        items(CaseVault.labPuzzles, key = { it.id }) { item ->
            val selected = item.id == puzzle.id
            val solved = state.completedActivitiesMap[item.id]?.solvedCorrectly == true
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    if (selected) 1.5.dp else 1.dp,
                    when {
                        solved -> VerifiedEmerald
                        selected -> ElectricBlue
                        else -> MaterialTheme.colorScheme.outline
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedPuzzleId = item.id }
                    .testTag("lab_puzzle_${item.id}"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${item.code} · ${item.type.label.uppercase()} · L${item.difficulty.level}", style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                    }
                    if (solved) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Solved", tint = VerifiedEmerald)
                    } else {
                        Text("+${item.xpReward} XP", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                    }
                }
            }
        }

        // Active Puzzle Workbench
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TacticalBadge(label = puzzle.type.label.uppercase(), accent = ElectricBlue)
                    Text(puzzle.title, style = MaterialTheme.typography.headlineMedium)
                    Text(puzzle.prompt, style = MaterialTheme.typography.bodyMedium)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = puzzle.clueBlock,
                            style = MaterialTheme.typography.labelMedium,
                            color = InvestigationAmber,
                            modifier = Modifier.padding(12.dp),
                        )
                    }

                    puzzle.options.forEachIndexed { idx, opt ->
                        val picked = selectedChoiceIdx == idx
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (picked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(if (picked) 1.5.dp else 1.dp, if (picked) ElectricBlue else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedChoiceIdx = idx }
                                .testTag("lab_option_$idx"),
                        ) {
                            Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                        }
                    }

                    Button(
                        onClick = {
                            if (selectedChoiceIdx >= 0) {
                                val correct = selectedChoiceIdx == puzzle.correctOptionIndex
                                submittedResult = correct
                                onSubmitAnswer(puzzle.id, correct, puzzle.xpReward)
                            }
                        },
                        enabled = selectedChoiceIdx >= 0,
                        modifier = Modifier.fillMaxWidth().testTag("lab_verify_button"),
                    ) {
                        Text("Verify Deduction")
                    }

                    submittedResult?.let { ok ->
                        val accent = if (ok) VerifiedEmerald else ContradictionCrimson
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = accent.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, accent),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.padding(12.dp),
                            ) {
                                Icon(
                                    imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (ok) "VERIFIED (+${puzzle.xpReward} XP)" else "INCORRECT — TRY AGAIN (+15 XP attempt)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = accent,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(puzzle.explanation, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
