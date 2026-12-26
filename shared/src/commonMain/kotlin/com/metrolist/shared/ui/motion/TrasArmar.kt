/*
 * Copyright (C) 2026 GeoL — G-Flow
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.motion

import androidx.compose.animation.core.AnimationVector
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.AnimationVector2D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.VectorizedFiniteAnimationSpec

/** Lo que tarda en armarse el primer cuadro de una pantalla (20-36 ms medidos), con algo de margen. */
const val ESPERA_ARMADO_MS = 48

/**
 * La misma animación, pero quieta mientras se arma la pantalla. El reloj corre desde el cuadro en que se
 * arma: sin la espera, al terminar ya se había recorrido más del 10 % y se veía como un salto.
 *
 * Si se interrumpe un movimiento en marcha no espera: sigue con la velocidad que traía.
 */
fun <T> FiniteAnimationSpec<T>.trasArmar(): FiniteAnimationSpec<T> = TrasArmar(this)

private data class TrasArmar<T>(
    val base: FiniteAnimationSpec<T>,
) : FiniteAnimationSpec<T> {
    override fun <V : AnimationVector> vectorize(converter: TwoWayConverter<T, V>): VectorizedFiniteAnimationSpec<V> =
        TrasArmarVectorizada(base.vectorize(converter))
}

private class TrasArmarVectorizada<V : AnimationVector>(
    private val base: VectorizedFiniteAnimationSpec<V>,
) : VectorizedFiniteAnimationSpec<V> {
    override fun getValueFromNanos(
        playTimeNanos: Long,
        initialValue: V,
        targetValue: V,
        initialVelocity: V,
    ): V = base.getValueFromNanos(tiempo(playTimeNanos, initialVelocity), initialValue, targetValue, initialVelocity)

    override fun getVelocityFromNanos(
        playTimeNanos: Long,
        initialValue: V,
        targetValue: V,
        initialVelocity: V,
    ): V = base.getVelocityFromNanos(tiempo(playTimeNanos, initialVelocity), initialValue, targetValue, initialVelocity)

    override fun getDurationNanos(
        initialValue: V,
        targetValue: V,
        initialVelocity: V,
    ): Long = espera(initialVelocity) + base.getDurationNanos(initialValue, targetValue, initialVelocity)

    private fun tiempo(
        playTimeNanos: Long,
        initialVelocity: V,
    ) = (playTimeNanos - espera(initialVelocity)).coerceAtLeast(0L)

    private fun espera(velocidad: V): Long {
        val quieta =
            when (velocidad) {
                is AnimationVector1D -> velocidad.value == 0f
                is AnimationVector2D -> velocidad.v1 == 0f && velocidad.v2 == 0f
                else -> true
            }
        return if (quieta) ESPERA_ARMADO_MS * 1_000_000L else 0L
    }
}
