/*
 * G-Flow — Software desarrollado por GeoL, basado en el trabajo de Darwin (Elegant).
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.motion

import androidx.compose.animation.core.animate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.TimeSource

/** Solo se escalonan los elementos que aparecen en este tiempo desde que se abre la pantalla. */
private const val VENTANA_MS = 450L

/** Como mucho se escalonan tantos turnos; los siguientes ya están fuera de la pantalla. */
private const val MAX_TURNOS = 10
private val DESPLAZAMIENTO = 16.dp

/**
 * Aparición escalonada (Fase 2, parte C): al abrir una pantalla, sus elementos aparecen uno tras
 * otro con [pasoMs] de diferencia (60 ms por elemento, 30 ms en cuadrículas), subiendo 16 dp con
 * Smooth. Solo la primera vez: al hacer scroll o al volver a la pantalla aparecen sin animación.
 */
class Escalonado internal constructor(
    private val pasoMs: Int,
    private val activo: Boolean,
) {
    private val inicio = TimeSource.Monotonic.markNow()
    private var siguiente = 0

    /** Retraso del próximo elemento, o null si ya no toca animar. */
    internal fun turno(): Long? {
        if (!activo || Motion.reduced) return null
        val pasado = inicio.elapsedNow().inWholeMilliseconds
        if (pasado > VENTANA_MS) return null
        val turno = siguiente++.coerceAtMost(MAX_TURNOS)
        return (turno * pasoMs - pasado).coerceAtLeast(0L)
    }
}

val LocalEscalonado = compositionLocalOf<Escalonado?> { null }

/** Escalona los elementos marcados con [escalonado] dentro de [content]. */
@Composable
fun AparicionEscalonada(
    pasoMs: Int = Motion.STAGGER_ITEM_MS,
    content: @Composable () -> Unit,
) {
    var yaAnimado by rememberSaveable { mutableStateOf(false) }
    val escalonado = remember { Escalonado(pasoMs, activo = !yaAnimado) }
    SideEffect { yaAnimado = true }
    CompositionLocalProvider(LocalEscalonado provides escalonado, content = content)
}

/** Marca un elemento de lista o cuadrícula para la aparición escalonada. */
@Composable
fun Modifier.escalonado(): Modifier = this then EscalonadoElement(LocalEscalonado.current)

private data class EscalonadoElement(
    val escalonado: Escalonado?,
) : ModifierNodeElement<EscalonadoNode>() {
    override fun create() = EscalonadoNode(escalonado)

    override fun update(node: EscalonadoNode) {
        node.escalonado = escalonado
    }
}

private class EscalonadoNode(
    var escalonado: Escalonado?,
) : Modifier.Node(),
    LayoutModifierNode {
    private var progreso by mutableFloatStateOf(1f)

    override fun onAttach() {
        val retraso = escalonado?.turno() ?: return
        progreso = 0f
        coroutineScope.launch {
            if (retraso > 0) delay(retraso)
            animate(0f, 1f, animationSpec = Motion.smooth(Motion.THRESHOLD_SCALE_ALPHA)) { valor, _ -> progreso = valor }
            progreso = 1f
        }
    }

    override fun onDetach() {
        progreso = 1f
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        val distancia = DESPLAZAMIENTO.toPx()
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val p = progreso.coerceIn(0f, 1f)
                alpha = p
                translationY = (1f - p) * distancia
            }
        }
    }
}
