/*
 * G-Flow — Software desarrollado por GeoL, basado en el trabajo de Darwin (Elegant).
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.player.rechord

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_download
import com.metrolist.shared.generated.resources.add_to_favorites
import com.metrolist.shared.generated.resources.app_name
import com.metrolist.shared.generated.resources.gflow_downloaded
import com.metrolist.shared.generated.resources.gflow_downloading
import com.metrolist.shared.generated.resources.gflow_player_lyrics
import com.metrolist.shared.generated.resources.gflow_player_output
import com.metrolist.shared.generated.resources.gflow_player_queue
import com.metrolist.shared.generated.resources.gflow_song_progress
import com.metrolist.shared.generated.resources.gflow_style_change
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.next
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.previous
import com.metrolist.shared.generated.resources.remove_from_favorites
import com.metrolist.shared.generated.resources.unknown_artist
import com.metrolist.shared.generated.resources.volume
import com.metrolist.shared.ui.components.sliders.OndaSeekBar
import com.metrolist.shared.ui.components.sliders.SeekBarMark
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.icons.SongStatusIcons
import com.metrolist.shared.ui.menu.MediaDownloadState
import com.metrolist.shared.ui.motion.Motion
import org.jetbrains.compose.resources.stringResource

internal val MARGEN_LATERAL = 22.dp
internal val COLOR_MARCA_A = Color(0xFFFFD166)
internal val COLOR_MARCA_B = Color(0xFFFF8C69)

/** Letra lista para mostrar: la línea activa y las dos que siguen. */
@Immutable
internal data class LetraReproductor(
    val indice: Int = -1,
    val lineas: List<String> = emptyList(),
    val secundaria: String? = null,
    val cargando: Boolean = false,
) {
    val activa: String get() = lineas.firstOrNull().orEmpty()
}

/**
 * Lo que pintan los estilos. Lo que cambia muchas veces por segundo ([progreso], [tiempo] y
 * [palabraActiva]) va en funciones, para leerlo donde se dibuja y no recomponer la pantalla.
 */
@Immutable
internal data class DatosReproductor(
    val idCancion: String?,
    val titulo: String,
    val artista: String,
    val portada: String?,
    val album: String?,
    val siguiente: String?,
    val reproduciendo: Boolean,
    val visible: Boolean,
    val meGusta: Boolean,
    val enVivo: Boolean,
    val duracion: String,
    val calidad: String?,
    val volumen: Float,
    val letra: LetraReproductor,
    val bucle: ABLoopState,
    val deslizar: Boolean,
    /** null cuando la canción no se puede descargar; entonces no hay botón. */
    val descarga: MediaDownloadState?,
    val paleta: ReChordPalette,
    val progreso: () -> Float,
    val tiempo: () -> String,
    val palabraActiva: () -> Int,
) {
    val marcas: List<SeekBarMark>
        get() =
            listOfNotNull(
                bucle.pointA?.let { SeekBarMark(it, COLOR_MARCA_A) },
                bucle.pointB?.let { SeekBarMark(it, COLOR_MARCA_B) },
            )
}

@Immutable
internal data class AccionesReproductor(
    val cambiarEstilo: () -> Unit,
    val masOpciones: () -> Unit,
    val meGusta: () -> Unit,
    val descargar: () -> Unit,
    val anterior: () -> Unit,
    val reproducirPausar: () -> Unit,
    val siguiente: () -> Unit,
    val buscar: (Float) -> Unit,
    val volumen: (Float) -> Unit,
    val letra: () -> Unit,
    val salida: () -> Unit,
    val cola: () -> Unit,
)

/** Códec y velocidad reales, por ejemplo "OPUS · 256 kbps". Sin datos devuelve null. */
internal fun calidadCorta(
    codecs: String?,
    mimeType: String?,
    bitrate: Int?,
): String? {
    val texto = "${codecs.orEmpty()} ${mimeType.orEmpty()}".lowercase()
    val formato =
        when {
            "opus" in texto -> "OPUS"
            "flac" in texto -> "FLAC"
            "alac" in texto -> "ALAC"
            "mp4a" in texto || "aac" in texto -> "AAC"
            "mpeg" in texto || "mp3" in texto -> "MP3"
            "vorbis" in texto || "ogg" in texto -> "OGG"
            "wav" in texto -> "WAV"
            else -> null
        }
    val velocidad = bitrate?.takeIf { it >= 1000 }?.let { "${it / 1000} kbps" }
    return listOfNotNull(formato, velocidad).joinToString(" · ").ifEmpty { null }
}

/** Botón con esquinas animables que se hunde al tocarlo. Todo se lee al dibujar. */
@Composable
internal fun BotonReproductor(
    descripcion: String,
    color: Color,
    alTocar: () -> Unit,
    modifier: Modifier = Modifier,
    radio: () -> Dp = { 100.dp },
    contenido: @Composable () -> Unit,
) {
    val interaccion = remember { MutableInteractionSource() }
    val tocado by interaccion.collectIsPressedAsState()
    val escala =
        animateFloatAsState(
            targetValue = if (tocado) Motion.BUTTON_PRESSED_SCALE else 1f,
            animationSpec = Motion.button(Motion.THRESHOLD_SCALE_ALPHA),
            label = "toque",
        )
    Box(
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = escala.value
                    scaleY = escala.value
                }.drawBehind {
                    val r = radio().toPx().coerceIn(0f, size.minDimension / 2f)
                    drawRoundRect(color, cornerRadius = CornerRadius(r))
                }.clickable(interactionSource = interaccion, indication = null, role = Role.Button, onClick = alTocar)
                .semantics { contentDescription = descripcion },
        contentAlignment = Alignment.Center,
    ) { contenido() }
}

@Composable
internal fun BotonRedondo(
    icono: ImageVector,
    descripcion: String,
    paleta: ReChordPalette,
    alTocar: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = paleta.surfaceButton,
    colorIcono: Color = paleta.accent,
) {
    BotonReproductor(descripcion, color, alTocar, modifier.size(46.dp)) {
        Icon(icono, contentDescription = null, tint = colorIcono, modifier = Modifier.size(24.dp))
    }
}

@Composable
internal fun BotonEstilo(
    datos: DatosReproductor,
    acciones: AccionesReproductor,
    modifier: Modifier = Modifier,
    color: Color = Color(0x9E0F0808),
) {
    BotonRedondo(
        icono = MetrolistIcons.Outlined.Palette,
        descripcion = stringResource(Res.string.gflow_style_change),
        paleta = datos.paleta,
        alTocar = acciones.cambiarEstilo,
        modifier = modifier,
        color = color,
    )
}

@Composable
internal fun BotonMeGusta(
    datos: DatosReproductor,
    acciones: AccionesReproductor,
) {
    BotonRedondo(
        icono = if (datos.meGusta) MetrolistIcons.Rounded.Favorite else MetrolistIcons.Rounded.FavoriteBorder,
        descripcion = stringResource(if (datos.meGusta) Res.string.remove_from_favorites else Res.string.add_to_favorites),
        paleta = datos.paleta,
        alTocar = acciones.meGusta,
    )
}

/** Descargar la canción. Mientras baja lleva un aro que gira; al terminar queda un check verde. */
@Composable
internal fun BotonDescarga(
    datos: DatosReproductor,
    acciones: AccionesReproductor,
) {
    val estado = datos.descarga ?: return
    val descargada = estado == MediaDownloadState.DOWNLOADED
    Box(contentAlignment = Alignment.Center) {
        BotonRedondo(
            icono =
                if (descargada) {
                    MetrolistIcons.Filled.Check
                } else {
                    MetrolistIcons.Outlined.Download
                },
            descripcion =
                stringResource(
                    when (estado) {
                        MediaDownloadState.NOT_DOWNLOADED -> Res.string.action_download
                        MediaDownloadState.DOWNLOADING -> Res.string.gflow_downloading
                        MediaDownloadState.DOWNLOADED -> Res.string.gflow_downloaded
                    },
                ),
            paleta = datos.paleta,
            alTocar = acciones.descargar,
            colorIcono = if (descargada) SongStatusIcons.DownloadedGreen else datos.paleta.accent,
        )
        if (estado == MediaDownloadState.DOWNLOADING && datos.visible) {
            CircularProgressIndicator(
                color = datos.paleta.accent,
                trackColor = Color.Transparent,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(46.dp),
            )
        }
    }
}

@Composable
internal fun BotonMas(
    datos: DatosReproductor,
    acciones: AccionesReproductor,
) {
    BotonRedondo(
        icono = MetrolistIcons.Rounded.MoreVert,
        descripcion = stringResource(Res.string.more_options),
        paleta = datos.paleta,
        alTocar = acciones.masOpciones,
    )
}

@Composable
internal fun TituloYArtista(
    datos: DatosReproductor,
    modifier: Modifier = Modifier,
    tamano: Int = 25,
) {
    Column(modifier) {
        Text(
            text = datos.titulo.ifBlank { stringResource(Res.string.app_name) },
            color = datos.paleta.onBackground,
            fontSize = tamano.sp,
            lineHeight = (tamano * 1.12f).sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = datos.artista.ifBlank { stringResource(Res.string.unknown_artist) },
            color = datos.paleta.onBackgroundMuted,
            fontSize = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 3.dp),
        )
    }
}

/** Título y artista, con corazón y tres puntos a la derecha. */
@Composable
internal fun Cabecera(
    datos: DatosReproductor,
    acciones: AccionesReproductor,
    modifier: Modifier = Modifier,
    extra: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = MARGEN_LATERAL).padding(top = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TituloYArtista(datos, Modifier.weight(1f).padding(end = 4.dp))
        extra()
        BotonDescarga(datos, acciones)
        BotonMeGusta(datos, acciones)
        BotonMas(datos, acciones)
    }
}

/** Texto que cambia cada segundo: solo se recompone él. */
@Composable
private fun TextoTiempo(
    tiempo: () -> String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Text(text = tiempo(), color = color, fontSize = 13.sp, maxLines = 1, modifier = modifier)
}

@Composable
internal fun BarraProgreso(
    datos: DatosReproductor,
    acciones: AccionesReproductor,
    ondulada: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().padding(horizontal = MARGEN_LATERAL).padding(top = 10.dp)) {
        OndaSeekBar(
            progress = datos.progreso,
            isPlaying = datos.reproduciendo,
            color = datos.paleta.accent,
            trackColor = Color.White.copy(alpha = 0.2f),
            onSeek = acciones.buscar,
            description = stringResource(Res.string.gflow_song_progress),
            wavy = ondulada,
            enabled = !datos.enVivo,
            isVisible = datos.visible,
            marks = datos.marcas,
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextoTiempo(datos.tiempo, datos.paleta.onBackgroundMuted, Modifier.weight(1f))
            datos.calidad?.let {
                Text(it, color = datos.paleta.onBackgroundMuted, fontSize = 13.sp, maxLines = 1)
            }
            Text(
                text = datos.duracion,
                color = datos.paleta.onBackgroundMuted,
                fontSize = 13.sp,
                maxLines = 1,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** Ícono de reproducir o pausar: el nuevo crece con Micro mientras el otro se funde. */
@Composable
internal fun IconoReproducir(
    reproduciendo: Boolean,
    color: Color,
    tamano: Dp = 32.dp,
) {
    AnimatedContent(
        targetState = reproduciendo,
        transitionSpec = {
            (fadeIn(Motion.fadeIn()) + scaleIn(Motion.micro(), initialScale = 0.5f)) togetherWith
                (fadeOut(Motion.fadeIn()) + scaleOut(Motion.micro(), targetScale = 0.5f))
        },
        label = "iconoReproducir",
    ) { activo ->
        Icon(
            imageVector = if (activo) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(tamano),
        )
    }
}

/** Anterior, pausa y siguiente. Con [anchos] ocupan toda la fila y la pausa casi el doble. */
@Composable
internal fun FilaControles(
    datos: DatosReproductor,
    acciones: AccionesReproductor,
    modifier: Modifier = Modifier,
    anchos: Boolean = false,
) {
    val radioPausa =
        animateDpAsState(
            targetValue =
                when {
                    datos.reproduciendo -> 38.dp
                    anchos -> 20.dp
                    else -> 22.dp
                },
            animationSpec = Motion.micro(),
            label = "formaPausa",
        )
    val radioLateral = if (anchos) 20.dp else 31.dp
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = MARGEN_LATERAL, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
    ) {
        BotonReproductor(
            descripcion = stringResource(Res.string.previous),
            color = datos.paleta.surfaceButton,
            alTocar = acciones.anterior,
            radio = { radioLateral },
            modifier = (if (anchos) Modifier.weight(1f) else Modifier.width(62.dp)).height(68.dp),
        ) {
            Icon(MetrolistIcons.Rounded.SkipPrevious, null, Modifier.size(30.dp), tint = datos.paleta.accent)
        }
        BotonReproductor(
            descripcion = stringResource(if (datos.reproduciendo) Res.string.pause else Res.string.play),
            color = datos.paleta.accent,
            alTocar = acciones.reproducirPausar,
            radio = { radioPausa.value },
            modifier = (if (anchos) Modifier.weight(1.9f) else Modifier.width(76.dp)).height(68.dp),
        ) {
            IconoReproducir(datos.reproduciendo, datos.paleta.onAccent)
        }
        BotonReproductor(
            descripcion = stringResource(Res.string.next),
            color = datos.paleta.surfaceButton,
            alTocar = acciones.siguiente,
            radio = { radioLateral },
            modifier = (if (anchos) Modifier.weight(1f) else Modifier.width(62.dp)).height(68.dp),
        ) {
            Icon(MetrolistIcons.Rounded.SkipNext, null, Modifier.size(30.dp), tint = datos.paleta.accent)
        }
    }
}

/** Letra · Salida · Cola. */
@Composable
internal fun PildoraInferior(
    datos: DatosReproductor,
    acciones: AccionesReproductor,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = MARGEN_LATERAL)
                .padding(bottom = 16.dp)
                .drawBehind { drawRoundRect(datos.paleta.surfaceButton, cornerRadius = CornerRadius(26.dp.toPx())) },
    ) {
        for ((texto, accion) in listOf(
            Res.string.gflow_player_lyrics to acciones.letra,
            Res.string.gflow_player_output to acciones.salida,
            Res.string.gflow_player_queue to acciones.cola,
        )) {
            val etiqueta = stringResource(texto)
            BotonReproductor(
                descripcion = etiqueta,
                color = Color.Transparent,
                alTocar = accion,
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
            ) {
                Text(
                    text = etiqueta,
                    color = datos.paleta.accent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
        }
    }
}

@Composable
internal fun BarraVolumen(
    volumen: Float,
    paleta: ReChordPalette,
    alCambiar: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val etiqueta = stringResource(Res.string.volume)
    Row(modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Icon(
            imageVector = MetrolistIcons.AutoMirrored.Filled.VolumeUp,
            contentDescription = null,
            tint = paleta.accent,
            modifier = Modifier.size(24.dp),
        )
        Slider(
            value = volumen.coerceIn(0f, 1f),
            onValueChange = alCambiar,
            colors =
                SliderDefaults.colors(
                    thumbColor = paleta.accent,
                    activeTrackColor = paleta.accent,
                    inactiveTrackColor = paleta.surfaceButton,
                ),
            modifier = Modifier.weight(1f).semantics { contentDescription = etiqueta },
        )
    }
}
