/*
 * G-Flow — Software desarrollado por GeoL, basado en el trabajo de Darwin (Elegant).
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.metrolist.shared.ui.theme.rememberReducedMotion

/**
 * Movimiento de G-Flow: resortes estilo iOS 27 (skill animaciones-ios27). Es el ÚNICO lugar con
 * números de animación de la interfaz.
 *
 * Fórmulas (masa 1): stiffness = (2π / duration)², dampingRatio = 1 − bounce.
 *
 * Quedan fuera, a propósito, las animaciones que siguen al TIEMPO y no a la interfaz: letras
 * sincronizadas palabra por palabra, marquesinas, giros continuos, brillos y fondos ambientales.
 * Sus duraciones salen de la canción o del efecto, no de un resorte.
 */
object Motion {
    // ── Resortes (stiffness, dampingRatio) ──────────────────────────────────────────────
    private const val SMOOTH_K = 157.91f // .smooth: 0.50 s, sin rebote
    private const val SNAPPY_K = 157.91f // .snappy: 0.50 s, bounce 0.15
    private const val SNAPPY_Z = 0.85f
    private const val BOUNCY_K = 157.91f // .bouncy: 0.50 s, bounce 0.30
    private const val BOUNCY_Z = 0.70f
    private const val INTERACTIVE_K = 1754.60f // .interactiveSpring: soltar un arrastre
    private const val INTERACTIVE_Z = 0.86f
    private const val PUSH_POP_K = 438.65f // cambio de pantalla: 0.30 s
    private const val SWIPE_RELEASE_K = 438.65f
    private const val SWIPE_RELEASE_Z = 0.85f
    private const val PANEL_K = 322.27f // hoja inferior suave: 0.35 s
    private const val SHEET_DRAG_K = 180.00f // hoja arrastrable (iOS medido)
    private const val SHEET_DRAG_Z = 0.924f
    private const val ISLAND_EXPAND_K = 246.74f // portada al pausar o cambiar de estilo: 0.40 s, bounce 0.20
    private const val ISLAND_EXPAND_Z = 0.80f
    private const val CONTEXT_MENU_K = 180.00f // menú contextual (iOS medido)
    private const val CONTEXT_MENU_Z = 0.775f
    private const val ALERT_K = 180.00f // alertas (iOS medido)
    private const val ALERT_Z = 0.656f
    private const val MICRO_K = 631.65f // microinteracción: 0.25 s, bounce 0.15
    private const val MICRO_Z = 0.85f
    private const val BUTTON_K = 986.96f // toque de botón: 0.20 s, bounce 0.10
    private const val BUTTON_Z = 0.90f
    private const val SUCCESS_POP_K = 986.96f
    private const val SUCCESS_POP_Z = 0.80f
    private const val NO_BOUNCE = 1f

    // ── Umbrales de corte ──────────────────────────────────────────────────────────────
    /** Escala y opacidad: el resorte se da por terminado a 0.002 del destino. */
    const val THRESHOLD_SCALE_ALPHA = 0.002f

    /** Posición y tamaño: 1 px. */
    const val THRESHOLD_POSITION_PX = 1f

    // ── Tacto ──────────────────────────────────────────────────────────────────────────
    /** Distancia antes de que un arrastre empiece a seguir al dedo. */
    const val TOUCH_SLOP_DP = 10f

    /** Inercia normal (0.99 = rápida). */
    const val DECELERATION_RATE = 0.998f
    const val DECELERATION_RATE_FAST = 0.99f

    /** Efecto liga: b = (1 − 1 / (x · C / d + 1)) · d. */
    const val RUBBER_BAND_C = 0.55f

    // ── Tiempos (solo lo que no se arrastra) ───────────────────────────────────────────
    const val FADE_MS = 150
    const val MENU_EXIT_MS = 200
    const val TOUCH_HIGHLIGHT_MS = 200

    /** Fundido entre el fondo difuminado de una canción y el de la siguiente. */
    const val BACKDROP_FADE_MS = 600

    /** Escalonado de listas: por elemento (pocos) y por fila (cuadrículas grandes). */
    const val STAGGER_ITEM_MS = 60
    const val STAGGER_ROW_MS = 30

    /** Botón tocado: se hunde a esta escala. */
    const val BUTTON_PRESSED_SCALE = 0.92f

    val EaseOut: Easing = CubicBezierEasing(0f, 0f, 0.58f, 1f)
    val EaseInOut: Easing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

    /**
     * true cuando el sistema tiene las animaciones apagadas: todos los resortes pasan a un
     * fundido de [FADE_MS]. Lo actualiza [rememberMotionScheme].
     */
    var reduced by mutableStateOf(false)
        internal set

    private fun <T> resorte(
        stiffness: Float,
        dampingRatio: Float,
        visibilityThreshold: T?,
    ): FiniteAnimationSpec<T> =
        if (reduced) {
            tween(FADE_MS, easing = EaseOut)
        } else {
            spring(dampingRatio = dampingRatio, stiffness = stiffness, visibilityThreshold = visibilityThreshold)
        }

    fun <T> smooth(visibilityThreshold: T? = null) = resorte(SMOOTH_K, NO_BOUNCE, visibilityThreshold)

    fun <T> snappy(visibilityThreshold: T? = null) = resorte(SNAPPY_K, SNAPPY_Z, visibilityThreshold)

    fun <T> bouncy(visibilityThreshold: T? = null) = resorte(BOUNCY_K, BOUNCY_Z, visibilityThreshold)

    fun <T> interactive(visibilityThreshold: T? = null) = resorte(INTERACTIVE_K, INTERACTIVE_Z, visibilityThreshold)

    fun <T> pushPop(visibilityThreshold: T? = null) = resorte(PUSH_POP_K, NO_BOUNCE, visibilityThreshold)

    fun <T> swipeRelease(visibilityThreshold: T? = null) = resorte(SWIPE_RELEASE_K, SWIPE_RELEASE_Z, visibilityThreshold)

    fun <T> panel(visibilityThreshold: T? = null) = resorte(PANEL_K, NO_BOUNCE, visibilityThreshold)

    fun <T> sheetDrag(visibilityThreshold: T? = null) = resorte(SHEET_DRAG_K, SHEET_DRAG_Z, visibilityThreshold)

    fun <T> islandExpand(visibilityThreshold: T? = null) = resorte(ISLAND_EXPAND_K, ISLAND_EXPAND_Z, visibilityThreshold)

    fun <T> contextMenu(visibilityThreshold: T? = null) = resorte(CONTEXT_MENU_K, CONTEXT_MENU_Z, visibilityThreshold)

    fun <T> alert(visibilityThreshold: T? = null) = resorte(ALERT_K, ALERT_Z, visibilityThreshold)

    fun <T> micro(visibilityThreshold: T? = null) = resorte(MICRO_K, MICRO_Z, visibilityThreshold)

    fun <T> button(visibilityThreshold: T? = null) = resorte(BUTTON_K, BUTTON_Z, visibilityThreshold)

    fun <T> successPop(visibilityThreshold: T? = null) = resorte(SUCCESS_POP_K, SUCCESS_POP_Z, visibilityThreshold)

    /** Variante sin rebote de un resorte: para colores y opacidad, que no deben pasarse del destino. */
    fun <T> smoothEffect(visibilityThreshold: T? = null) = resorte(PUSH_POP_K, NO_BOUNCE, visibilityThreshold)

    /** Fundido de contenido al aparecer: 150 ms easeOut. */
    fun <T> fadeIn(): FiniteAnimationSpec<T> = tween(FADE_MS, easing = EaseOut)

    /** Salida de menú o contenido: 200 ms easeInOut. */
    fun <T> fadeOut(): FiniteAnimationSpec<T> = tween(MENU_EXIT_MS, easing = EaseInOut)

    /** Esquema de Material 3 con los resortes de iOS: lo usan todos los componentes de la app. */
    val scheme: MotionScheme =
        object : MotionScheme {
            override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = pushPop()

            override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = button()

            override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = smooth()

            override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = smoothEffect()

            override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = resorte(BUTTON_K, NO_BOUNCE, null)

            override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = smooth()
        }

    /** El mismo esquema con SheetDrag: para las hojas inferiores del reproductor. */
    val sheetScheme: MotionScheme =
        object : MotionScheme by scheme {
            override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = sheetDrag()
        }

    /** Fundido del fondo difuminado; con las animaciones apagadas dura [FADE_MS]. */
    fun <T> backdropFade(): FiniteAnimationSpec<T> = tween(if (reduced) FADE_MS else BACKDROP_FADE_MS, easing = EaseOut)
}

/** Devuelve el esquema de movimiento de G-Flow y mantiene [Motion.reduced] al día. */
@Composable
fun rememberMotionScheme(): MotionScheme {
    val reduced = rememberReducedMotion()
    SideEffect { Motion.reduced = reduced }
    return Motion.scheme
}
