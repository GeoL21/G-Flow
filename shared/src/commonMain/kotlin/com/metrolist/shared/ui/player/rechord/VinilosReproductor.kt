/*
 * G-Flow — Software desarrollado por GeoL, basado en el trabajo de Darwin (Elegant).
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.player.rechord

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.gflow_lyrics_loading
import com.metrolist.shared.generated.resources.gflow_lyrics_none
import com.metrolist.shared.generated.resources.next
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.previous
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.motion.Motion
import org.jetbrains.compose.resources.stringResource

/** Disco y brazo con los datos del reproductor. */
@Composable
internal fun Tocadiscos(
    datos: DatosReproductor,
    acciones: AccionesReproductor,
    estilo: MetroChordPlayerSkin,
    acabado: VinylDiscFinish,
    colorPortada: Color,
    ajustes: VinylStudioConfig,
    modifier: Modifier = Modifier,
) {
    ReChordVinylTurntable(
        artworkUrl = datos.portada,
        isPlaying = datos.reproduciendo,
        isVisible = datos.visible,
        isPictureDisc = estilo == MetroChordPlayerSkin.PICTURE_DISC,
        finish = acabado,
        artworkColor = colorPortada,
        studioConfig = ajustes,
        progress = datos.progreso,
        onScrub = acciones.buscar.takeIf { !datos.enVivo },
        modifier = modifier,
    )
}

/** Vinilo y Disco de Arte: sin difuminado, con volumen y controles junto al título. */
@Composable
internal fun ReproductorVinilo(
    datos: DatosReproductor,
    acciones: AccionesReproductor,
    disco: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().weight(1f)) {
            disco(Modifier.fillMaxSize())
            // La columna vive dentro del área del disco: nunca puede quedar sobre la fila de abajo.
            Column(
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = MARGEN_LATERAL, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BotonEstilo(datos, acciones, color = datos.paleta.surfaceButton)
                BotonDescarga(datos, acciones)
                BotonMeGusta(datos, acciones)
                BotonMas(datos, acciones)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = MARGEN_LATERAL).padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TituloYArtista(datos, Modifier.weight(1f), tamano = 22)
            ControlesCompactos(datos, acciones)
        }
        LineaLetra(datos, acciones.letra, Modifier.padding(horizontal = MARGEN_LATERAL).padding(top = 6.dp))
        BarraProgreso(datos, acciones, ondulada = true)
        BarraVolumen(
            volumen = datos.volumen,
            paleta = datos.paleta,
            alCambiar = acciones.volumen,
            modifier = Modifier.padding(horizontal = MARGEN_LATERAL).padding(top = 8.dp, bottom = 14.dp),
        )
        PildoraInferior(datos, acciones)
    }
}

/** Anterior, pausa y siguiente en tamaño compacto, para ir al lado del título. */
@Composable
private fun ControlesCompactos(
    datos: DatosReproductor,
    acciones: AccionesReproductor,
) {
    val paleta = datos.paleta
    val radioPausa =
        animateDpAsState(if (datos.reproduciendo) 30.dp else 18.dp, Motion.micro(), label = "formaPausa")
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        BotonReproductor(stringResource(Res.string.previous), paleta.surfaceButton, acciones.anterior, Modifier.size(44.dp, 48.dp)) {
            Icon(MetrolistIcons.Rounded.SkipPrevious, null, Modifier.size(26.dp), tint = paleta.accent)
        }
        BotonReproductor(
            descripcion = stringResource(if (datos.reproduciendo) Res.string.pause else Res.string.play),
            color = paleta.accent,
            alTocar = acciones.reproducirPausar,
            modifier = Modifier.size(60.dp),
            radio = { radioPausa.value },
        ) { IconoReproducir(datos.reproduciendo, paleta.onAccent) }
        BotonReproductor(stringResource(Res.string.next), paleta.surfaceButton, acciones.siguiente, Modifier.size(44.dp, 48.dp)) {
            Icon(MetrolistIcons.Rounded.SkipNext, null, Modifier.size(26.dp), tint = paleta.accent)
        }
    }
}

/** Una línea de la letra; al tocarla se abre completa. Siempre ocupa su lugar. */
@Composable
internal fun LineaLetra(
    datos: DatosReproductor,
    alAbrir: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = alAbrir),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(MetrolistIcons.Rounded.MusicNote, null, Modifier.size(18.dp), tint = datos.paleta.accent)
        Text(
            text =
                datos.letra.activa.ifBlank {
                    stringResource(if (datos.letra.cargando) Res.string.gflow_lyrics_loading else Res.string.gflow_lyrics_none)
                },
            color = datos.paleta.accent,
            fontSize = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        Icon(MetrolistIcons.Outlined.ChevronRight, null, Modifier.size(18.dp), tint = datos.paleta.accent)
    }
}
