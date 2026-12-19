/*
 * Copyright (C) 2026 DarwinSin (Darwin Pinargote Franco) — Elegant
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.player.rechord

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.roundToInt

private val StudioSurface = Color(0xFF0D0E12)
private val StudioCard = Color(0xFF16181F)

@Composable
fun ReChordAudioStudioDialog(
    studioState: ReChordStudioState,
    lookAheadTracks: List<LookAheadTrackStatus>,
    currentProgress: Float,
    accentColor: Color,
    onUpdateState: (ReChordStudioState) -> Unit,
    onDismiss: () -> Unit,
    onOpenEqualizer: () -> Unit = {},
) {
    var selectedTab by remember { mutableIntStateOf(0) }
                    val tabs = listOf("EQ", "DAC", "Vinilo", "Sesión")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .heightIn(max = 640.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(StudioSurface.copy(alpha = 0.97f))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(28.dp)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp, bottom = 12.dp),
            ) {
                // Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "G-Flow · Audio Studio",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Suite audiófila y personalización avanzada",
                        color = Color.White.copy(alpha = 0.58f),
                        fontSize = 12.sp,
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Segmented Tab Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(StudioCard)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    tabs.forEachIndexed { idx, label ->
                        val active = idx == selectedTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) accentColor.copy(alpha = 0.20f) else Color.Transparent)
                                .border(
                                    width = if (active) 1.dp else 0.dp,
                                    color = if (active) accentColor.copy(alpha = 0.55f) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp),
                                )
                                .clickable { selectedTab = idx }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                color = if (active) accentColor else Color.White.copy(alpha = 0.65f),
                                fontSize = 11.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when (selectedTab) {
                        0 -> EqualizerLinkTab(accentColor, onOpenEqualizer)
                        1 -> DacAndBufferTab(studioState, lookAheadTracks, accentColor, onUpdateState)
                        2 -> VinylStudioTab(studioState, accentColor, onUpdateState)
                        else -> SessionAndLoopTab(studioState, currentProgress, accentColor, onUpdateState)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Listo",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/**
 * G-Flow: el EQ de 12 bandas de Elegant era solo de adorno (nunca llegaba al audio). Esta pestaña
 * lleva al ecualizador real de la app, MetroEq, sin tocar nada del sonido.
 */
@Composable
private fun EqualizerLinkTab(
    accent: Color,
    onOpenEqualizer: () -> Unit,
) {
    StudioSectionCard {
        Text("Ecualizador", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "El ecualizador de G-Flow (MetroEq): bandas paramétricas, perfiles AutoEq para tus " +
                "audífonos, preamplificador y perfiles guardados. Los cambios se oyen al instante.",
            color = Color.White.copy(alpha = 0.62f),
            fontSize = 12.sp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(accent)
                .clickable(onClick = onOpenEqualizer)
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text("Abrir ecualizador", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Suppress("unused")
@Composable
private fun EqualizerAndReplayGainTab(
    state: ReChordStudioState,
    accent: Color,
    onUpdate: (ReChordStudioState) -> Unit,
) {
    val eq = state.eq

    // Toggle Card
    StudioSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Ecualizador 12 Bandas", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("32 Hz – 16 kHz · Preamp + Limitador", color = Color.White.copy(alpha = 0.55f), fontSize = 11.5.sp)
            }
            Switch(
                checked = eq.enabled,
                onCheckedChange = { onUpdate(state.copy(eq = eq.copy(enabled = it))) },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = accent),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Presets Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EqualizerPreset.entries.forEach { preset ->
                val selected = eq.activePreset == preset
                StudioChip(
                    label = preset.displayName,
                    selected = selected,
                    accent = accent,
                    onClick = {
                        onUpdate(
                            state.copy(
                                eq = eq.copy(
                                    enabled = true,
                                    activePreset = preset,
                                    bandsDb = preset.bandsDb,
                                    preampDb = preset.preampDb,
                                ),
                            ),
                        )
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Compact 12-band vertical visualizer & tap adjustment
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Equalizer12Frequencies.forEachIndexed { i, freq ->
                val db = eq.bandsDb.getOrElse(i) { 0f }
                val frac = ((db + 12f) / 24f).coerceIn(0.05f, 1f)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable {
                            val next = when {
                                db >= 6f -> -6f
                                else -> db + 3f
                            }
                            val updated = eq.bandsDb.toMutableList().apply { set(i, next) }
                            onUpdate(state.copy(eq = eq.copy(enabled = true, bandsDb = updated)))
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Text(
                        text = "${if (db > 0f) "+" else ""}${db.roundToInt()}",
                        color = accent.copy(alpha = 0.85f),
                        fontSize = 8.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .height(72.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(frac)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (eq.enabled) accent else Color.White.copy(alpha = 0.35f)),
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = freq,
                        color = Color.White.copy(alpha = 0.56f),
                        fontSize = 8.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Preamp slider
        StudioSliderRow(
            label = "Preamp",
            valueText = "${if (eq.preampDb > 0f) "+" else ""}${eq.preampDb.roundToInt()} dB",
            value = (eq.preampDb + 12f) / 24f,
            accent = accent,
            onChange = { onUpdate(state.copy(eq = eq.copy(preampDb = it * 24f - 12f))) },
        )

        // Soft Limiter switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Limitador suave (anti-clipping)",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.5.sp,
                modifier = Modifier.weight(1f).padding(end = 12.dp),
            )
            Switch(
                checked = eq.limiterEnabled,
                onCheckedChange = { onUpdate(state.copy(eq = eq.copy(limiterEnabled = it))) },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = accent),
            )
        }
    }

    // Feature 5: ReplayGain
    StudioSectionCard {
        Text("ReplayGain & Normalización", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(3.dp))
        Text(state.replayGain.mode.description, color = Color.White.copy(alpha = 0.55f), fontSize = 11.5.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ReplayGainMode.entries.forEach { mode ->
                StudioChip(
                    label = mode.shortLabel,
                    selected = state.replayGain.mode == mode,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdate(state.copy(replayGain = state.replayGain.copy(mode = mode))) },
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        StudioSliderRow(
            label = "Ganancia de respaldo",
            valueText = "${if (state.replayGain.fallbackGainDb > 0f) "+" else ""}${state.replayGain.fallbackGainDb.roundToInt()} dB",
            value = (state.replayGain.fallbackGainDb + 12f) / 18f,
            accent = accent,
            onChange = {
                onUpdate(state.copy(replayGain = state.replayGain.copy(fallbackGainDb = it * 18f - 12f)))
            },
        )
    }
}

@Composable
private fun DacAndBufferTab(
    state: ReChordStudioState,
    lookAheadTracks: List<LookAheadTrackStatus>,
    accent: Color,
    onUpdate: (ReChordStudioState) -> Unit,
) {
    // Feature 6: Per-DAC Volume Memory & Safe Cap
    StudioSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Memoria de Volumen por Salida", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("Límite seguro (Safe Cap) según dispositivo", color = Color.White.copy(alpha = 0.55f), fontSize = 11.5.sp)
            }
            Switch(
                checked = state.dac.perDeviceMemoryEnabled,
                onCheckedChange = { onUpdate(state.copy(dac = state.dac.copy(perDeviceMemoryEnabled = it))) },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = accent),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutputDeviceKind.entries.forEach { kind ->
                StudioChip(
                    label = kind.displayName.substringBefore(" "),
                    selected = state.dac.activeKind == kind,
                    accent = accent,
                    onClick = { onUpdate(state.copy(dac = state.dac.copy(activeKind = kind))) },
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        val cap = state.dac.activeSafeCapPercent
        StudioSliderRow(
            label = "Safe Cap · ${state.dac.activeKind.displayName}",
            valueText = "$cap%",
            value = ((cap - 30) / 70f).coerceIn(0f, 1f),
            accent = accent,
            onChange = { frac ->
                val newCap = (30 + frac * 70f).roundToInt().coerceIn(30, 100)
                val updatedMap = state.dac.safeCapByKind.toMutableMap().apply { put(state.dac.activeKind, newCap) }
                onUpdate(state.copy(dac = state.dac.copy(safeCapByKind = updatedMap)))
            },
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Preferir modo USB DAC Bit-Perfect",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.5.sp,
                modifier = Modifier.weight(1f).padding(end = 12.dp),
            )
            Switch(
                checked = state.dac.usbDirectPreferred,
                onCheckedChange = { onUpdate(state.copy(dac = state.dac.copy(usbDirectPreferred = it))) },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = accent),
            )
        }
    }

    // Feature 7: 3-Track Lossless Look-Ahead Buffer Monitor
    StudioSectionCard {
        Text("Buffer Look-Ahead (3 Pistas)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Precarga anticipada para transiciones sin cortes", color = Color.White.copy(alpha = 0.55f), fontSize = 11.5.sp)
        Spacer(modifier = Modifier.height(10.dp))
        if (lookAheadTracks.isEmpty()) {
            Text("Cola vacía — reproduce una lista para ver el estado del buffer", color = Color.White.copy(alpha = 0.45f), fontSize = 12.sp)
        } else {
            lookAheadTracks.take(3).forEachIndexed { idx, track ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (track.isReady) Color(0xFF7BE0AD) else Color(0xFFFFC16B)),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${idx + 1}. ${track.title}",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = track.label,
                        color = if (track.isReady) Color(0xFF7BE0AD) else Color(0xFFFFC16B),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }

    // Feature 8: Lead-In Silence, Gapless & Sample-Rate Switching
    StudioSectionCard {
        Text("Precisión de Reproducción", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Reproducción Gapless (sin pausas)",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.5.sp,
                modifier = Modifier.weight(1f).padding(end = 12.dp),
            )
            Switch(
                checked = state.precision.gaplessEnabled,
                onCheckedChange = { onUpdate(state.copy(precision = state.precision.copy(gaplessEnabled = it))) },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = accent),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Sample-Rate Switching automático",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.5.sp,
                modifier = Modifier.weight(1f).padding(end = 12.dp),
            )
            Switch(
                checked = state.precision.sampleRateSwitching,
                onCheckedChange = { onUpdate(state.copy(precision = state.precision.copy(sampleRateSwitching = it))) },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = accent),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text("Silencio inicial (Lead-In para DAC USB)", color = Color.White.copy(alpha = 0.65f), fontSize = 11.5.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LeadInSilenceOptionsMs.forEach { ms ->
                StudioChip(
                    label = if (ms == 0) "0 ms" else "$ms ms",
                    selected = state.precision.leadInSilenceMs == ms,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdate(state.copy(precision = state.precision.copy(leadInSilenceMs = ms))) },
                )
            }
        }
    }
}

@Composable
private fun VinylStudioTab(
    state: ReChordStudioState,
    accent: Color,
    onUpdate: (ReChordStudioState) -> Unit,
) {
    val vinyl = state.vinyl
    StudioSectionCard {
        Text("Vinyl Studio", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(3.dp))
        Text("Ajusta la física y el acabado del plato giratorio", color = Color.White.copy(alpha = 0.55f), fontSize = 11.5.sp)
        Spacer(modifier = Modifier.height(10.dp))

        Text("Velocidad del plato", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TurntableRpm.entries.forEach { rpm ->
                StudioChip(
                    label = rpm.shortLabel,
                    selected = vinyl.rpm == rpm,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    onClick = { onUpdate(state.copy(vinyl = vinyl.copy(rpm = rpm))) },
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        StudioSliderRow(
            label = "Tamaño de etiqueta central",
            valueText = "${(vinyl.labelScale * 100).roundToInt()}%",
            value = ((vinyl.labelScale - 0.38f) / (0.72f - 0.38f)).coerceIn(0f, 1f),
            accent = accent,
            onChange = { onUpdate(state.copy(vinyl = vinyl.copy(labelScale = 0.38f + it * 0.34f))) },
        )
        StudioSliderRow(
            label = "Intensidad de surcos",
            valueText = "${(vinyl.grooveIntensity * 100).roundToInt()}%",
            value = vinyl.grooveIntensity.coerceIn(0f, 1f),
            accent = accent,
            onChange = { onUpdate(state.copy(vinyl = vinyl.copy(grooveIntensity = it))) },
        )
        StudioSliderRow(
            label = "Reflejo especular del acetato",
            valueText = "${(vinyl.sheenIntensity * 100).roundToInt()}%",
            value = vinyl.sheenIntensity.coerceIn(0f, 1f),
            accent = accent,
            onChange = { onUpdate(state.copy(vinyl = vinyl.copy(sheenIntensity = it))) },
        )
    }
}

@Composable
private fun SessionAndLoopTab(
    state: ReChordStudioState,
    currentProgress: Float,
    accent: Color,
    onUpdate: (ReChordStudioState) -> Unit,
) {
    // Feature 10: A-B Loop
    val loop = state.abLoop
    StudioSectionCard {
        Text("Bucle A-B de Precisión", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = if (loop.isActive) {
                "Activo: ${(loop.pointA!! * 100).roundToInt()}% → ${(loop.pointB!! * 100).roundToInt()}%"
            } else if (loop.pointA != null) {
                "Punto A fijado en ${(loop.pointA * 100).roundToInt()}%. Marca B para activar."
            } else {
                "Marca dos puntos para repetir un pasaje musical en bucle."
            },
            color = Color.White.copy(alpha = 0.58f),
            fontSize = 11.5.sp,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StudioChip(
                label = if (loop.pointA != null) "A: ${(loop.pointA * 100).roundToInt()}%" else "Fijar A",
                selected = loop.pointA != null,
                accent = accent,
                modifier = Modifier.weight(1f),
                onClick = { onUpdate(state.copy(abLoop = loop.copy(pointA = currentProgress.coerceIn(0f, 0.98f)))) },
            )
            StudioChip(
                label = if (loop.pointB != null) "B: ${(loop.pointB * 100).roundToInt()}%" else "Fijar B",
                selected = loop.pointB != null,
                accent = accent,
                modifier = Modifier.weight(1f),
                onClick = {
                    val a = loop.pointA ?: (currentProgress - 0.1f).coerceAtLeast(0f)
                    val b = currentProgress.coerceIn((a + 0.02f).coerceAtMost(1f), 1f)
                    onUpdate(state.copy(abLoop = ABLoopState(pointA = a, pointB = b)))
                },
            )
            StudioChip(
                label = "Limpiar",
                selected = false,
                accent = Color(0xFFFF8C69),
                modifier = Modifier.weight(1f),
                onClick = { onUpdate(state.copy(abLoop = ABLoopState())) },
            )
        }
    }

    // Session Fade-Out Sleep Timer
    StudioSectionCard {
        Text("Temporizador de Sesión (Fade-Out)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = if (state.sleepTimerMinutes > 0) {
                "Se desvanecerá suavemente en ${state.sleepTimerMinutes} min"
            } else {
                "Sin temporizador activo"
            },
            color = Color.White.copy(alpha = 0.58f),
            fontSize = 11.5.sp,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SessionTimerOptionsMinutes.forEach { min ->
                StudioChip(
                    label = if (min == 0) "Off" else "$min min",
                    selected = state.sleepTimerMinutes == min,
                    accent = accent,
                    onClick = { onUpdate(state.copy(sleepTimerMinutes = min)) },
                )
            }
        }
    }
}

@Composable
private fun StudioSectionCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(StudioCard)
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(20.dp))
            .padding(14.dp),
    ) {
        content()
    }
}

@Composable
private fun StudioChip(
    label: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) accent.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.06f))
            .border(
                width = 1.dp,
                color = if (selected) accent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(50),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) accent else Color.White.copy(alpha = 0.80f),
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StudioSliderRow(
    label: String,
    valueText: String,
    value: Float,
    accent: Color,
    onChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp)
            Text(valueText, color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Slider(
            value = value.coerceIn(0f, 1f),
            onValueChange = onChange,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.14f),
            ),
        )
    }
}
