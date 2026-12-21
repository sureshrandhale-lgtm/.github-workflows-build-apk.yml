package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.model.CrimeSceneHotspot
import com.example.game.model.GraphicsQuality
import com.example.game.model.SceneBackdrop
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.InvestigationAmber
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.VerifiedEmerald
import kotlin.math.roundToInt
import kotlin.math.sin

fun SceneBackdrop.drawableRes(): Int = when (this) {
    SceneBackdrop.HQ_MAIN -> R.drawable.img_hq_main
    SceneBackdrop.MUSEUM -> R.drawable.img_scene_museum
    SceneBackdrop.MANSION -> R.drawable.img_scene_mansion
    SceneBackdrop.INTERROGATION -> R.drawable.img_scene_interrogation
}

@Composable
fun ParallaxDepthScene(
    backdrop: SceneBackdrop,
    contentDescription: String,
    graphicsQuality: GraphicsQuality,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    hotspots: List<CrimeSceneHotspot> = emptyList(),
    discoveredEvidenceIds: Set<String> = emptySet(),
    onHotspotClick: ((CrimeSceneHotspot) -> Unit)? = null,
    overlayContent: @Composable () -> Unit = {},
) {
    val enableMotion = !reducedMotion && graphicsQuality != GraphicsQuality.LOW_MEMORY
    val enableDust = !reducedMotion && graphicsQuality == GraphicsQuality.HIGH

    var panX by remember(backdrop) { mutableFloatStateOf(0f) }
    var panY by remember(backdrop) { mutableFloatStateOf(0f) }

    val driftPhase: Float
    val pulseScale: Float
    if (enableMotion) {
        val infinite = rememberInfiniteTransition(label = "scene_depth")
        val p by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 6.28318f,
            animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
            label = "drift_phase",
        )
        val pulse by infinite.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.18f,
            animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Reverse),
            label = "pulse_ring",
        )
        driftPhase = p
        pulseScale = pulse
    } else {
        driftPhase = 0f
        pulseScale = 1f
    }

    val autoOffsetX = if (enableMotion) sin(driftPhase) * 10f else 0f
    val autoOffsetY = if (enableMotion) sin(driftPhase * 0.7f) * 5f else 0f
    val effectiveX = (panX + autoOffsetX).coerceIn(-36f, 36f)
    val effectiveY = (panY + autoOffsetY).coerceIn(-20f, 20f)

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MidnightAbyss)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
            .pointerInput(enableMotion) {
                if (enableMotion) {
                    detectDragGestures(
                        onDragEnd = {
                            panX *= 0.65f
                            panY *= 0.65f
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            panX = (panX + dragAmount.x * 0.16f).coerceIn(-28f, 28f)
                            panY = (panY + dragAmount.y * 0.12f).coerceIn(-16f, 16f)
                        },
                    )
                }
            }
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()

        // Layer 1: Background photorealistic render with deep parallax
        Image(
            painter = painterResource(id = backdrop.drawableRes()),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = if (enableMotion) 1.09f else 1.01f
                    scaleY = if (enableMotion) 1.09f else 1.01f
                    translationX = effectiveX * 0.65f
                    translationY = effectiveY * 0.65f
                },
        )

        // Layer 2: Volumetric midnight vignette + amber lamp / electric blue rim light
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MidnightAbyss.copy(alpha = 0.30f),
                        Color.Transparent,
                        MidnightAbyss.copy(alpha = 0.72f),
                    )
                )
            )
            if (graphicsQuality != GraphicsQuality.LOW_MEMORY) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(InvestigationAmber.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.45f + effectiveX * 1.1f, size.height * 0.42f + effectiveY * 0.9f),
                        radius = size.maxDimension * 0.45f,
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ElectricBlue.copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(size.width * 0.80f - effectiveX * 1.0f, size.height * 0.25f),
                        radius = size.maxDimension * 0.38f,
                    )
                )
            }
            if (enableDust) {
                val particleSeeds = listOf(0.14f, 0.29f, 0.43f, 0.56f, 0.68f, 0.79f, 0.88f, 0.35f)
                particleSeeds.forEachIndexed { idx, seed ->
                    val px = ((seed * size.width) + effectiveX * 1.5f + sin(driftPhase + idx) * 18f)
                        .coerceIn(0f, size.width)
                    val py = (((seed * 1.37f + idx * 0.19f + driftPhase / 12f) % 1f) * size.height)
                    drawCircle(
                        color = if (idx % 2 == 0) InvestigationAmber.copy(alpha = 0.35f) else ElectricBlue.copy(alpha = 0.30f),
                        radius = if (idx % 3 == 0) 2.6f else 1.8f,
                        center = Offset(px, py),
                    )
                }
            }
        }

        // Layer 3: Interactive 48dp+ Hotspot Markers
        if (onHotspotClick != null) {
            hotspots.forEach { hotspot ->
                val found = hotspot.evidenceId in discoveredEvidenceIds
                val pinColor = if (found) VerifiedEmerald else InvestigationAmber
                val xPx = (hotspot.xFraction * widthPx + effectiveX * 1.15f).roundToInt()
                val yPx = (hotspot.yFraction * heightPx + effectiveY * 1.0f).roundToInt()

                val xOffsetPx = with(androidx.compose.ui.platform.LocalDensity.current) { 64.dp.roundToPx() }
                val yOffsetPx = with(androidx.compose.ui.platform.LocalDensity.current) { 28.dp.roundToPx() }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .offset { IntOffset(xPx - xOffsetPx, yPx - yOffsetPx) }
                        .widthIn(min = 128.dp)
                        .clickable { onHotspotClick(hotspot) }
                        .testTag("hotspot_${hotspot.id}")
                        .padding(4.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(48.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .graphicsLayer {
                                    scaleX = if (found) 1f else pulseScale
                                    scaleY = if (found) 1f else pulseScale
                                }
                                .clip(CircleShape)
                                .border(2.dp, pinColor.copy(alpha = if (found) 0.5f else 0.9f), CircleShape)
                        )
                        Surface(
                            shape = CircleShape,
                            color = MidnightAbyss.copy(alpha = 0.88f),
                            modifier = Modifier
                                .size(30.dp)
                                .border(1.5.dp, pinColor, CircleShape),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (found) Icons.Rounded.CheckCircle else Icons.Rounded.Search,
                                    contentDescription = hotspot.label,
                                    tint = pinColor,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Surface(
                        color = MidnightAbyss.copy(alpha = 0.86f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.border(0.75.dp, pinColor.copy(alpha = 0.55f), RoundedCornerShape(8.dp)),
                    ) {
                        Text(
                            text = hotspot.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        }

        // Layer 4: Foreground HUD content slot
        overlayContent()
    }
}
