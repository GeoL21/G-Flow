/*
 * G-Flow — Software desarrollado por GeoL, basado en el trabajo de Darwin (Elegant).
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.player.rechord

import androidx.compose.runtime.Composable
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.gflow_ab_off
import com.metrolist.shared.generated.resources.gflow_ab_on
import com.metrolist.shared.generated.resources.gflow_ab_repeat
import com.metrolist.shared.generated.resources.gflow_ab_start
import com.metrolist.shared.generated.resources.gflow_audio_path
import com.metrolist.shared.generated.resources.gflow_automix
import com.metrolist.shared.generated.resources.gflow_automix_idle
import com.metrolist.shared.generated.resources.gflow_status_automix_analyzing
import com.metrolist.shared.generated.resources.gflow_status_automix_crossfade
import com.metrolist.shared.generated.resources.gflow_status_live_radio
import com.metrolist.shared.generated.resources.gflow_studio
import com.metrolist.shared.generated.resources.gflow_studio_description
import com.metrolist.shared.generated.resources.gflow_style_change
import com.metrolist.shared.ui.components.PlayerMenuAction
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.viewmodels.PlayerViewModel
import org.jetbrains.compose.resources.stringResource

/**
 * Lo que antes estaba a la vista en el reproductor: Studio, repetición A-B, estado de Automix y ruta
 * de audio. En el Clásico solo va "Cambiar estilo", que es la única forma de salir de él.
 */
@Composable
internal fun accionesMenuGFlow(
    estilo: MetroChordPlayerSkin,
    studio: EstadoStudio,
    uiState: PlayerViewModel.PlayerUiState,
    posicionMs: () -> Long,
    cerrarMenu: () -> Unit,
    cambiarEstilo: () -> Unit,
): List<PlayerMenuAction> {
    if (estilo == MetroChordPlayerSkin.DEFAULT) {
        return listOf(
            PlayerMenuAction(MetrolistIcons.Outlined.Palette, stringResource(Res.string.gflow_style_change)) {
                cerrarMenu()
                cambiarEstilo()
            },
        )
    }
    val duracion = uiState.duration
    val bucle = studio.studio.abLoop
    val inicio = bucle.pointA
    val final = bucle.pointB

    fun hora(fraccion: Float) = formatElegantTime((fraccion * duracion).toLong())
    val restante = ((duracion - posicionMs()).coerceAtLeast(0L) / 1000L).toInt()
    return listOf(
        PlayerMenuAction(
            icon = MetrolistIcons.Outlined.Tune,
            title = stringResource(Res.string.gflow_studio),
            description = stringResource(Res.string.gflow_studio_description),
        ) {
            cerrarMenu()
            studio.verStudio = true
        },
        PlayerMenuAction(
            icon = MetrolistIcons.Outlined.Repeat,
            title = stringResource(Res.string.gflow_ab_repeat),
            description =
                when {
                    inicio != null && final != null -> stringResource(Res.string.gflow_ab_on, hora(inicio), hora(final))
                    inicio != null -> stringResource(Res.string.gflow_ab_start, hora(inicio))
                    else -> stringResource(Res.string.gflow_ab_off)
                },
            enabled = duracion > 0L && !uiState.isLive,
        ) { studio.alternarBucle((posicionMs().toFloat() / duracion).coerceIn(0f, 1f)) },
        PlayerMenuAction(
            icon = MetrolistIcons.Outlined.Album,
            title = stringResource(Res.string.gflow_automix),
            description =
                when {
                    uiState.isLive -> stringResource(Res.string.gflow_status_live_radio)
                    duracion > 0L && restante in 1..20 -> stringResource(Res.string.gflow_status_automix_crossfade, restante)
                    uiState.isPlaying -> stringResource(Res.string.gflow_status_automix_analyzing)
                    else -> stringResource(Res.string.gflow_automix_idle)
                },
            enabled = false,
        ) {},
        PlayerMenuAction(
            icon = MetrolistIcons.Outlined.Equalizer,
            title = stringResource(Res.string.gflow_audio_path),
        ) {
            cerrarMenu()
            studio.verRuta = true
        },
    )
}
