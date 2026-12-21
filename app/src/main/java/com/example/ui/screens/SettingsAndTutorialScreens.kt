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
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.game.data.CaseVault
import com.example.game.model.GraphicsQuality
import com.example.ui.components.TacticalBadge
import com.example.ui.state.MindHunterUiState
import com.example.ui.theme.ContradictionCrimson
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.InvestigationAmber
import com.example.ui.theme.VerifiedEmerald

@Composable
fun SettingsScreen(
    state: MindHunterUiState,
    onBack: () -> Unit,
    onSoundToggle: (Boolean) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onReducedMotionToggle: (Boolean) -> Unit,
    onHapticsToggle: (Boolean) -> Unit,
    onGraphicsQualityChange: (GraphicsQuality) -> Unit,
    onOpenTutorial: () -> Unit,
    onRequestReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("SYSTEM CONFIGURATION", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                    Text("Settings & Performance", style = MaterialTheme.typography.titleLarge)
                }
            }
        }

        // Offline Verification Card
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                    Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = VerifiedEmerald)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("100% Offline · Zero AI Architecture", style = MaterialTheme.typography.titleMedium, color = VerifiedEmerald)
                        Text("No AI APIs, no internet permission, no external servers. Saves strictly inside local device storage.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Audio & Motion
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("AUDIO & ACCESSIBILITY", style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
                    SettingSwitchRow("Synthesized Sound FX", "Tones for clues, links & contradictions", state.settings.soundEnabled, onSoundToggle, "toggle_sound")
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("SFX Volume", style = MaterialTheme.typography.bodyMedium)
                            Text("${(state.settings.soundVolume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        }
                        Slider(
                            value = state.settings.soundVolume,
                            onValueChange = onVolumeChange,
                            enabled = state.settings.soundEnabled,
                            modifier = Modifier.testTag("volume_slider"),
                        )
                    }
                    SettingSwitchRow("Reduced Motion", "Disable ambient parallax drift & particles", state.settings.reducedMotion, onReducedMotionToggle, "toggle_reduced_motion")
                    SettingSwitchRow("Haptic Feedback", "Subtle touch feedback on actions", state.settings.hapticsEnabled, onHapticsToggle, "toggle_haptics")
                }
            }
        }

        // Graphics Quality
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ANDROID GRAPHICS QUALITY", style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
                    GraphicsQuality.entries.forEach { q ->
                        val picked = state.settings.graphicsQuality == q
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (picked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(if (picked) 1.5.dp else 1.dp, if (picked) ElectricBlue else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onGraphicsQualityChange(q) }
                                .testTag("graphics_${q.name}"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(12.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(q.label, style = MaterialTheme.typography.titleMedium)
                                    Text(q.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (picked) Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = ElectricBlue)
                            }
                        }
                    }
                }
            }
        }

        // Help & Data Reset
        item {
            Button(
                onClick = onOpenTutorial,
                modifier = Modifier.fillMaxWidth().testTag("settings_tutorial_button"),
            ) {
                Text("Open Field Manual Tutorial")
            }
        }

        item {
            Button(
                onClick = onRequestReset,
                colors = ButtonDefaults.buttonColors(containerColor = ContradictionCrimson),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("settings_reset_button"),
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Reset All Local Progress")
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(tag))
    }
}

@Composable
fun TutorialScreen(
    onBack: () -> Unit,
    onMarkComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("tutorial_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("INVESTIGATOR FIELD MANUAL", style = MaterialTheme.typography.labelSmall, color = InvestigationAmber)
                    Text("How to Solve Cases", style = MaterialTheme.typography.titleLarge)
                }
            }
        }

        items(CaseVault.tutorialSteps, key = { it.number }) { step ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TacticalBadge(label = "STEP 0${step.number}", accent = ElectricBlue)
                    Text(step.title, style = MaterialTheme.typography.titleLarge)
                    Text(step.subtitle, style = MaterialTheme.typography.labelMedium, color = InvestigationAmber)
                    Text(step.details, style = MaterialTheme.typography.bodyMedium)
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(step.tip, style = MaterialTheme.typography.labelSmall, color = ElectricBlue, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }

        item {
            Button(
                onClick = onMarkComplete,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("tutorial_complete_button"),
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Mark Training Complete")
            }
        }
    }
}
