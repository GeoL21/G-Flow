/*
 * G-Flow — Software desarrollado por GeoL, basado en el trabajo de Darwin (Elegant).
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.components.sliders

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.motion.Motion
import com.metrolist.shared.ui.motion.frecuenciaAlta
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

private const val WAVE_PERIOD_S = 2.1f
private const val THUMB_DRAG_SCALE = 1.35f
private val WAVE_AMPLITUDE = 5.dp
private val WAVE_LENGTH = 53.dp
private val STROKE = 6.dp
private val GAP_AFTER_THUMB = 14.dp
private val GAP_BEFORE_THUMB = 8.dp
private val THUMB_WIDTH = 6.dp
private val THUMB_HEIGHT = 24.dp
private val BAR_HEIGHT = 36.dp
private const val PENDING_SEEK_MS = 800L

/** Marca vertical sobre la barra (inicio y final de la repetición A-B). */
@Immutable
data class SeekBarMark(
    val fraction: Float,
    val color: Color,
)

/**
 * Barra de avance del reproductor. Con [wavy] lo reproducido es una onda senoidal que se desplaza y
 * se aplana con Smooth al pausar; sin ella es una recta. [progress], la fase y la amplitud se leen
 * solo al dibujar, así que nada de esto recompone la pantalla.
 */
@Composable
fun OndaSeekBar(
    progress: () -> Float,
    isPlaying: Boolean,
    color: Color,
    trackColor: Color,
    onSeek: (Float) -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    wavy: Boolean = true,
    enabled: Boolean = true,
    isVisible: Boolean = true,
    marks: List<SeekBarMark> = emptyList(),
) {
    val density = LocalDensity.current
    val pad = with(density) { (THUMB_WIDTH * THUMB_DRAG_SCALE / 2).toPx() }
    val latestOnSeek by rememberUpdatedState(onSeek)
    val latestProgress by rememberUpdatedState(progress)

    val dragFraction = remember { mutableStateOf<Float?>(null) }
    // Tras soltar se muestra la posición elegida hasta que la canción la alcanza (evita un salto atrás).
    val pendingFraction = remember { mutableStateOf<Float?>(null) }
    LaunchedEffect(pendingFraction.value) {
        if (pendingFraction.value != null) {
            delay(PENDING_SEEK_MS)
            pendingFraction.value = null
        }
    }

    fun shown(): Float {
        val current = latestProgress().coerceIn(0f, 1f)
        return dragFraction.value ?: pendingFraction.value?.takeIf { abs(it - current) > 0.01f } ?: current
    }
    // Para TalkBack basta con cambios de 1 %.
    val announced by remember { derivedStateOf { (shown() * 100f).roundToInt() / 100f } }

    val amplitude = remember { Animatable(if (isPlaying && wavy) 1f else 0f) }
    LaunchedEffect(isPlaying, wavy) {
        amplitude.animateTo(if (isPlaying && wavy && !Motion.reduced) 1f else 0f, Motion.smooth(Motion.THRESHOLD_SCALE_ALPHA))
    }
    val dragging by remember { derivedStateOf { dragFraction.value != null } }
    val thumbScale = remember { Animatable(1f) }
    LaunchedEffect(dragging) {
        thumbScale.animateTo(if (dragging) THUMB_DRAG_SCALE else 1f, Motion.interactive(Motion.THRESHOLD_SCALE_ALPHA))
    }

    // La onda solo avanza mientras suena y se ve: si no, no se piden cuadros y la pantalla baja de Hz.
    val phase = remember { mutableFloatStateOf(0f) }
    val moving = isPlaying && wavy && isVisible
    LaunchedEffect(moving) {
        if (!moving || Motion.reduced) return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (last != 0L) {
                    val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.1f)
                    phase.floatValue = (phase.floatValue + dt / WAVE_PERIOD_S) % 1f
                }
                last = now
            }
        }
    }

    fun fractionAt(
        x: Float,
        width: Int,
    ): Float = ((x - pad) / (width - 2 * pad).coerceAtLeast(1f)).coerceIn(0f, 1f)

    Spacer(
        modifier =
            modifier
                .fillMaxWidth()
                .height(BAR_HEIGHT)
                .semantics {
                    contentDescription = description
                    progressBarRangeInfo = ProgressBarRangeInfo(announced, 0f..1f)
                    if (enabled) {
                        setProgress { target ->
                            latestOnSeek(target.coerceIn(0f, 1f))
                            true
                        }
                    }
                }.then(
                    if (!enabled) {
                        Modifier
                    } else {
                        Modifier
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val f = fractionAt(offset.x, size.width)
                                    pendingFraction.value = f
                                    latestOnSeek(f)
                                }
                            }.pointerInput(Unit) {
                                val finish = {
                                    pendingFraction.value = dragFraction.value
                                    dragFraction.value = null
                                }
                                detectHorizontalDragGestures(
                                    onDragStart = { offset -> dragFraction.value = fractionAt(offset.x, size.width) },
                                    onHorizontalDrag = { change, _ ->
                                        change.consume()
                                        val f = fractionAt(change.position.x, size.width)
                                        dragFraction.value = f
                                        latestOnSeek(f)
                                    },
                                    onDragEnd = finish,
                                    onDragCancel = finish,
                                )
                            }
                    },
                )
                // Mientras la onda se mueve esta capa se redibuja y pide 120 Hz; quieta, no pide nada.
                .then(if (moving) Modifier.frecuenciaAlta() else Modifier)
                .graphicsLayer()
                .drawWithCache {
                    val path = Path()
                    val stroke = STROKE.toPx()
                    val amp = WAVE_AMPLITUDE.toPx()
                    val lambda = WAVE_LENGTH.toPx()
                    val edgeLength = 16.dp.toPx()
                    val gapAfter = GAP_AFTER_THUMB.toPx()
                    val gapBefore = GAP_BEFORE_THUMB.toPx()
                    val thumbW = THUMB_WIDTH.toPx()
                    val thumbH = THUMB_HEIGHT.toPx()
                    val markW = 2.dp.toPx()
                    val markH = 14.dp.toPx()
                    val lineStyle = Stroke(width = stroke, cap = StrokeCap.Round)
                    val cy = size.height / 2f
                    val start = pad
                    val end = size.width - pad
                    val lineStart = start + stroke / 2f
                    val step = 1.dp.toPx()
                    val twoPi = 2f * PI.toFloat()
                    onDrawBehind {
                        val thumbX = start + shown() * (end - start)
                        val a = amp * amplitude.value

                        // Parte reproducida: onda, o recta cuando la amplitud es 0.
                        val activeEnd = thumbX - gapBefore
                        if (activeEnd > lineStart) {
                            if (a == 0f) {
                                drawLine(color, Offset(lineStart, cy), Offset(activeEnd, cy), strokeWidth = stroke, cap = StrokeCap.Round)
                            } else {
                                val shift = phase.floatValue * twoPi
                                path.rewind()
                                var x = lineStart
                                path.moveTo(x, cy)
                                while (x < activeEnd) {
                                    x = minOf(x + step, activeEnd)
                                    // La onda nace y muere en cero en los extremos para no cortar en seco.
                                    val edge = minOf((x - lineStart) / edgeLength, (activeEnd - x) / edgeLength, 1f).coerceAtLeast(0f)
                                    path.lineTo(x, cy + a * edge * sin(twoPi * (x - lineStart) / lambda - shift))
                                }
                                drawPath(path, color, style = lineStyle)
                            }
                        }

                        val restStart = thumbX + gapAfter
                        val restEnd = end - stroke / 2f
                        if (restEnd > restStart) {
                            drawLine(trackColor, Offset(restStart, cy), Offset(restEnd, cy), strokeWidth = stroke, cap = StrokeCap.Round)
                        }
                        for (mark in marks) {
                            drawRoundRect(
                                color = mark.color,
                                topLeft = Offset(start + mark.fraction * (end - start) - markW / 2f, cy - markH / 2f),
                                size = Size(markW, markH),
                                cornerRadius = CornerRadius(markW / 2f),
                            )
                        }

                        // Indicador: barrita vertical redondeada que crece al arrastrar.
                        val w = thumbW
                        val h = thumbH * thumbScale.value
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(thumbX - w / 2f, cy - h / 2f),
                            size = Size(w, h),
                            cornerRadius = CornerRadius(w / 2f),
                        )
                    }
                },
    )
}
