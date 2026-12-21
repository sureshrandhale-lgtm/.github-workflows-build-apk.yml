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
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.data.CaseVault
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
fun MasterMindScreen(
    state: MindHunterUiState,
    onBack: () -> Unit,
    onSubmitStage: (String, Boolean, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var selectedStageId by remember { mutableStateOf(CaseVault.masterMindStages.first().id) }
    var choiceIdx by remember(selectedStageId) { mutableIntStateOf(-1) }
    var stageResult by remember(selectedStageId) { mutableStateOf<Boolean?>(null) }

    val stage = CaseVault.masterMindStages.firstOrNull { it.id == selectedStageId } ?: CaseVault.masterMindStages.first()
    val wonCount = CaseVault.masterMindStages.count { state.completedActivitiesMap[it.id]?.solvedCorrectly == true }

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("mm_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text("SCRIPTED MASTER RIVAL", style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
                        Text("The Master Mind", style = MaterialTheme.typography.titleLarge)
                    }
                }
                TacticalBadge(label = "$wonCount/${CaseVault.masterMindStages.size} WON", accent = InvestigationAmber, icon = Icons.Rounded.Psychology)
            }
        }

        item {
            ParallaxDepthScene(
                backdrop = SceneBackdrop.HQ_MAIN,
                contentDescription = "Master Mind signal room",
                graphicsQuality = state.settings.graphicsQuality,
                reducedMotion = state.settings.reducedMotion,
                modifier = Modifier.fillMaxWidth().height(152.dp),
                overlayContent = {
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxSize().padding(14.dp),
                    ) {
                        TacticalBadge(label = "SIGNAL ENCRYPTED · ZERO AI", accent = ContradictionCrimson)
                        Text(
                            text = "\"${stage.tauntOpening}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                },
            )
        }

        items(CaseVault.masterMindStages, key = { it.id }) { s ->
            val selected = s.id == stage.id
            val won = state.completedActivitiesMap[s.id]?.solvedCorrectly == true
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    if (selected) 1.5.dp else 1.dp,
                    if (won) VerifiedEmerald else if (selected) InvestigationAmber else MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedStageId = s.id }
                    .testTag("mm_stage_${s.id}"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("STAGE ${s.stageNumber} · +${s.xpReward} XP", style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
                        Text(s.title, style = MaterialTheme.typography.titleMedium)
                    }
                    if (won) Icon(Icons.Rounded.CheckCircle, contentDescription = "Cleared", tint = VerifiedEmerald)
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, InvestigationAmber.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stage.briefing, style = MaterialTheme.typography.bodyMedium)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stage.riddleClue, style = MaterialTheme.typography.labelMedium, color = ElectricBlue, modifier = Modifier.padding(12.dp))
                    }
                    stage.choices.forEachIndexed { idx, opt ->
                        val picked = choiceIdx == idx
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (picked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(if (picked) 1.5.dp else 1.dp, if (picked) ElectricBlue else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { choiceIdx = idx }
                                .testTag("mm_choice_$idx"),
                        ) {
                            Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                        }
                    }
                    Button(
                        onClick = {
                            if (choiceIdx >= 0) {
                                val correct = choiceIdx == stage.correctIndex
                                stageResult = correct
                                onSubmitStage(stage.id, correct, stage.xpReward)
                            }
                        },
                        enabled = choiceIdx >= 0,
                        colors = ButtonDefaults.buttonColors(containerColor = InvestigationAmber, contentColor = MidnightAbyss),
                        modifier = Modifier.fillMaxWidth().testTag("mm_submit_button"),
                    ) {
                        Text("Submit Counter-Deduction", fontWeight = FontWeight.Bold)
                    }
                    stageResult?.let { ok ->
                        val accent = if (ok) VerifiedEmerald else ContradictionCrimson
                        Surface(
                            color = accent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, accent),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(if (ok) "MASTER MIND CHECKED (+${stage.xpReward} XP)" else "MISSTEP — RECALCULATE", style = MaterialTheme.typography.labelLarge, color = accent)
                                Text(if (ok) stage.successReply else stage.failureReply, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
