/*
 * Elegant — Unified Now Playing Screen (Vinyl / Picture Disc / Poster).
 * Combines ReChord's signature visual design with MetroSpot's InnerTubeX,
 * Live Radio, Offline Downloads, and Synced Lyrics engine.
 * Licensed under GPL-3.0.
 */

package com.metrolist.shared.ui.player.rechord

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.metrolist.shared.ui.icons.MetrolistIcons
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Complete ReChord-inspired Now Playing Screen for **Elegant**.
 * Connects directly to MetroSpot's playback state, synced lyrics, InnerTubeX stream info,
 * radio metadata, offline download status, and queue/output sheets.
 */
@Composable
fun ElegantNowPlayingScreen(
    skin: MetroChordPlayerSkin,
    vinylFinish: VinylDiscFinish,
    seedColor: Color,
    title: String,
    artist: String,
    artworkUrl: Any?,
    isPlaying: Boolean,
    isLiked: Boolean,
    progress: Float,
    currentTimeText: String,
    totalTimeText: String,
    volume: Float,
    currentLyricLine: String,
    activeWordIndex: Int,
    secondaryLyricLine: String?,
    automixStatus: String?,
    pipelineInfo: AudioPipelineInfo,
    onSwitchSkin: () -> Unit,
    onMoreClick: () -> Unit,
    onToggleLike: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onLyricsClick: () -> Unit,
    onOutputClick: () -> Unit,
    onQueueClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = remember(seedColor) { ReChordPalette.fromSeed(seedColor) }
    val bgTop by animateColorAsState(palette.backgroundTop, tween(450), label = "bgTop")
    val bgBottom by animateColorAsState(palette.backgroundBottom, tween(450), label = "bgBottom")
    val accent by animateColorAsState(palette.accent, tween(450), label = "accent")
    val btnFill by animateColorAsState(palette.surfaceButton, tween(450), label = "btnFill")

    var showAudioPipeline by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
        ) {
            // ── Upper Showcase Area (Vinyl / Picture Disc / Poster) ──────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                AnimatedContent(
                    targetState = skin,
                    transitionSpec = {
                        fadeIn(tween(320)) togetherWith fadeOut(tween(260))
                    },
                    label = "elegantSkinTransition",
                ) { activeSkin ->
                    when (activeSkin) {
                        MetroChordPlayerSkin.POSTER -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                ReChordPosterHeader(
                                    artworkUrl = artworkUrl,
                                    progress = progress,
                                    currentTimeText = currentTimeText,
                                    totalTimeText = totalTimeText,
                                    palette = palette,
                                    onSeek = onSeek,
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                ReChordExpressivePosterLyrics(
                                    currentLineText = currentLyricLine,
                                    activeWordIndex = activeWordIndex,
                                    secondaryLineText = secondaryLyricLine,
                                    palette = palette,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 24.dp),
                                )
                            }
                        }

                        MetroChordPlayerSkin.VINYL,
                        MetroChordPlayerSkin.PICTURE_DISC,
                        MetroChordPlayerSkin.DEFAULT,
                        -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding(),
                            ) {
                                ReChordVinylTurntable(
                                    artworkUrl = artworkUrl,
                                    isPlaying = isPlaying,
                                    isPictureDisc = activeSkin == MetroChordPlayerSkin.PICTURE_DISC,
                                    finish = vinylFinish,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(0.84f)
                                        .align(Alignment.TopCenter),
                                )
                            }
                        }
                    }
                }

                // ── Right-Side Vertical Floating Circular Control Stack ──────
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 18.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    FloatingControlButton(
                        icon = MetrolistIcons.Outlined.Sync,
                        contentDescription = "Cambiar estilo (${skin.displayName})",
                        containerColor = btnFill,
                        iconTint = accent,
                        outlined = true,
                        onClick = onSwitchSkin,
                    )
                    FloatingControlButton(
                        icon = MetrolistIcons.Rounded.MoreVert,
                        contentDescription = "Más opciones",
                        containerColor = btnFill,
                        iconTint = accent,
                        onClick = onMoreClick,
                    )
                    FloatingControlButton(
                        icon = if (isLiked) MetrolistIcons.Rounded.Favorite else MetrolistIcons.Rounded.FavoriteBorder,
                        contentDescription = if (isLiked) "Quitar de favoritos" else "Añadir a favoritos",
                        containerColor = btnFill,
                        iconTint = accent,
                        onClick = onToggleLike,
                    )
                    FloatingControlButton(
                        icon = MetrolistIcons.Rounded.SkipPrevious,
                        contentDescription = "Anterior",
                        containerColor = btnFill,
                        iconTint = accent,
                        onClick = onPrevious,
                    )
                    FloatingControlButton(
                        icon = if (isPlaying) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                        containerColor = btnFill,
                        iconTint = accent,
                        onClick = onTogglePlayPause,
                    )
                    FloatingControlButton(
                        icon = MetrolistIcons.Rounded.SkipNext,
                        contentDescription = "Siguiente",
                        containerColor = btnFill,
                        iconTint = accent,
                        onClick = onNext,
                    )
                }

                // ── Track Title & Artist (anchored bottom-left, clear of right stack) ──
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 24.dp, end = 88.dp, bottom = 18.dp),
                ) {
                    Text(
                        text = title.ifBlank { "Elegant" },
                        color = accent,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 30.sp,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = artist.ifBlank { "Artista desconocido" },
                        color = palette.onBackgroundMuted,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (skin != MetroChordPlayerSkin.POSTER && currentLyricLine.isNotBlank()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onLyricsClick)
                                .padding(vertical = 2.dp),
                        ) {
                            Icon(
                                imageVector = MetrolistIcons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = palette.onBackgroundMuted,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = currentLyricLine,
                                color = palette.onBackgroundMuted,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            Icon(
                                imageVector = MetrolistIcons.Outlined.ChevronRight,
                                contentDescription = null,
                                tint = palette.onBackgroundMuted,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── Clickable Audio Specs & Automix Status Line ──────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { showAudioPipeline = true },
                    )
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = pipelineInfo.compactMetadataLine,
                    color = palette.onBackground.copy(alpha = 0.72f),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!automixStatus.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = automixStatus,
                        color = palette.onBackground.copy(alpha = 0.44f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── Horizontal Volume Slider ─────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = MetrolistIcons.VolumeDown,
                    contentDescription = "Volumen bajo",
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
                Slider(
                    value = volume.coerceIn(0f, 1f),
                    onValueChange = onVolumeChange,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = palette.onBackground.copy(alpha = 0.16f),
                    ),
                )
                Icon(
                    imageVector = MetrolistIcons.VolumeUp,
                    contentDescription = "Volumen alto",
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }

            // ── High-Resolution Lossless Wave Badge (opens Audio Pipeline) ───
            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(50))
                    .clickable { showAudioPipeline = true }
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = MetrolistIcons.Outlined.Equalizer,
                    contentDescription = null,
                    tint = palette.onBackground.copy(alpha = 0.78f),
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = pipelineInfo.losslessBadgeText,
                    color = palette.onBackground.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ── Bottom 3-Icon Bar (Lyrics / Output / Queue) ──────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomActionIcon(
                    icon = MetrolistIcons.Outlined.Lyrics,
                    contentDescription = "Letras",
                    tint = accent,
                    onClick = onLyricsClick,
                )
                BottomActionIcon(
                    icon = if (pipelineInfo.outputDeviceLabel.contains("headphone", ignoreCase = true) ||
                        pipelineInfo.outputDeviceLabel.contains("auricular", ignoreCase = true)
                    ) {
                        MetrolistIcons.Outlined.Headphones
                    } else {
                        MetrolistIcons.Outlined.Cast
                    },
                    contentDescription = "Salida de audio",
                    tint = accent,
                    onClick = onOutputClick,
                )
                BottomActionIcon(
                    icon = MetrolistIcons.QueueMusic,
                    contentDescription = "Cola de reproducción",
                    tint = accent,
                    onClick = onQueueClick,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // ── Active Output Device Label ───────────────────────────────────
            Text(
                text = pipelineInfo.outputDeviceLabel,
                color = palette.onBackgroundMuted.copy(alpha = 0.75f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOutputClick)
                    .padding(bottom = 12.dp),
            )
        }

        // ── Live Audio Pipeline Modal (Screenshot #1) ────────────────────────
        if (showAudioPipeline) {
            AudioPipelineDialog(
                info = pipelineInfo,
                onDismiss = { showAudioPipeline = false },
            )
        }
    }
}

@Composable
private fun FloatingControlButton(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    iconTint: Color,
    outlined: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(containerColor)
            .then(
                if (outlined) {
                    Modifier.border(
                        width = 1.dp,
                        color = iconTint.copy(alpha = 0.32f),
                        shape = CircleShape,
                    )
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(23.dp),
        )
    }
}

@Composable
private fun BottomActionIcon(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
    }
}
