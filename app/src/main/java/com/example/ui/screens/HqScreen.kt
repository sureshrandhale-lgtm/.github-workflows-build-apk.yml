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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Workspaces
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.data.CaseVault
import com.example.game.model.HqWing
import com.example.ui.components.OfflineStatusPill
import com.example.ui.components.ParallaxDepthScene
import com.example.ui.components.TacticalBadge
import com.example.ui.state.AppDestination
import com.example.ui.state.MindHunterUiState
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.InvestigationAmber
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.VerifiedEmerald

@Composable
fun HqScreen(
    state: MindHunterUiState,
    onSelectWing: (HqWing) -> Unit,
    onPerformWingAction: (HqWing) -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onLaunchDaily: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeWing = state.selectedHqWing
    val wingUnlocked = state.profile.xp >= activeWing.unlockXp
    val nextRank = state.nextRank
    val xpProgress = if (nextRank != null) {
        val span = (nextRank.minXp - state.rank.minXp).coerceAtLeast(1)
        ((state.profile.xp - state.rank.minXp).toFloat() / span).coerceIn(0f, 1f)
    } else 1f
    val activeCase = state.activeCase
    val discoveredCount = state.discoveredEvidenceMap[activeCase.id]?.size ?: 0

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header Bar with Rank, Tutorial, Settings
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MIND HUNTER",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(3.dp))
                    OfflineStatusPill()
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onNavigate(AppDestination.Tutorial) },
                        modifier = Modifier.testTag("hq_tutorial_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = "Open Field Manual tutorial",
                            tint = ElectricBlue,
                        )
                    }
                    IconButton(
                        onClick = { onNavigate(AppDestination.Settings) },
                        modifier = Modifier.testTag("hq_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Open Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Interactive 3D-Depth Parallax HQ Hero
        item {
            ParallaxDepthScene(
                backdrop = activeWing.backdrop,
                contentDescription = "${activeWing.title} 3D parallax scene",
                graphicsQuality = state.settings.graphicsQuality,
                reducedMotion = state.settings.reducedMotion,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(238.dp)
                    .testTag("hq_parallax_scene"),
                overlayContent = {
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TacticalBadge(
                                label = if (wingUnlocked) "SECTOR ONLINE" else "LOCKED · ${activeWing.unlockXp} XP",
                                accent = if (wingUnlocked) VerifiedEmerald else InvestigationAmber,
                                icon = if (wingUnlocked) Icons.Rounded.Shield else Icons.Rounded.Lock,
                            )
                            TacticalBadge(
                                label = "${state.rank.badgeCode} · ${state.rank.title.uppercase()}",
                                accent = ElectricBlue,
                            )
                        }
                        Column {
                            Text(
                                text = activeWing.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = activeWing.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Button(
                                    onClick = { onPerformWingAction(activeWing) },
                                    enabled = wingUnlocked,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (wingUnlocked) InvestigationAmber else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MidnightAbyss,
                                    ),
                                    modifier = Modifier.testTag("hq_wing_action_button"),
                                ) {
                                    Text(
                                        text = if (wingUnlocked) activeWing.actionLabel else "Unlock at ${activeWing.unlockXp} XP",
                                        fontWeight = FontWeight.Bold,
                                    )
                                    if (wingUnlocked) {
                                        Spacer(Modifier.width(6.dp))
                                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                }
                                TacticalBadge(label = "GEAR: ${activeWing.equipmentUpgrade}", accent = ElectricBlue)
                            }
                        }
                    }
                },
            )
        }

        // 7 HQ Wing Selector Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "HEADQUARTERS WINGS (${HqWing.entries.count { state.profile.xp >= it.unlockXp }}/${HqWing.entries.size} UNLOCKED)",
                    style = MaterialTheme.typography.labelSmall,
                    color = InvestigationAmber,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HqWing.entries) { wing ->
                        val selected = wing == activeWing
                        val unlocked = state.profile.xp >= wing.unlockXp
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                selected -> MaterialTheme.colorScheme.primaryContainer
                                unlocked -> MaterialTheme.colorScheme.surfaceContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = when {
                                    selected -> ElectricBlue
                                    unlocked -> MaterialTheme.colorScheme.outline
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                },
                            ),
                            modifier = Modifier
                                .clickable { onSelectWing(wing) }
                                .testTag("hq_wing_chip_${wing.id}"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            ) {
                                if (!unlocked) {
                                    Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = InvestigationAmber, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(5.dp))
                                }
                                Text(
                                    text = wing.shortTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) ElectricBlue else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Case Resume Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TacticalBadge(label = "ACTIVE FILE · ${activeCase.code}", accent = ElectricBlue)
                        Text(
                            text = "${state.storyCasesSolvedCount}/${CaseVault.storyCases.size} Story Solved",
                            style = MaterialTheme.typography.labelSmall,
                            color = VerifiedEmerald,
                        )
                    }
                    Text(activeCase.title, style = MaterialTheme.typography.titleLarge)
                    Text(activeCase.synopsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LinearProgressIndicator(
                        progress = {
                            if (activeCase.evidence.isEmpty()) 0f
                            else (discoveredCount.toFloat() / activeCase.evidence.size).coerceIn(0f, 1f)
                        },
                        color = ElectricBlue,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Evidence: $discoveredCount / ${activeCase.evidence.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = { onNavigate(AppDestination.Investigation(activeCase.id)) },
                            modifier = Modifier.testTag("resume_active_case_button"),
                        ) {
                            Text("Resume Scene")
                        }
                    }
                }
            }
        }

        // Quick Action Grid: Lab, Master Mind, Daily Case
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickHqTile(
                    title = "Evidence Lab",
                    subtitle = "${state.completedActivitiesMap.values.count { it.activityType == "LAB" && it.solvedCorrectly }}/${CaseVault.labPuzzles.size} Solved",
                    icon = Icons.Rounded.Science,
                    accent = ElectricBlue,
                    onClick = { onNavigate(AppDestination.EvidenceLab) },
                    modifier = Modifier.weight(1f).testTag("hq_quick_lab"),
                )
                QuickHqTile(
                    title = "Master Mind",
                    subtitle = "${state.completedActivitiesMap.values.count { it.activityType == "MASTER_MIND" && it.solvedCorrectly }}/${CaseVault.masterMindStages.size} Won",
                    icon = Icons.Rounded.Psychology,
                    accent = InvestigationAmber,
                    onClick = { onNavigate(AppDestination.MasterMind) },
                    modifier = Modifier.weight(1f).testTag("hq_quick_mastermind"),
                )
            }
        }

        // Daily Case + XP Bar Row
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("INVESTIGATOR PROGRESSION", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                            Text("${state.profile.xp} XP · ${state.rank.title}", style = MaterialTheme.typography.titleMedium)
                        }
                        OutlinedButton(
                            onClick = onLaunchDaily,
                            modifier = Modifier.testTag("hq_daily_case_button"),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Daily Case")
                        }
                    }
                    LinearProgressIndicator(
                        progress = { xpProgress },
                        color = InvestigationAmber,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth().height(7.dp),
                    )
                    Text(
                        text = nextRank?.let { "${it.minXp - state.profile.xp} XP to ${it.title}" }
                            ?: "Maximum rank achieved — Master Detective.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // First-launch tutorial nudge
        if (!state.settings.tutorialCompleted) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, InvestigationAmber.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(AppDestination.Tutorial) }
                        .testTag("hq_tutorial_banner"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Icon(Icons.Rounded.Workspaces, contentDescription = null, tint = InvestigationAmber)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("New to Mind Hunter?", style = MaterialTheme.typography.titleMedium, color = InvestigationAmber)
                            Text("Read the 6-step Field Manual for zoom secrets, contradictions, and board linking.", style = MaterialTheme.typography.bodySmall)
                        }
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = InvestigationAmber)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickHqTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(24.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
