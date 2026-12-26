/*
 * G-Flow — Software desarrollado por GeoL, basado en el trabajo de Darwin (Elegant).
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.player.rechord

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.gflow_output_change
import com.metrolist.shared.generated.resources.gflow_output_title
import com.metrolist.shared.generated.resources.gflow_style_finish
import com.metrolist.shared.generated.resources.gflow_style_other
import com.metrolist.shared.generated.resources.gflow_style_title
import com.metrolist.shared.generated.resources.gflow_swipe_cover
import com.metrolist.shared.generated.resources.volume
import com.metrolist.shared.ui.components.ModalBottomSheet
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.motion.Motion
import org.jetbrains.compose.resources.stringResource

private val PRINCIPALES =
    listOf(MetroChordPlayerSkin.COVER, MetroChordPlayerSkin.POSTER, MetroChordPlayerSkin.PIXEL, MetroChordPlayerSkin.VINYL)
private val OTROS = listOf(MetroChordPlayerSkin.DEFAULT, MetroChordPlayerSkin.PICTURE_DISC)

/** Hoja inferior con los colores de la portada y el resorte SheetDrag. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HojaReproductor(
    titulo: String,
    paleta: ReChordPalette,
    alCerrar: () -> Unit,
    contenido: @Composable ColumnScope.() -> Unit,
) {
    val esquema = MaterialTheme.motionScheme
    MaterialExpressiveTheme(
        colorScheme = MaterialTheme.colorScheme,
        motionScheme = Motion.sheetScheme,
        shapes = MaterialTheme.shapes,
        typography = MaterialTheme.typography,
    ) {
        ModalBottomSheet(
            onDismissRequest = alCerrar,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = paleta.sheet,
            contentColor = paleta.onBackground,
        ) {
            MaterialExpressiveTheme(
                colorScheme = MaterialTheme.colorScheme,
                motionScheme = esquema,
                shapes = MaterialTheme.shapes,
                typography = MaterialTheme.typography,
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp),
                ) {
                    Text(
                        text = titulo,
                        color = paleta.onBackground,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 14.dp).semantics { heading() },
                    )
                    contenido()
                }
            }
        }
    }
}

@Composable
private fun Subtitulo(
    texto: String,
    paleta: ReChordPalette,
) {
    Text(
        text = texto,
        color = paleta.onBackgroundMuted,
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp).semantics { heading() },
    )
}

@Composable
private fun CuadriculaEstilos(
    estilos: List<MetroChordPlayerSkin>,
    actual: MetroChordPlayerSkin,
    paleta: ReChordPalette,
    alElegir: (MetroChordPlayerSkin) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        estilos.chunked(2).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                fila.forEach { estilo ->
                    val elegido = estilo == actual
                    Box(
                        modifier =
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (elegido) paleta.accent else paleta.surfaceButton)
                                .selectable(selected = elegido, role = Role.RadioButton) { alElegir(estilo) }
                                .heightIn(min = 64.dp)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = stringResource(estilo.label),
                            color = if (elegido) paleta.onAccent else paleta.onBackground,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

/** Estilo del reproductor. Con Vinilo queda abierta para elegir el acabado; con los demás se cierra. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HojaEstilos(
    actual: MetroChordPlayerSkin,
    acabado: VinylDiscFinish,
    deslizar: Boolean,
    paleta: ReChordPalette,
    colorPortada: Color,
    alElegirEstilo: (MetroChordPlayerSkin) -> Unit,
    alElegirAcabado: (VinylDiscFinish) -> Unit,
    alCambiarDeslizar: (Boolean) -> Unit,
    alCerrar: () -> Unit,
) {
    HojaReproductor(stringResource(Res.string.gflow_style_title), paleta, alCerrar) {
        CuadriculaEstilos(PRINCIPALES, actual, paleta, alElegirEstilo)
        if (actual == MetroChordPlayerSkin.VINYL) {
            Subtitulo(stringResource(Res.string.gflow_style_finish), paleta)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                VinylDiscFinish.entries.forEach { opcion ->
                    val elegido = opcion == acabado
                    val nombre = stringResource(opcion.label)
                    Box(
                        modifier =
                            Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(opcion.colorsFor(colorPortada).baseColor)
                                .border(
                                    width = if (elegido) 3.dp else 1.dp,
                                    color = if (elegido) paleta.accent else Color.White.copy(alpha = 0.3f),
                                    shape = CircleShape,
                                )
                                .selectable(selected = elegido, role = Role.RadioButton) { alElegirAcabado(opcion) }
                                .semantics { contentDescription = nombre },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (elegido) Icon(MetrolistIcons.Outlined.LibraryAddCheck, null, Modifier.size(18.dp), tint = Color.White)
                    }
                }
            }
        }
        Subtitulo(stringResource(Res.string.gflow_style_other), paleta)
        CuadriculaEstilos(OTROS, actual, paleta, alElegirEstilo)
        Row(
            modifier =
                Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .toggleable(value = deslizar, role = Role.Switch, onValueChange = alCambiarDeslizar),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(Res.string.gflow_swipe_cover), Modifier.weight(1f), color = paleta.onBackground, fontSize = 16.sp)
            Switch(
                checked = deslizar,
                onCheckedChange = null,
                colors =
                    SwitchDefaults.colors(
                        checkedTrackColor = paleta.accent,
                        checkedThumbColor = paleta.onAccent,
                        uncheckedTrackColor = paleta.surfaceButton,
                        uncheckedThumbColor = paleta.onBackground,
                        uncheckedBorderColor = Color.Transparent,
                    ),
            )
        }
    }
}

/** Salida de audio: dispositivo, calidad real y volumen. */
@Composable
internal fun HojaSalida(
    dispositivo: String,
    calidad: String?,
    volumen: Float,
    paleta: ReChordPalette,
    alCambiarVolumen: (Float) -> Unit,
    alCambiarDispositivo: (() -> Unit)?,
    alCerrar: () -> Unit,
) {
    HojaReproductor(stringResource(Res.string.gflow_output_title), paleta, alCerrar) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(paleta.surfaceButton)
                .heightIn(min = 60.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(dispositivo, color = paleta.onBackground, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            calidad?.let { Text(it, color = paleta.onBackgroundMuted, fontSize = 14.sp) }
        }
        Subtitulo(stringResource(Res.string.volume), paleta)
        BarraVolumen(volumen, paleta, alCambiarVolumen)
        if (alCambiarDispositivo != null) {
            Box(
                modifier =
                    Modifier
                        .padding(top = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(paleta.accent)
                        .clickable(role = Role.Button, onClick = alCambiarDispositivo)
                        .heightIn(min = 52.dp)
                        .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.gflow_output_change),
                    color = paleta.onAccent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}
