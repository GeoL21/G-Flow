/*
 * G-Flow — Software desarrollado por GeoL, basado en el trabajo de Darwin (Elegant).
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.motion

import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animate
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.OverscrollFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Velocity
import kotlin.math.abs
import kotlin.math.sign

/** Velocidad máxima (px/s, en espacio del dedo) con la que rebota una lista al chocar con el borde. */
private const val MAX_BOUNCE_VELOCITY = 2_500f

/**
 * Efecto liga de iOS para todas las listas (reemplaza el estiramiento de Android): al pasar del
 * borde el contenido se desplaza con resistencia, b = (1 − 1 / (x · 0.55 / d + 1)) · d, y al
 * soltar vuelve con el resorte SwipeRelease. Un lanzamiento que choca con el borde rebota.
 * Solo mueve una capa (sin redibujar la lista), así que es barato a 120 Hz.
 */
class RubberBandOverscrollFactory : OverscrollFactory {
    override fun createOverscrollEffect(): OverscrollEffect = RubberBandOverscroll()

    override fun equals(other: Any?): Boolean = other is RubberBandOverscrollFactory

    override fun hashCode(): Int = RubberBandOverscrollFactory::class.hashCode()
}

private class RubberBandOverscroll : OverscrollEffect {
    /** Cuánto se pasó el dedo del borde (sin resistencia). */
    private var raw by mutableStateOf(Offset.Zero)
    private var size = IntSize.Zero

    override val isInProgress: Boolean
        get() = raw != Offset.Zero

    private fun band(
        x: Float,
        d: Int,
    ): Float {
        if (x == 0f || d <= 0) return 0f
        val dim = d.toFloat()
        return (1f - 1f / (abs(x) * Motion.RUBBER_BAND_C / dim + 1f)) * dim * sign(x)
    }

    fun displacement(): Offset = Offset(band(raw.x, size.width), band(raw.y, size.height))

    private fun release(
        current: Float,
        delta: Float,
    ): Float =
        when {
            current > 0f && delta < 0f -> maxOf(delta, -current)
            current < 0f && delta > 0f -> minOf(delta, -current)
            else -> 0f
        }

    override fun applyToScroll(
        delta: Offset,
        source: NestedScrollSource,
        performScroll: (Offset) -> Offset,
    ): Offset {
        if (Motion.reduced || size == IntSize.Zero) {
            raw = Offset.Zero
            return performScroll(delta)
        }
        // 1) Si estaba estirada, el dedo primero la devuelve.
        val released = Offset(release(raw.x, delta.x), release(raw.y, delta.y))
        if (released != Offset.Zero) raw += released
        val remaining = delta - released
        // 2) Lo demás desplaza la lista (y a sus padres).
        val consumed = performScroll(remaining)
        val leftover = remaining - consumed
        // 3) Lo que sobra al arrastrar estira la liga. Los lanzamientos rebotan en applyToFling.
        return if (source == NestedScrollSource.UserInput && leftover != Offset.Zero) {
            raw += leftover
            delta
        } else {
            released + consumed
        }
    }

    override suspend fun applyToFling(
        velocity: Velocity,
        performFling: suspend (Velocity) -> Velocity,
    ) {
        if (Motion.reduced) {
            raw = Offset.Zero
            performFling(velocity)
            return
        }
        if (raw != Offset.Zero) {
            // Soltar estirada: vuelve a su lugar con la velocidad del dedo.
            settle(velocity)
            return
        }
        val left = performFling(velocity)
        if (left != Velocity.Zero) settle(left)
    }

    private suspend fun settle(velocity: Velocity) {
        val start = Offset(
            velocity.x.coerceIn(-MAX_BOUNCE_VELOCITY, MAX_BOUNCE_VELOCITY),
            velocity.y.coerceIn(-MAX_BOUNCE_VELOCITY, MAX_BOUNCE_VELOCITY),
        ) / Motion.RUBBER_BAND_C
        animate(
            typeConverter = Offset.VectorConverter,
            initialValue = raw,
            targetValue = Offset.Zero,
            initialVelocity = start,
            animationSpec = Motion.swipeRelease(Offset(Motion.THRESHOLD_POSITION_PX, Motion.THRESHOLD_POSITION_PX)),
        ) { value, _ -> raw = value }
        raw = Offset.Zero
    }

    override val node: DelegatableNode =
        object : Modifier.Node(), LayoutModifierNode {
            override fun MeasureScope.measure(
                measurable: Measurable,
                constraints: Constraints,
            ): MeasureResult {
                val placeable = measurable.measure(constraints)
                size = IntSize(placeable.width, placeable.height)
                return layout(placeable.width, placeable.height) {
                    // Se lee en la capa: mover la liga no recompone ni vuelve a medir.
                    placeable.placeWithLayer(0, 0) {
                        val d = displacement()
                        translationX = d.x
                        translationY = d.y
                    }
                }
            }
        }
}
