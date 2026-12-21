package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.local.BoardNodeEntity
import com.example.game.logic.MysteryEngine
import com.example.game.model.BoardLinkType
import com.example.game.model.MysteryCase
import com.example.game.model.VerdictSubmission
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.TacticalBadge
import com.example.ui.state.MindHunterUiState
import com.example.ui.theme.ContradictionCrimson
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.InvestigationAmber
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.MotiveViolet
import com.example.ui.theme.VerifiedEmerald
import kotlin.math.roundToInt

private fun linkColor(type: BoardLinkType): Color = when (type) {
    BoardLinkType.SUPPORTS -> VerifiedEmerald
    BoardLinkType.CONTRADICTS -> ContradictionCrimson
    BoardLinkType.TIMELINE -> ElectricBlue
    BoardLinkType.MOTIVE -> MotiveViolet
}

@Composable
fun InvestigationBoardScreen(
    mysteryCase: MysteryCase,
    state: MindHunterUiState,
    onMoveNode: (String, String, Float, Float) -> Unit,
    onAddLink: (String, String, BoardLinkType) -> Unit,
    onRemoveLink: (String, String) -> Unit,
    onSaveTimeline: (List<String>, Boolean) -> Unit,
    onAddNote: (String, String) -> Unit,
    onDeleteNote: (Int) -> Unit,
    onSubmitVerdict: (VerdictSubmission) -> Unit,
    onDismissVerdict: () -> Unit,
    onOpenEvidence: (String) -> Unit,
    onOpenCasePicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Wall", "Timeline", "Notes", "Verdict")

    Column(modifier = modifier.fillMaxSize()) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("INVESTIGATION BOARD · ${mysteryCase.code}", style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
                Text(mysteryCase.title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(onClick = onOpenCasePicker, modifier = Modifier.testTag("board_switch_case")) {
                Text("Cases")
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = ElectricBlue,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = ElectricBlue,
                )
            },
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    modifier = Modifier.testTag("board_tab_$label"),
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selectedTab == idx) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                )
            }
        }

        when (selectedTab) {
            0 -> ClueWallTab(
                mysteryCase = mysteryCase,
                state = state,
                onMoveNode = onMoveNode,
                onAddLink = onAddLink,
                onRemoveLink = onRemoveLink,
                onOpenEvidence = onOpenEvidence,
            )
            1 -> TimelineBuilderTab(
                mysteryCase = mysteryCase,
                state = state,
                onSaveTimeline = onSaveTimeline,
            )
            2 -> NotesAndCompareTab(
                mysteryCase = mysteryCase,
                state = state,
                onAddNote = onAddNote,
                onDeleteNote = onDeleteNote,
            )
            else -> VerdictTab(
                mysteryCase = mysteryCase,
                state = state,
                onSubmitVerdict = onSubmitVerdict,
            )
        }
    }

    // Multi-Ending Verdict Reveal Dialog
    state.latestVerdict?.let { eval ->
        val isWin = eval.culpritCorrect
        val accent = if (eval.ending.grade.startsWith("S")) VerifiedEmerald else if (isWin) InvestigationAmber else ContradictionCrimson
        AlertDialog(
            onDismissRequest = onDismissVerdict,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TacticalBadge(label = "ENDING · GRADE ${eval.ending.grade}", accent = accent)
                    Text(eval.ending.title, style = MaterialTheme.typography.headlineMedium, color = accent)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(eval.ending.epilogue, style = MaterialTheme.typography.bodyMedium)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.padding(12.dp),
                        ) {
                            StatPill("ACCURACY", "${eval.accuracyPercent}%", ElectricBlue)
                            StatPill("QUALITY", "${eval.deductionQuality}", InvestigationAmber)
                            StatPill("XP", "+${eval.xpEarned}", VerifiedEmerald)
                        }
                    }
                    eval.feedbackLines.forEach { line ->
                        Text("• $line", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            confirmButton = {
                Button(onClick = onDismissVerdict, modifier = Modifier.testTag("verdict_close_button")) {
                    Text(if (isWin) "Close Case File" else "Review Evidence")
                }
            },
        )
    }
}

@Composable
private fun StatPill(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ClueWallTab(
    mysteryCase: MysteryCase,
    state: MindHunterUiState,
    onMoveNode: (String, String, Float, Float) -> Unit,
    onAddLink: (String, String, BoardLinkType) -> Unit,
    onRemoveLink: (String, String) -> Unit,
    onOpenEvidence: (String) -> Unit,
) {
    val nodes = state.boardNodesMap[mysteryCase.id].orEmpty()
    val links = state.boardLinksMap[mysteryCase.id].orEmpty()
    val linkTriples = links.map {
        Triple(it.fromId, it.toId, BoardLinkType.entries.firstOrNull { t -> t.name == it.linkType } ?: BoardLinkType.SUPPORTS)
    }
    val matchedKeys = MysteryEngine.countMatchedKeyLinks(mysteryCase, linkTriples)

    var linkMode by remember { mutableStateOf(false) }
    var selectedLinkType by remember { mutableStateOf(BoardLinkType.CONTRADICTS) }
    var pendingFromId by remember { mutableStateOf<String?>(null) }
    var boardZoom by remember { mutableFloatStateOf(1f) }
    val localPositions = remember(mysteryCase.id) { mutableStateMapOf<String, Pair<Float, Float>>() }

    val nodeLabels = remember(mysteryCase.id) {
        val evMap = mysteryCase.evidence.associate { it.id to "${it.code}: ${it.title}" }
        val sMap = mysteryCase.suspects.associate { it.id to it.name }
        evMap + sMap
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Toolbar: Link Mode, Thread Types, Zoom Controls
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (linkMode) InvestigationAmber else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, if (linkMode) InvestigationAmber else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .clickable {
                            linkMode = !linkMode
                            pendingFromId = null
                        }
                        .testTag("board_link_mode_toggle"),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Icon(Icons.Rounded.Link, contentDescription = null, tint = if (linkMode) MidnightAbyss else ElectricBlue, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (linkMode) "Linking…" else "Connect",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (linkMode) MidnightAbyss else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                TacticalBadge(
                    label = "KEY LINKS $matchedKeys/${mysteryCase.keyLinks.size}",
                    accent = if (matchedKeys >= mysteryCase.keyLinks.size) VerifiedEmerald else ElectricBlue,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { boardZoom = (boardZoom - 0.15f).coerceAtLeast(0.8f) }, modifier = Modifier.testTag("board_zoom_out")) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Zoom out board", tint = ElectricBlue)
                }
                IconButton(onClick = { boardZoom = (boardZoom + 0.15f).coerceAtMost(1.5f) }, modifier = Modifier.testTag("board_zoom_in")) {
                    Icon(Icons.Rounded.Add, contentDescription = "Zoom in board", tint = ElectricBlue)
                }
                IconButton(onClick = { boardZoom = 1f }) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset board zoom", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        if (linkMode) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(BoardLinkType.entries) { type ->
                    val active = type == selectedLinkType
                    val accent = linkColor(type)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (active) accent.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(if (active) 1.5.dp else 1.dp, accent),
                        modifier = Modifier
                            .clickable { selectedLinkType = type }
                            .testTag("link_type_${type.name}"),
                    ) {
                        Text(type.label, style = MaterialTheme.typography.labelSmall, color = accent, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                    }
                }
            }
            Text(
                text = if (pendingFromId == null) "Tap the FIRST card to start a ${selectedLinkType.label} thread."
                else "Now tap a SECOND card to connect from ${nodeLabels[pendingFromId] ?: "Card"}.",
                style = MaterialTheme.typography.labelSmall,
                color = InvestigationAmber,
            )
        }

        // Interactive Drag & Thread Canvas
        if (nodes.isEmpty()) {
            EmptyStatePanel(
                icon = Icons.Rounded.Link,
                title = "No Evidence Pinned",
                subtitle = "Collect clues from the crime scene to pin them onto the tactical wall.",
            )
        } else {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MidnightAbyss)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                    .testTag("investigation_wall_canvas"),
            ) {
                val w = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val h = constraints.maxHeight.toFloat().coerceAtLeast(1f)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = boardZoom
                            scaleY = boardZoom
                        }
                ) {
                    // Background grid + colored clue threads
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val gridStep = 44.dp.toPx()
                        var x = 0f
                        while (x < size.width) {
                            drawLine(Color(0xFF152238), Offset(x, 0f), Offset(x, size.height), 1f)
                            x += gridStep
                        }
                        var y = 0f
                        while (y < size.height) {
                            drawLine(Color(0xFF152238), Offset(0f, y), Offset(size.width, y), 1f)
                            y += gridStep
                        }

                        links.forEach { link ->
                            val nA = nodes.firstOrNull { it.nodeId == link.fromId }
                            val nB = nodes.firstOrNull { it.nodeId == link.toId }
                            if (nA != null && nB != null) {
                                val pA = localPositions[nA.nodeId] ?: (nA.normX to nA.normY)
                                val pB = localPositions[nB.nodeId] ?: (nB.normX to nB.normY)
                                val lType = BoardLinkType.entries.firstOrNull { it.name == link.linkType } ?: BoardLinkType.SUPPORTS
                                val strokeColor = linkColor(lType)
                                drawLine(
                                    color = strokeColor,
                                    start = Offset(pA.first * size.width, pA.second * size.height),
                                    end = Offset(pB.first * size.width, pB.second * size.height),
                                    strokeWidth = if (link.isValidatedMatch) 6f else 4f,
                                    pathEffect = if (link.isValidatedMatch) null else PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
                                )
                            }
                        }
                    }

                    // Draggable Suspect & Evidence Pin Cards
                    val cardHalfW = with(androidx.compose.ui.platform.LocalDensity.current) { 57.dp.roundToPx() }
                    val cardHalfH = with(androidx.compose.ui.platform.LocalDensity.current) { 30.dp.roundToPx() }
                    val minEdge = with(androidx.compose.ui.platform.LocalDensity.current) { 4.dp.roundToPx() }
                    nodes.forEach { node: BoardNodeEntity ->
                        val pos = localPositions[node.nodeId] ?: (node.normX to node.normY)
                        val isSuspect = node.nodeKind == "SUSPECT"
                        val accent = if (pendingFromId == node.nodeId) InvestigationAmber else if (isSuspect) InvestigationAmber else ElectricBlue
                        val label = nodeLabels[node.nodeId] ?: node.nodeId

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSuspect) Color(0xFF1F1C14) else Color(0xFF102036),
                            border = BorderStroke(if (pendingFromId == node.nodeId) 2.5.dp else 1.2.dp, accent),
                            tonalElevation = 6.dp,
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (pos.first * w - cardHalfW).roundToInt().coerceIn(minEdge, (w - cardHalfW * 2).roundToInt().coerceAtLeast(minEdge)),
                                        (pos.second * h - cardHalfH).roundToInt().coerceIn(minEdge, (h - cardHalfH * 2).roundToInt().coerceAtLeast(minEdge)),
                                    )
                                }
                                .width(114.dp)
                                .pointerInput(node.nodeId, linkMode) {
                                    if (!linkMode) {
                                        detectDragGestures(
                                            onDragEnd = {
                                                val p = localPositions[node.nodeId] ?: pos
                                                onMoveNode(node.nodeId, node.nodeKind, p.first, p.second)
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                val cur = localPositions[node.nodeId] ?: pos
                                                val nx = (cur.first + dragAmount.x / (w * boardZoom)).coerceIn(0.10f, 0.90f)
                                                val ny = (cur.second + dragAmount.y / (h * boardZoom)).coerceIn(0.10f, 0.90f)
                                                localPositions[node.nodeId] = nx to ny
                                            },
                                        )
                                    }
                                }
                                .clickable {
                                    if (linkMode) {
                                        val first = pendingFromId
                                        if (first == null) {
                                            pendingFromId = node.nodeId
                                        } else if (first == node.nodeId) {
                                            pendingFromId = null
                                        } else {
                                            onAddLink(first, node.nodeId, selectedLinkType)
                                            pendingFromId = null
                                        }
                                    } else if (!isSuspect) {
                                        onOpenEvidence(node.nodeId)
                                    }
                                }
                                .testTag("board_pin_${node.nodeId}"),
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = if (isSuspect) "SUSPECT" else "CLUE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Thread List (with delete support)
        if (links.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(links) { link ->
                    val lType = BoardLinkType.entries.firstOrNull { it.name == link.linkType } ?: BoardLinkType.SUPPORTS
                    val accent = linkColor(lType)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                        ) {
                            Text(
                                text = "${(nodeLabels[link.fromId] ?: link.fromId).take(10)} ↔ ${(nodeLabels[link.toId] ?: link.toId).take(10)} (${lType.label})",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                            )
                            IconButton(onClick = { onRemoveLink(link.fromId, link.toId) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove thread", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineBuilderTab(
    mysteryCase: MysteryCase,
    state: MindHunterUiState,
    onSaveTimeline: (List<String>, Boolean) -> Unit,
) {
    val progress = state.caseProgressMap[mysteryCase.id]
    val savedIds = progress?.timelineOrderCsv?.split(",")?.filter { it.isNotBlank() }.orEmpty()
    val defaultIds = mysteryCase.timeline.map { it.id }
    val initialOrder = if (savedIds.size == defaultIds.size && savedIds.all { it in defaultIds }) savedIds else defaultIds

    var orderedIds by remember(mysteryCase.id, initialOrder) { mutableStateOf(initialOrder) }
    val eventMap = mysteryCase.timeline.associateBy { it.id }
    val (matches, total) = MysteryEngine.evaluateTimelineAccuracy(mysteryCase, orderedIds)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("CHRONOLOGICAL RECONSTRUCTION", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                    Text("Order events earliest → latest using arrows.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TacticalBadge(
                    label = if (progress?.timelineVerified == true) "VERIFIED" else "$matches/$total ALIGNED",
                    accent = if (progress?.timelineVerified == true) VerifiedEmerald else InvestigationAmber,
                    icon = if (progress?.timelineVerified == true) Icons.Rounded.CheckCircle else null,
                )
            }
        }

        itemsIndexed(orderedIds, key = { _, id -> id }) { idx, eventId ->
            val ev = eventMap[eventId]
            if (ev != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        TacticalBadge(label = "#${idx + 1} · ${ev.timeLabel}", accent = ElectricBlue)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.title, style = MaterialTheme.typography.titleMedium)
                            Text(ev.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column {
                            IconButton(
                                onClick = {
                                    if (idx > 0) {
                                        val mutable = orderedIds.toMutableList()
                                        val tmp = mutable[idx - 1]
                                        mutable[idx - 1] = mutable[idx]
                                        mutable[idx] = tmp
                                        orderedIds = mutable
                                        onSaveTimeline(mutable, false)
                                    }
                                },
                                enabled = idx > 0,
                                modifier = Modifier.testTag("timeline_up_$idx"),
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move event earlier")
                            }
                            IconButton(
                                onClick = {
                                    if (idx < orderedIds.lastIndex) {
                                        val mutable = orderedIds.toMutableList()
                                        val tmp = mutable[idx + 1]
                                        mutable[idx + 1] = mutable[idx]
                                        mutable[idx] = tmp
                                        orderedIds = mutable
                                        onSaveTimeline(mutable, false)
                                    }
                                },
                                enabled = idx < orderedIds.lastIndex,
                                modifier = Modifier.testTag("timeline_down_$idx"),
                            ) {
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move event later")
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = { onSaveTimeline(orderedIds, true) },
                colors = ButtonDefaults.buttonColors(containerColor = VerifiedEmerald, contentColor = MidnightAbyss),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("verify_timeline_button"),
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Verify Chronology (+50 XP)", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun NotesAndCompareTab(
    mysteryCase: MysteryCase,
    state: MindHunterUiState,
    onAddNote: (String, String) -> Unit,
    onDeleteNote: (Int) -> Unit,
) {
    var titleDraft by remember { mutableStateOf("") }
    var bodyDraft by remember { mutableStateOf("") }
    val caseNotes = state.notes.filter { it.caseId == mysteryCase.id }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Side-by-side Suspect Alibi Comparison Matrix
        item {
            Text("SUSPECT ALIBI COMPARISON", style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
        }
        items(mysteryCase.suspects, key = { it.id }) { s ->
            val dialogue = state.dialoguesMap[mysteryCase.id]?.firstOrNull { it.suspectId == s.id }
            val exposedCount = dialogue?.exposedContradictionIdsCsv?.split(",")?.count { it.isNotBlank() } ?: 0
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, if (exposedCount > 0) ContradictionCrimson else MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(s.name, style = MaterialTheme.typography.titleMedium)
                        TacticalBadge(
                            label = if (exposedCount > 0) "$exposedCount CONTRADICTION" else "UNBROKEN",
                            accent = if (exposedCount > 0) ContradictionCrimson else ElectricBlue,
                        )
                    }
                    Text("Claim: ${s.alibiClaim}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Suspected motive: ${s.motive}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        // Add Note Composer
        item {
            Spacer(Modifier.height(4.dp))
            Text("PERSONAL INVESTIGATOR NOTES", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = titleDraft,
                onValueChange = { titleDraft = it },
                label = { Text("Note heading") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = bodyDraft,
                onValueChange = { bodyDraft = it },
                label = { Text("Observation or deduction") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("board_note_input"),
            )
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    if (bodyDraft.isNotBlank()) {
                        onAddNote(titleDraft, bodyDraft)
                        titleDraft = ""
                        bodyDraft = ""
                    }
                },
                enabled = bodyDraft.isNotBlank(),
                modifier = Modifier.testTag("board_save_note_button"),
            ) {
                Icon(Icons.Rounded.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save Note Locally")
            }
        }

        if (caseNotes.isEmpty()) {
            item {
                Text("No notes saved for this file yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(caseNotes, key = { it.id }) { note ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(note.title, style = MaterialTheme.typography.labelLarge, color = InvestigationAmber)
                            Text(note.body, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { onDeleteNote(note.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete note", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerdictTab(
    mysteryCase: MysteryCase,
    state: MindHunterUiState,
    onSubmitVerdict: (VerdictSubmission) -> Unit,
) {
    val discoveredIds = state.discoveredEvidenceMap[mysteryCase.id]?.map { it.evidenceId }?.toSet().orEmpty()
    val discoveredEvidence = mysteryCase.evidence.filter { it.id in discoveredIds }

    var culpritId by remember(mysteryCase.id) { mutableStateOf("") }
    var method by remember(mysteryCase.id) { mutableStateOf("") }
    var motive by remember(mysteryCase.id) { mutableStateOf("") }
    var proofIds by remember(mysteryCase.id) { mutableStateOf(setOf<String>()) }

    val ready = culpritId.isNotBlank() && method.isNotBlank() && motive.isNotBlank()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("FINAL DEDUCTION BRIEF", style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
            Text("Accuse accurately—your ending depends on culprit, method, motive, and supporting physical proof.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // 1. Culprit
        item { Text("1. SELECT CULPRIT", style = MaterialTheme.typography.labelLarge, color = ElectricBlue) }
        items(mysteryCase.suspects) { s ->
            val picked = culpritId == s.id
            SelectionRow(title = "${s.name} (${s.role})", selected = picked, onClick = { culpritId = s.id }, tag = "verdict_culprit_${s.id}")
        }

        // 2. Method
        item { Text("2. SELECT METHOD", style = MaterialTheme.typography.labelLarge, color = ElectricBlue) }
        items(mysteryCase.solution.methodOptions) { opt ->
            SelectionRow(title = opt, selected = method == opt, onClick = { method = opt }, tag = "verdict_method_${opt.hashCode()}")
        }

        // 3. Motive
        item { Text("3. SELECT MOTIVE", style = MaterialTheme.typography.labelLarge, color = ElectricBlue) }
        items(mysteryCase.solution.motiveOptions) { opt ->
            SelectionRow(title = opt, selected = motive == opt, onClick = { motive = opt }, tag = "verdict_motive_${opt.hashCode()}")
        }

        // 4. Supporting Proof Evidence
        item { Text("4. ATTACH SUPPORTING EVIDENCE (${proofIds.size} SELECTED)", style = MaterialTheme.typography.labelLarge, color = ElectricBlue) }
        items(discoveredEvidence) { ev ->
            val picked = ev.id in proofIds
            SelectionRow(
                title = "${ev.code} · ${ev.title}",
                selected = picked,
                onClick = {
                    proofIds = if (picked) proofIds - ev.id else proofIds + ev.id
                },
                tag = "verdict_proof_${ev.id}",
            )
        }

        item {
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { onSubmitVerdict(VerdictSubmission(culpritId, method, motive, proofIds)) },
                enabled = ready,
                colors = ButtonDefaults.buttonColors(containerColor = InvestigationAmber, contentColor = MidnightAbyss),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_verdict_button"),
            ) {
                Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Deliver Final Verdict", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SelectionRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) ElectricBlue else MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(14.dp),
        ) {
            Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            if (selected) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = ElectricBlue, modifier = Modifier.size(18.dp))
            }
        }
    }
}
