/*
 * Copyright (C) 2026 ReChord / BitChord / Mochy Music / Auris Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.player.rechord

import com.metrolist.shared.ui.motion.frecuenciaAlta
import androidx.compose.ui.graphics.CompositingStrategy
import com.metrolist.shared.ui.motion.Motion
import kotlin.math.pow
import kotlin.math.abs
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import com.metrolist.shared.ui.components.images.AsyncImage
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.sqrt
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Renders the ReChord-inspired spinning vinyl disc positioned top-left (bleeding
 * gracefully off the left edge just like a classic hi-fi turntable) plus the
 * articulated brushed-silver metallic tonearm anchored top-right.
 */
private const val VINYL_SPRING_K = 157.91f // Smooth: (2π / 0.5 s)²
private const val VINYL_SPRING_C = 25.13f // 2·√K: amortiguación crítica
private const val VINYL_MAX_FLING = 1800f // grados/s

private fun angleAround(point: Offset, center: Offset): Float =
    Math.toDegrees(atan2((point.y - center.y).toDouble(), (point.x - center.x).toDouble())).toFloat()

@Composable
fun ReChordVinylTurntable(
    artworkUrl: Any?,
    isPlaying: Boolean,
    isPictureDisc: Boolean,
    finish: VinylDiscFinish,
    modifier: Modifier = Modifier,
    artworkColor: Color = Color.Unspecified,
    studioConfig: VinylStudioConfig = VinylStudioConfig(),
    progress: () -> Float = { 0f },
    isVisible: Boolean = true,
    onScrub: ((Float) -> Unit)? = null,
) {
    val discColors = remember(finish, artworkColor) { finish.colorsFor(artworkColor) }
    // G-Flow (Fase 2): el disco tiene velocidad propia (grados/s). Al reproducir acelera con un
    // resorte Smooth hasta las RPM de Vinyl Studio; al pausar frena con inercia (0.998 por ms);
    // al soltar un scratch conserva la velocidad del dedo y vuelve sola a su giro.
    var rotationDegrees by remember { mutableFloatStateOf(0f) }
    // Si el reproductor no se ve, el disco se detiene y no se piden cuadros.
    val targetSpeed = if (isPlaying && isVisible) studioConfig.rpm.degreesPerSecond else 0f
    val latestTargetSpeed by rememberUpdatedState(targetSpeed)
    var spinSpeed by remember { mutableFloatStateOf(targetSpeed) }
    var spinAccel by remember { mutableFloatStateOf(0f) }
    var scratching by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            // Sin giro ni gesto no se piden cuadros: la pantalla puede bajar de Hz en reposo.
            snapshotFlow { scratching || spinSpeed != 0f || latestTargetSpeed != 0f }.first { it }
            var lastNanos = 0L
            while (scratching || spinSpeed != 0f || latestTargetSpeed != 0f) {
                withFrameNanos { now ->
                    if (lastNanos != 0L && !scratching) {
                        val dt = ((now - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                        val target = latestTargetSpeed
                        if (Motion.reduced) {
                            spinSpeed = target
                            spinAccel = 0f
                        } else if (target != 0f) {
                            // Resorte Smooth (crítico, respuesta 0.5 s) hacia la velocidad de giro.
                            spinAccel += (VINYL_SPRING_K * (target - spinSpeed) - VINYL_SPRING_C * spinAccel) * dt
                            spinSpeed += spinAccel * dt
                            if (abs(target - spinSpeed) < 0.5f && abs(spinAccel) < 0.5f) {
                                spinSpeed = target
                                spinAccel = 0f
                            }
                        } else {
                            // Inercia: v · 0.998^(ms)
                            spinAccel = 0f
                            spinSpeed *= Motion.DECELERATION_RATE.pow(dt * 1000f)
                            if (abs(spinSpeed) < 2f) spinSpeed = 0f
                        }
                        rotationDegrees = (rotationDegrees + spinSpeed * dt) % 360f
                    }
                    lastNanos = now
                }
            }
        }
    }

    val discScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.985f,
        animationSpec = Motion.smooth(Motion.THRESHOLD_SCALE_ALPHA),
        label = "discScale",
    )

    val density = LocalDensity.current

    val latestProgress by rememberUpdatedState(progress)
    val latestOnScrub by rememberUpdatedState(onScrub)
    // Centro del disco para el gesto; se guarda sin estado para no recomponer al medir.
    val discCenterRef = remember { arrayOf(Offset.Zero) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (onScrub != null) {
                    Modifier.pointerInput(Unit) {
                        var dragProgress = latestProgress()
                        var lastAngle = 0f
                        var lastTime = 0L
                        var velocity = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                dragProgress = latestProgress()
                                scratching = true
                                spinAccel = 0f
                                lastAngle = angleAround(offset, discCenterRef[0])
                                lastTime = 0L
                                velocity = 0f
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                // La búsqueda en la canción sigue igual que en Elegant.
                                val delta = dragAmount / size.width.coerceAtLeast(1) * 0.45f
                                dragProgress = (dragProgress + delta).coerceIn(0f, 1f)
                                latestOnScrub?.invoke(dragProgress)
                                // El disco sigue al dedo 1:1 por ángulo alrededor de su centro.
                                val angle = angleAround(change.position, discCenterRef[0])
                                var step = angle - lastAngle
                                if (step > 180f) step -= 360f
                                if (step < -180f) step += 360f
                                lastAngle = angle
                                rotationDegrees = (rotationDegrees + step) % 360f
                                val t = change.uptimeMillis
                                if (lastTime != 0L && t > lastTime) {
                                    val instant = step / ((t - lastTime) / 1000f)
                                    velocity = velocity * 0.6f + instant * 0.4f
                                }
                                lastTime = t
                            },
                            onDragEnd = {
                                spinSpeed = velocity.coerceIn(-VINYL_MAX_FLING, VINYL_MAX_FLING)
                                spinAccel = 0f
                                scratching = false
                            },
                            onDragCancel = {
                                scratching = false
                            },
                        )
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        // G-Flow: el disco ocupa casi todo el alto libre y se sale un 27 % por la izquierda.
        val discDiameterPx = minOf(widthPx * 1.20f, heightPx * 0.94f)
        val discRadiusPx = discDiameterPx / 2f
        val discCenterX = discRadiusPx - discDiameterPx * 0.27f
        val discCenterY = discRadiusPx + minOf(with(density) { 12.dp.toPx() }, heightPx - discDiameterPx)
        discCenterRef[0] = Offset(discCenterX, discCenterY)

        val pivot = with(density) { Offset(widthPx - 41.dp.toPx(), 44.dp.toPx()) }
        val arm = remember(pivot, discDiameterPx, discCenterX, discCenterY) {
            TonearmGeometry(pivot, Offset(discCenterX, discCenterY), discDiameterPx)
        }
        // La aguja va del borde hacia el centro con la canción y sale del disco en pausa. El avance
        // se redondea a 0.5 % para que el resorte descanse entre un paso y otro.
        val stylusRadius by remember(isPlaying) {
            derivedStateOf {
                if (isPlaying) {
                    STYLUS_START - STYLUS_TRAVEL * (latestProgress().coerceIn(0f, 1f) * 200f).roundToInt() / 200f
                } else {
                    STYLUS_PARKED
                }
            }
        }
        val stylus = animateFloatAsState(
            targetValue = stylusRadius,
            animationSpec = Motion.smooth(STYLUS_THRESHOLD),
            visibilityThreshold = STYLUS_THRESHOLD,
            label = "aguja",
        )

        val discSizeDp = with(density) { discDiameterPx.toDp() }
        val labelFactor = if (isPictureDisc) 0.96f else studioConfig.labelScale.coerceIn(0.38f, 0.72f)
        val centerLabelDiameterDp = with(density) { (discDiameterPx * labelFactor).toDp() }

        // Spinning Vinyl Container
        Box(
            modifier = Modifier
                // El disco es más ancho que la pantalla: sin esto se encoge hasta caber.
                .wrapContentSize(Alignment.TopStart, unbounded = true)
                .offset {
                    IntOffset(
                        x = (discCenterX - discRadiusPx).roundToInt(),
                        y = (discCenterY - discRadiusPx).roundToInt(),
                    )
                }
                .size(discSizeDp)
                .graphicsLayer {
                    scaleX = discScale
                    scaleY = discScale
                },
            contentAlignment = Alignment.Center,
        ) {
            // G-Flow (120 Hz): las capas del disco solo se giran y no se vuelven a dibujar, así que no
            // piden frecuencia. Este punto invisible se redibuja cada cuadro mientras el disco gira y
            // pide 120 Hz; cuando el disco se detiene deja de dibujarse y la pantalla puede bajar.
            Canvas(Modifier.size(1.dp).frecuenciaAlta().graphicsLayer()) {
                if (rotationDegrees < 0f) drawRect(Color.Transparent)
            }
            // Drop shadow halo beneath record
            Canvas(modifier = Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
                val r = size.minDimension / 2f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.65f),
                            Color.Black.copy(alpha = 0.25f),
                            Color.Transparent,
                        ),
                        center = center + Offset(6f, 12f),
                        radius = r * 1.03f,
                    ),
                    radius = r * 1.03f,
                    center = center + Offset(6f, 12f),
                )
            }

            if (isPictureDisc) {
                // Edge-to-edge rotating picture disc
                Box(
                    modifier = Modifier
                        .size(centerLabelDiameterDp)
                        .graphicsLayer {
                            rotationZ = rotationDegrees
                            // G-Flow (120 Hz): se pinta una vez en su propia capa y cada cuadro solo se gira.
                            compositingStrategy = CompositingStrategy.Offscreen
                        }
                        .clip(CircleShape)
                        .background(Color(0xFF141416)),
                ) {
                    AsyncImage(
                        url = artworkUrl as? String,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                // Translucent vinyl grooves + specular sheen layered over picture disc
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationZ = rotationDegrees
                            // G-Flow (120 Hz): se pinta una vez en su propia capa y cada cuadro solo se gira.
                            compositingStrategy = CompositingStrategy.Offscreen
                        },
                ) {
                    drawPictureDiscGrooves()
                }
                // Stationary top-down anisotropic light sheen so lighting feels physically real
                Canvas(modifier = Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
                    drawSpecularSheen(highlightColor = Color.White.copy(alpha = 0.20f))
                    drawCenterSpindle(outerColor = Color.White.copy(alpha = 0.22f))
                }
            } else {
                // Classic metallic/obsidian vinyl disc with rotating grooves
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationZ = rotationDegrees
                            // G-Flow (120 Hz): se pinta una vez en su propia capa y cada cuadro solo se gira.
                            compositingStrategy = CompositingStrategy.Offscreen
                        },
                ) {
                    drawClassicVinylSurface(discColors)
                }
                // Stationary anisotropic specular light sweep across the grooves
                Canvas(modifier = Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
                    drawSpecularSheen(highlightColor = discColors.highlightColor.copy(alpha = 0.42f))
                }
                // Rotating center artwork label
                Box(
                    modifier = Modifier
                        .size(centerLabelDiameterDp)
                        .shadow(elevation = 6.dp, shape = CircleShape)
                        .graphicsLayer {
                            rotationZ = rotationDegrees
                            // G-Flow (120 Hz): se pinta una vez en su propia capa y cada cuadro solo se gira.
                            compositingStrategy = CompositingStrategy.Offscreen
                        }
                        .clip(CircleShape)
                        .background(Color(0xFF111113)),
                ) {
                    AsyncImage(
                        url = artworkUrl as? String,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                // Label ring & spindle pin
                Canvas(modifier = Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
                    val labelRadius = size.minDimension * 0.28f
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.45f),
                        radius = labelRadius,
                        style = Stroke(width = 2.5f),
                    )
                    drawCenterSpindle(outerColor = Color.Black.copy(alpha = 0.35f))
                }
            }
        }

        // Brazo: la base queda quieta y el tubo es una capa que solo se gira.
        Canvas(modifier = Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
            drawTonearmBase(pivot)
        }
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    transformOrigin = TransformOrigin(pivot.x / size.width, pivot.y / size.height)
                    rotationZ = arm.rotationFor(stylus.value * discDiameterPx)
                    compositingStrategy = CompositingStrategy.Offscreen
                },
        ) {
            drawTonearm(pivot, arm.tubeLength)
        }
    }
}

private const val STYLUS_START = 0.44f // radio de la aguja al empezar, en diámetros del disco
private const val STYLUS_TRAVEL = 0.12f
private const val STYLUS_PARKED = 0.535f
private const val STYLUS_THRESHOLD = 0.0005f

// Punta de la cápsula respecto al final del tubo, tal como la dibuja drawTonearm.
private const val HEADSHELL_X = -42.5f
private const val HEADSHELL_Y = 50.7f
private const val TUBE_NECK = 0.94f

/** Largo del brazo y giro que lleva la aguja a una distancia dada del centro del disco. */
private class TonearmGeometry(
    pivot: Offset,
    discCenter: Offset,
    discDiameter: Float,
) {
    private val centerDistance = (discCenter - pivot).getDistance()
    private val reach = (centerDistance - discDiameter * 0.24f).coerceAtLeast(HEADSHELL_Y * 2f)
    private val drop = sqrt(reach * reach - HEADSHELL_X * HEADSHELL_X)
    private val centerAngle = atan2(discCenter.y - pivot.y, discCenter.x - pivot.x)
    private val restAngle = atan2(drop, HEADSHELL_X)
    val tubeLength = (drop - HEADSHELL_Y) / TUBE_NECK

    fun rotationFor(stylusRadius: Float): Float {
        val cosine =
            (centerDistance * centerDistance + reach * reach - stylusRadius * stylusRadius) / (2f * centerDistance * reach)
        val opening = acos(cosine.coerceIn(-1f, 1f))
        return (centerAngle - opening - restAngle) * 180f / PI.toFloat()
    }
}

private fun DrawScope.drawClassicVinylSurface(finish: VinylDiscColors) {
    val radius = size.minDimension / 2f
    // Outer metallic rim + vinyl base
    drawCircle(
        brush = Brush.radialGradient(
            0.0f to finish.grooveTint,
            0.54f to finish.grooveTint,
            0.56f to finish.baseColor,
            0.84f to finish.baseColor.copy(alpha = 0.92f),
            0.96f to finish.grooveTint.copy(alpha = 0.95f),
            1.0f to finish.highlightColor.copy(alpha = 0.55f),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )

    // Micro-grooves from label edge to outer rim
    val innerR = radius * 0.575f
    val outerR = radius * 0.965f
    val grooveCount = 56
    for (i in 0 until grooveCount) {
        val t = i.toFloat() / grooveCount
        val r = innerR + (outerR - innerR) * t
        // Subtle track-break gaps every ~12 grooves for authentic LP look
        val isTrackGap = i == 14 || i == 29 || i == 43
        drawCircle(
            color = if (isTrackGap) {
                Color.Black.copy(alpha = 0.48f)
            } else if (i % 2 == 0) {
                Color.Black.copy(alpha = 0.24f)
            } else {
                finish.highlightColor.copy(alpha = 0.14f)
            },
            radius = r,
            center = center,
            style = Stroke(width = if (isTrackGap) 3.4f else 1.25f),
        )
    }

    // Fine outer bevel edge
    drawCircle(
        color = Color.White.copy(alpha = 0.28f),
        radius = radius * 0.985f,
        center = center,
        style = Stroke(width = 1.6f),
    )
}

private fun DrawScope.drawPictureDiscGrooves() {
    val radius = size.minDimension / 2f
    val innerR = radius * 0.22f
    val outerR = radius * 0.965f
    val grooveCount = 46
    for (i in 0 until grooveCount) {
        val t = i.toFloat() / grooveCount
        val r = innerR + (outerR - innerR) * t
        val isTrackGap = i == 15 || i == 31
        drawCircle(
            color = if (isTrackGap) {
                Color.Black.copy(alpha = 0.32f)
            } else if (i % 2 == 0) {
                Color.Black.copy(alpha = 0.11f)
            } else {
                Color.White.copy(alpha = 0.08f)
            },
            radius = r,
            center = center,
            style = Stroke(width = if (isTrackGap) 2.2f else 0.9f),
        )
    }
    // Clean dark edge ring
    drawCircle(
        color = Color.White.copy(alpha = 0.24f),
        radius = radius * 0.975f,
        center = center,
        style = Stroke(width = 2.0f),
    )
}

private fun DrawScope.drawSpecularSheen(highlightColor: Color) {
    val radius = size.minDimension / 2f
    drawCircle(
        brush = Brush.sweepGradient(
            0.0f to Color.Transparent,
            0.08f to highlightColor,
            0.16f to Color.Transparent,
            0.44f to Color.Transparent,
            0.54f to highlightColor.copy(alpha = highlightColor.alpha * 0.85f),
            0.64f to Color.Transparent,
            0.84f to Color.Transparent,
            0.91f to highlightColor.copy(alpha = highlightColor.alpha * 0.5f),
            1.0f to Color.Transparent,
            center = center,
        ),
        radius = radius * 0.97f,
        center = center,
    )
}

private fun DrawScope.drawCenterSpindle(outerColor: Color) {
    drawCircle(color = outerColor, radius = 14f, center = center)
    drawCircle(color = Color(0xFFD8D8DC), radius = 6.5f, center = center)
    drawCircle(color = Color(0xFF424248), radius = 2.5f, center = center)
}

private fun DrawScope.drawTonearmBase(pivot: Offset) {
    // Base mounting plinth (stationary dark rounded housing)
    drawRoundRect(
        color = Color(0xFF14151A).copy(alpha = 0.92f),
        topLeft = Offset(pivot.x - 36f, pivot.y - 44f),
        size = Size(72f, 118f),
        cornerRadius = CornerRadius(36f, 36f),
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.12f),
        topLeft = Offset(pivot.x - 36f, pivot.y - 44f),
        size = Size(72f, 118f),
        cornerRadius = CornerRadius(36f, 36f),
        style = Stroke(width = 1.5f),
    )

    // Small tonearm lock lever nub on right side of plinth
    drawLine(
        color = Color(0xFFC8CCD2),
        start = Offset(pivot.x + 12f, pivot.y + 42f),
        end = Offset(pivot.x + 32f, pivot.y + 52f),
        strokeWidth = 3f,
        cap = StrokeCap.Round,
    )
    drawCircle(
        color = Color(0xFFE6E9EE),
        radius = 4.5f,
        center = Offset(pivot.x + 32f, pivot.y + 52f),
    )

}

/** Brazo colgando recto desde [pivot]; quien lo llama gira la capa. */
private fun DrawScope.drawTonearm(
    pivot: Offset,
    armLength: Float,
) {
    // Soft shadow cast below arm
    val armEnd = Offset(pivot.x - armLength * 0.04f, pivot.y + armLength)
    drawLine(
        color = Color.Black.copy(alpha = 0.42f),
        start = pivot + Offset(6f, 10f),
        end = armEnd + Offset(8f, 14f),
        strokeWidth = 10f,
        cap = StrokeCap.Round,
    )

    // Counterweight cylinder behind pivot
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFF8A8E96), Color(0xFFE8ECF2), Color(0xFF6B6F76)),
            startX = pivot.x - 16f,
            endX = pivot.x + 16f,
        ),
        topLeft = Offset(pivot.x - 16f, pivot.y - 68f),
        size = Size(32f, 36f),
        cornerRadius = CornerRadius(6f, 6f),
    )

    // Brushed metallic arm tube with realistic gentle bend toward headshell
    val armPath = Path().apply {
        moveTo(pivot.x, pivot.y - 34f)
        lineTo(pivot.x, pivot.y + armLength * 0.78f)
        quadraticTo(
            pivot.x,
            pivot.y + armLength * 0.87f,
            pivot.x - 24f,
            pivot.y + armLength * 0.94f,
        )
    }
    // Tube outer edge shadow
    drawPath(
        path = armPath,
        color = Color(0xFF565A62),
        style = Stroke(width = 11f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    // Tube silver core highlight
    drawPath(
        path = armPath,
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFB4B9C2), Color(0xFFF4F6F9), Color(0xFF8D929A)),
        ),
        style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )

    // Collar ring joining tube to headshell
    val neckCenter = Offset(pivot.x - 24f, pivot.y + armLength * 0.94f)
    rotate(degrees = 20f, pivot = neckCenter) {
        // Black metallic headshell
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF282A30), Color(0xFF101114)),
                startY = neckCenter.y,
                endY = neckCenter.y + 62f,
            ),
            topLeft = Offset(neckCenter.x - 14f, neckCenter.y - 2f),
            size = Size(28f, 56f),
            cornerRadius = CornerRadius(6f, 6f),
        )
        // White stylus mounting screws
        drawCircle(
            color = Color(0xFFE0E2E6),
            radius = 2.6f,
            center = Offset(neckCenter.x - 5.5f, neckCenter.y + 18f),
        )
        drawCircle(
            color = Color(0xFFE0E2E6),
            radius = 2.6f,
            center = Offset(neckCenter.x + 5.5f, neckCenter.y + 18f),
        )
        // Curved finger-lift hook
        drawLine(
            color = Color(0xFFD8DCE2),
            start = Offset(neckCenter.x - 14f, neckCenter.y + 38f),
            end = Offset(neckCenter.x - 32f, neckCenter.y + 54f),
            strokeWidth = 3f,
            cap = StrokeCap.Round,
        )
    }

    // Gimbal pivot housing (top cap)
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFE8ECF2), Color(0xFF9EA4AE), Color(0xFF60656E)),
            start = Offset(pivot.x - 22f, pivot.y - 26f),
            end = Offset(pivot.x + 22f, pivot.y + 26f),
        ),
        topLeft = Offset(pivot.x - 22f, pivot.y - 24f),
        size = Size(44f, 48f),
        cornerRadius = CornerRadius(12f, 12f),
    )
    drawCircle(
        color = Color(0xFF3E424A),
        radius = 9f,
        center = pivot,
    )
    drawCircle(
        color = Color(0xFFC8CDD5),
        radius = 4f,
        center = pivot,
    )
}
