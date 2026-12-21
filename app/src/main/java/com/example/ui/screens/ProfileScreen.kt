package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.data.CaseVault
import com.example.game.model.HqWing
import com.example.game.model.InvestigatorRank
import com.example.ui.components.TacticalBadge
import com.example.ui.components.TacticalSectionHeader
import com.example.ui.state.AppDestination
import com.example.ui.state.MindHunterUiState
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.InvestigationAmber
import com.example.ui.theme.VerifiedEmerald

@Composable
fun ProfileScreen(
    state: MindHunterUiState,
    onNavigate: (AppDestination) -> Unit,
    onOpenCase: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val nextRank = state.nextRank
    val xpProgress = if (nextRank != null) {
        ((state.profile.xp - state.rank.minXp).toFloat() / (nextRank.minXp - state.rank.minXp).coerceAtLeast(1)).coerceIn(0f, 1f)
    } else 1f
    val solvedCases = state.caseProgressMap.values.filter { it.status == "SOLVED" }
    val avgAccuracy = if (solvedCases.isEmpty()) 0 else solvedCases.map { it.accuracyPercent }.average().toInt()
    val contradictionsTotal = state.dialoguesMap.values.flatten()
        .flatMap { it.exposedContradictionIdsCsv.split(",") }
        .count { it.isNotBlank() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TacticalSectionHeader(
                eyebrow = "INVESTIGATOR DOSSIER",
                title = "Rank & Archive",
                trailing = {
                    Row {
                        IconButton(onClick = { onNavigate(AppDestination.Tutorial) }, modifier = Modifier.testTag("profile_tutorial_btn")) {
                            Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = "Field Manual", tint = ElectricBlue)
                        }
                        IconButton(onClick = { onNavigate(AppDestination.Settings) }, modifier = Modifier.testTag("profile_settings_btn")) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
            )
        }

        // Rank Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            TacticalBadge(label = "${state.rank.badgeCode} · ${InvestigatorRank.entries.indexOf(state.rank) + 1}/${InvestigatorRank.entries.size}", accent = ElectricBlue, icon = Icons.Rounded.Shield)
                            Spacer(Modifier.height(6.dp))
                            Text(state.rank.title, style = MaterialTheme.typography.headlineMedium)
                        }
                        Text("${state.profile.xp} XP", style = MaterialTheme.typography.headlineLarge, color = InvestigationAmber)
                    }
                    LinearProgressIndicator(
                        progress = { xpProgress },
                        color = InvestigationAmber,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                    )
                    Text(
                        text = nextRank?.let { "${it.minXp - state.profile.xp} XP until ${it.title}" } ?: "Highest clearance achieved.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Analytics Grid
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard("SOLVED", "${solvedCases.size}", VerifiedEmerald, Modifier.weight(1f))
                MetricCard("AVG ACC", "$avgAccuracy%", ElectricBlue, Modifier.weight(1f))
                MetricCard("CAUGHT", "$contradictionsTotal", InvestigationAmber, Modifier.weight(1f))
                MetricCard("PACKS", "#${state.profile.refreshGeneration}", ElectricBlue, Modifier.weight(1f))
            }
        }

        // Unlockable HQ Equipment
        item {
            Text("HEADQUARTERS & EQUIPMENT (${HqWing.entries.count { state.profile.xp >= it.unlockXp }}/${HqWing.entries.size})", style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
        }
        items(HqWing.entries) { wing ->
            val unlocked = state.profile.xp >= wing.unlockXp
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, if (unlocked) VerifiedEmerald.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(wing.title, style = MaterialTheme.typography.titleMedium)
                        Text("Upgrade: ${wing.equipmentUpgrade}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (unlocked) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Unlocked", tint = VerifiedEmerald)
                    } else {
                        TacticalBadge(label = "${wing.unlockXp} XP", accent = InvestigationAmber, icon = Icons.Rounded.Lock)
                    }
                }
            }
        }

        // Completed Case Archive
        if (solvedCases.isNotEmpty()) {
            item {
                Text("COMPLETED CASE ARCHIVE", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
            }
            items(solvedCases, key = { it.caseId }) { cp ->
                val mc = state.allCases.firstOrNull { it.id == cp.caseId }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenCase(cp.caseId) },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mc?.title ?: cp.caseId, style = MaterialTheme.typography.titleMedium)
                            Text("Ending: ${cp.endingTitle ?: "Closed"} · Accuracy ${cp.accuracyPercent}% · Quality ${cp.deductionQuality}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TacticalBadge(label = cp.endingGrade ?: "A", accent = VerifiedEmerald)
                    }
                }
            }
        }

        // Achievements
        item {
            Text(
                text = "ACHIEVEMENTS (${state.unlockedAchievementIds.size}/${CaseVault.achievements.size})",
                style = MaterialTheme.typography.labelSmall,
                color = InvestigationAmber,
            )
        }
        items(CaseVault.achievements, key = { it.id }) { ach ->
            val earned = ach.id in state.unlockedAchievementIds
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (earned) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, if (earned) InvestigationAmber.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(12.dp),
                ) {
                    Icon(
                        imageVector = if (earned) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (earned) InvestigationAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ach.title, style = MaterialTheme.typography.titleMedium, color = if (earned) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
