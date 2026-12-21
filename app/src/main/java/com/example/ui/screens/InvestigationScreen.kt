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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.game.model.DifficultyTier
import com.example.game.model.EvidenceItem
import com.example.game.model.EvidenceType
import com.example.game.model.MysteryCase
import com.example.ui.components.ParallaxDepthScene
import com.example.ui.components.TacticalBadge
import com.example.ui.components.formatTimer
import com.example.ui.state.AppDestination
import com.example.ui.state.MindHunterUiState
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.InvestigationAmber
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.VerifiedEmerald

@Composable
fun InvestigationScreen(
    mysteryCase: MysteryCase,
    state: MindHunterUiState,
    onBack: () -> Unit,
    onDiscoverEvidence: (String, Float, Float) -> Unit,
    onOpenEvidence: (String) -> Unit,
    onRoomChanged: (String) -> Unit,
    onRequestHint: () -> Unit,
    onDismissHint: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val progress = state.caseProgressMap[mysteryCase.id]
    val difficulty = progress?.difficultyName?.let { n ->
        DifficultyTier.entries.firstOrNull { it.name == n }
    } ?: state.selectedDifficulty
    val hintsRemaining = (difficulty.maxHints - (progress?.hintsUsed ?: 0)).coerceAtLeast(0)

    var selectedRoomId by remember(mysteryCase.id) {
        mutableStateOf(
            progress?.lastRoomId?.takeIf { id -> mysteryCase.rooms.any { it.id == id } }
                ?: mysteryCase.rooms.first().id
        )
    }
    val currentRoom = mysteryCase.rooms.firstOrNull { it.id == selectedRoomId } ?: mysteryCase.rooms.first()
    val discoveredList = state.discoveredEvidenceMap[mysteryCase.id].orEmpty()
    val discoveredIds = discoveredList.map { it.evidenceId }.toSet()
    val discoveredEntitiesMap = discoveredList.associateBy { it.evidenceId }
    val discoveredItems = mysteryCase.evidence.filter { it.id in discoveredIds }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Top Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("inv_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    Column {
                        Text(mysteryCase.code, style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
                        Text(mysteryCase.title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    state.timeRemainingSeconds?.let { secs ->
                        TacticalBadge(
                            label = formatTimer(secs),
                            accent = if (secs < 90) MaterialTheme.colorScheme.error else InvestigationAmber,
                            icon = Icons.Rounded.Timer,
                        )
                    }
                    IconButton(onClick = onRequestHint, modifier = Modifier.testTag("inv_hint_button")) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = "Request hint ($hintsRemaining left)",
                            tint = if (hintsRemaining > 0) InvestigationAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Room Switcher
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(mysteryCase.rooms) { room ->
                    val active = room.id == currentRoom.id
                    val foundInRoom = room.hotspots.count { it.evidenceId in discoveredIds }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            if (active) 1.5.dp else 1.dp,
                            if (active) ElectricBlue else MaterialTheme.colorScheme.outline,
                        ),
                        modifier = Modifier
                            .clickable {
                                selectedRoomId = room.id
                                onRoomChanged(room.id)
                            }
                            .testTag("room_tab_${room.id}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = room.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) ElectricBlue else MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "$foundInRoom/${room.hotspots.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (foundInRoom == room.hotspots.size) VerifiedEmerald else InvestigationAmber,
                            )
                        }
                    }
                }
            }
        }

        // Interactive 3D-Depth Crime Scene with Hotspots
        item {
            ParallaxDepthScene(
                backdrop = currentRoom.backdrop,
                contentDescription = "${currentRoom.title} crime scene",
                graphicsQuality = state.settings.graphicsQuality,
                reducedMotion = state.settings.reducedMotion,
                hotspots = currentRoom.hotspots,
                discoveredEvidenceIds = discoveredIds,
                onHotspotClick = { hotspot ->
                    onDiscoverEvidence(hotspot.evidenceId, hotspot.xFraction, hotspot.yFraction)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp)
                    .testTag("crime_scene_parallax"),
                overlayContent = {
                    Surface(
                        color = MidnightAbyss.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Text(
                            text = "${currentRoom.subtitle} · Drag to tilt · Tap markers",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                },
            )
        }

        // Action Buttons: Interrogate & Open Board
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = { onNavigate(AppDestination.Interrogation(mysteryCase.id)) },
                    colors = ButtonDefaults.buttonColors(containerColor = InvestigationAmber, contentColor = MidnightAbyss),
                    modifier = Modifier.weight(1f).testTag("go_interrogate_button"),
                ) {
                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Interrogate (${mysteryCase.suspects.size})", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { onNavigate(AppDestination.Board) },
                    modifier = Modifier.weight(1f).testTag("go_board_button"),
                ) {
                    Icon(Icons.Rounded.Dashboard, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Board & Verdict", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Evidence Tray
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "COLLECTED EVIDENCE (${discoveredItems.size}/${mysteryCase.evidence.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricBlue,
                )
                Text(
                    text = "Hints left: $hintsRemaining",
                    style = MaterialTheme.typography.labelSmall,
                    color = InvestigationAmber,
                )
            }
        }

        if (discoveredItems.isEmpty()) {
            item {
                Text(
                    text = "Tap the glowing amber markers in the scene above to collect clues.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(discoveredItems, key = { it.id }) { item ->
                val discoveredEntity = discoveredEntitiesMap[item.id]
                val secretsFound = discoveredEntity?.zoomSecretIdsCsv
                    ?.split(",")?.count { it.isNotBlank() } ?: 0
                EvidenceTrayCard(
                    item = item,
                    secretsFound = secretsFound,
                    onClick = { onOpenEvidence(item.id) },
                )
            }
        }
    }

    // Hint Modal
    state.activeHintText?.let { hint ->
        AlertDialog(
            onDismissRequest = onDismissHint,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = { Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = InvestigationAmber) },
            title = { Text("Investigation Hint", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(hint, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "$hintsRemaining hint(s) remaining on ${difficulty.label} tier.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                OutlinedButton(onClick = onDismissHint) { Text("Got It") }
            },
        )
    }
}

@Composable
private fun EvidenceTrayCard(
    item: EvidenceItem,
    secretsFound: Int,
    onClick: () -> Unit,
) {
    val icon = evidenceIcon(item.type)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("evidence_card_${item.id}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.size(44.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = item.type.label,
                    tint = ElectricBlue,
                    modifier = Modifier.padding(10.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(item.code, style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
                    Text(item.type.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                    Text("· ${item.timestampLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(item.title, style = MaterialTheme.typography.titleMedium)
                Text(item.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (item.zoomClues.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                        Icon(
                            imageVector = if (secretsFound >= item.zoomClues.size) Icons.Rounded.Verified else Icons.Rounded.Search,
                            contentDescription = null,
                            tint = if (secretsFound >= item.zoomClues.size) VerifiedEmerald else InvestigationAmber,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (secretsFound >= item.zoomClues.size) "Zoom details uncovered" else "Zoom secrets: $secretsFound/${item.zoomClues.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (secretsFound >= item.zoomClues.size) VerifiedEmerald else InvestigationAmber,
                        )
                    }
                }
            }
        }
    }
}

fun evidenceIcon(type: EvidenceType) = when (type) {
    EvidenceType.DOCUMENT -> Icons.Rounded.Description
    EvidenceType.PHOTO -> Icons.Rounded.Image
    EvidenceType.RECORDING -> Icons.Rounded.GraphicEq
    EvidenceType.TIMELINE -> Icons.Rounded.Schedule
    EvidenceType.STATEMENT -> Icons.Rounded.RecordVoiceOver
    EvidenceType.MAP -> Icons.Rounded.Map
    EvidenceType.OBJECT -> Icons.Rounded.Search
}
