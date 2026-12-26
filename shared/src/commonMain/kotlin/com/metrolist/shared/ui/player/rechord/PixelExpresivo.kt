/*
 * G-Flow — Software desarrollado por GeoL, basado en el trabajo de Darwin (Elegant).
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.player.rechord

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

internal val FORMA_PORTADA_PIXEL = RoundedCornerShape(44.dp)

/** Pixel expresivo: portada cuadrada, barra ondulada y controles anchos. */
@Composable
internal fun PixelExpresivo(
    datos: DatosReproductor,
    acciones: AccionesReproductor,
    deslizador: DeslizadorPortada,
    escala: () -> Float,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        BoxWithConstraints(
            // Arriba queda libre el botón de estilo.
            modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 64.dp, bottom = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            PortadaDeslizable(
                datos = datos,
                acciones = acciones,
                deslizador = deslizador,
                escala = escala,
                forma = FORMA_PORTADA_PIXEL,
                modifier = Modifier.size(minOf(maxWidth - MARGEN_LATERAL * 2, maxHeight)),
            )
        }
        Cabecera(datos, acciones)
        BarraProgreso(datos, acciones, ondulada = true)
        FilaControles(datos, acciones, anchos = true)
        PildoraInferior(datos, acciones)
    }
}
