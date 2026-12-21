package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.model.EvidenceItem
import com.example.game.model.SceneBackdrop
import com.example.ui.components.TacticalBadge
import com.example.ui.components.drawableRes
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.InvestigationAmber
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.VerifiedEmerald
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun EvidenceViewerDialog(
    evidence: EvidenceItem,
    backdrop: SceneBackdrop,
    uncoveredSecretIds: Set<String>,
    onDiscoverZoomSecret: (String, String) -> Unit,
    onAddNote: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var scale by remember(evidence.id) { mutableFloatStateOf(1f) }
    var offsetX by remember(evidence.id) { mutableFloatStateOf(0f) }
    var offsetY by remember(evidence.id) { mutableFloatStateOf(0f) }
    var noteDraft by remember(evidence.id) { mutableStateOf("") }
    var selectedClueText by remember(evidence.id) { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 20.dp),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            TacticalBadge(label = evidence.code, accent = InvestigationAmber)
                            TacticalBadge(label = evidence.type.label.uppercase(), accent = ElectricBlue)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(evidence.title, style = MaterialTheme.typography.titleLarge)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("evidence_viewer_close")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close evidence viewer")
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Interactive Zoomable & Pannable Examination Viewport
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MidnightAbyss)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                            .pointerInput(evidence.id) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val newScale = (scale * zoom).coerceIn(1f, 2.8f)
                                    scale = newScale
                                    if (newScale > 1.02f) {
                                        offsetX = (offsetX + pan.x).coerceIn(-240f, 240f)
                                        offsetY = (offsetY + pan.y).coerceIn(-160f, 160f)
                                    } else {
                                        offsetX = 0f
                                        offsetY = 0f
                                    }
                                }
                            },
                    ) {
                        val w = constraints.maxWidth.toFloat()
                        val h = constraints.maxHeight.toFloat()
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    translationX = offsetX
                                    translationY = offsetY
                                }
                        ) {
                            Image(
                                painter = painterResource(id = backdrop.drawableRes()),
                                contentDescription = evidence.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            // Tactical forensic reticle overlay
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 1.2f
                                drawLine(ElectricBlue.copy(alpha = 0.25f), Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), stroke)
                                drawLine(ElectricBlue.copy(alpha = 0.25f), Offset(size.width * 0.5f, 0f), Offset(size.width * 0.5f, size.height), stroke)
                                drawCircle(ElectricBlue.copy(alpha = 0.3f), radius = size.minDimension * 0.28f, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5f))
                            }
                            val halfPinPx = with(androidx.compose.ui.platform.LocalDensity.current) { 24.dp.toPx() }
                            // Clickable zoom-secret hotspots
                            evidence.zoomClues.forEach { z ->
                                val uncovered = z.id in uncoveredSecretIds
                                val color = if (uncovered) VerifiedEmerald else InvestigationAmber
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .offset {
                                            IntOffset((z.xFraction * w - halfPinPx).roundToInt(), (z.yFraction * h - halfPinPx).roundToInt())
                                        }
                                        .size(48.dp)
                                        .clickable {
                                            selectedClueText = z.discoveryText
                                            onDiscoverZoomSecret(z.id, z.discoveryText)
                                        }
                                        .testTag("zoom_clue_${z.id}"),
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MidnightAbyss.copy(alpha = 0.85f),
                                        border = BorderStroke(2.dp, color),
                                        modifier = Modifier.size(30.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (uncovered) Icons.Rounded.CheckCircle else Icons.Rounded.ZoomIn,
                                                contentDescription = "Inspect ${z.label}",
                                                tint = color,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Zoom Controls Bar
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                                .background(MidnightAbyss.copy(alpha = 0.82f), RoundedCornerShape(10.dp)),
                        ) {
                            IconButton(
                                onClick = {
                                    scale = (scale - 0.35f).coerceAtLeast(1f)
                                    if (scale == 1f) { offsetX = 0f; offsetY = 0f }
                                },
                                modifier = Modifier.testTag("zoom_out_button"),
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Zoom out", tint = ElectricBlue)
                            }
                            Text("${(scale * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                            IconButton(
                                onClick = { scale = (scale + 0.35f).coerceAtMost(2.8f) },
                                modifier = Modifier.testTag("zoom_in_button"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Zoom in", tint = ElectricBlue)
                            }
                            IconButton(onClick = { scale = 1f; offsetX = 0f; offsetY = 0f }) {
                                Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset zoom", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    // Zoom clue discovery feedback box
                    selectedClueText?.let { text ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, VerifiedEmerald),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(12.dp))
                        }
                    } ?: if (evidence.zoomClues.isNotEmpty()) {
                        Text(
                            text = "Tap the amber lens marker(s) inside the zoomed viewer to inspect hidden forensic details (${uncoveredSecretIds.size}/${evidence.zoomClues.size} found).",
                            style = MaterialTheme.typography.labelSmall,
                            color = InvestigationAmber,
                        )
                    } else Unit

                    // Full forensic report & reliability bar
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("FORENSIC REPORT · ${evidence.timestampLabel}", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                            Text(evidence.fullDetails, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(2.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Source Reliability", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${evidence.reliability}%", style = MaterialTheme.typography.labelSmall, color = VerifiedEmerald)
                            }
                            LinearProgressIndicator(
                                progress = { evidence.reliability / 100f },
                                color = VerifiedEmerald,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().height(5.dp),
                            )
                        }
                    }

                    // Audio Recording Transcript + Waveform visualization
                    evidence.audioTranscript?.let { transcript ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, InvestigationAmber.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = InvestigationAmber, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("AUDIO TRANSCRIPT", style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
                                }
                                Canvas(modifier = Modifier.fillMaxWidth().height(34.dp)) {
                                    val bars = 36
                                    val step = size.width / bars
                                    for (i in 0 until bars) {
                                        val amp = 0.25f + 0.7f * abs(sin(i * 0.55f + 0.3f))
                                        val barH = size.height * amp
                                        drawLine(
                                            color = if (i % 5 == 0) InvestigationAmber else ElectricBlue.copy(alpha = 0.75f),
                                            start = Offset(i * step + step * 0.5f, (size.height - barH) / 2f),
                                            end = Offset(i * step + step * 0.5f, (size.height + barH) / 2f),
                                            strokeWidth = step * 0.45f,
                                        )
                                    }
                                }
                                Text(transcript, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    // Personal Note Entry
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("ATTACH INVESTIGATOR NOTE", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        OutlinedTextField(
                            value = noteDraft,
                            onValueChange = { noteDraft = it },
                            placeholder = { Text("Record a theory, contradiction, or time link…") },
                            modifier = Modifier.fillMaxWidth().testTag("evidence_note_input"),
                            minLines = 2,
                        )
                        Button(
                            onClick = {
                                if (noteDraft.isNotBlank()) {
                                    onAddNote("${evidence.code}: ${evidence.title}", noteDraft)
                                    noteDraft = ""
                                }
                            },
                            enabled = noteDraft.isNotBlank(),
                            modifier = Modifier.align(Alignment.End).testTag("evidence_save_note_button"),
                        ) {
                            Icon(Icons.Rounded.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Note")
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}
