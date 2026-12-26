/*
 * G-Flow — Software desarrollado por GeoL, basado en el trabajo de Darwin (Elegant).
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.player.rechord

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Carátula total: portada de borde a borde que se desvanece desde el 52 % hasta el fondo. */
@Composable
internal fun CaratulaTotal(
    datos: DatosReproductor,
    acciones: AccionesReproductor,
    deslizador: DeslizadorPortada,
    escala: () -> Float,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().navigationBarsPadding()) {
        PortadaDeslizable(
            datos = datos,
            acciones = acciones,
            deslizador = deslizador,
            escala = escala,
            desvanecerDesde = 0.52f,
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
        Cabecera(datos, acciones)
        BarraProgreso(datos, acciones, ondulada = false)
        FilaControles(datos, acciones)
        PildoraInferior(datos, acciones)
    }
}
