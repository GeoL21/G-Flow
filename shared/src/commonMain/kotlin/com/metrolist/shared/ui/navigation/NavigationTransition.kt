/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.navigation

import androidx.compose.animation.core.snap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import com.metrolist.shared.ui.motion.Motion
import com.metrolist.shared.ui.motion.trasArmar
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.unit.Dp

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalNavSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

class NavOverlayCoordinates {
    var coordinates: LayoutCoordinates? = null
    var contentCoordinates: LayoutCoordinates? = null

    val radii = mutableStateMapOf<String, Dp>()
}

val LocalNavOverlayCoordinates = staticCompositionLocalOf<NavOverlayCoordinates?> { null }

val LocalNavVisibilityScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

@Immutable
class NavigationMotion internal constructor(
    private val scheme: MotionScheme,
    val enabled: Boolean = true,
) {
    internal val effectsSpec = scheme.fastEffectsSpec<Float>()
    internal val spatialSpec = scheme.fastSpatialSpec<Float>()

    val popupEnter: EnterTransition
        get() = if (enabled) fadeIn(effectsSpec) + scaleIn(spatialSpec, initialScale = 0.8f) else EnterTransition.None
    val popupExit: ExitTransition
        get() = if (enabled) fadeOut(effectsSpec) else ExitTransition.None

    fun transition(
        pattern: NavigationPattern = NavigationPattern.Default,
        isPop: Boolean = false,
        origin: TransformOrigin = TransformOrigin.Center,
        gesture: Boolean = false,
    ): ContentTransform =
        if (!enabled) {
            EnterTransition.None togetherWith ExitTransition.None
        } else if (pattern == NavigationPattern.Expressive) {
            val spatial = Motion.scheme.defaultSpatialSpec<Float>().let { if (gesture) it else it.trasArmar() }
            val effects = if (gesture) effectsSpec else effectsSpec.trasArmar()
            val enterScale = if (!isPop) 0.8f else 0.96f
            val exitScale = if (isPop) 0.8f else 0.96f
            (scaleIn(spatial, initialScale = enterScale, transformOrigin = origin) + fadeIn(effects))
                .togetherWith(scaleOut(spatial, targetScale = exitScale, transformOrigin = origin) + fadeOut(effects))
        } else {
            // G-Flow (Fase 2, parte C): empujar y regresar como en iOS. La pantalla nueva entra
            // desde la derecha y la de abajo se corre un tercio a la izquierda. Durante el gesto de
            // atrás todo va lineal para que la pantalla siga al dedo 1:1; al soltar, el avance
            // restante lo anima PushPop (ver PredictiveNavigationContent).
            val slide: FiniteAnimationSpec<IntOffset> =
                if (gesture) tween(GESTURE_SPAN_MS, easing = LinearEasing) else Motion.pushPop(IntOffset(1, 1)).trasArmar()
            val fade: FiniteAnimationSpec<Float> =
                if (gesture) tween(GESTURE_SPAN_MS, easing = LinearEasing) else Motion.smoothEffect<Float>().trasArmar()
            if (isPop) {
                (slideInHorizontally(slide) { -it / 3 } + fadeIn(fade))
                    .togetherWith(slideOutHorizontally(slide) { it })
            } else {
                slideInHorizontally(slide) { it }
                    .togetherWith(slideOutHorizontally(slide) { -it / 3 } + fadeOut(fade))
            }.apply { targetContentZIndex = if (isPop) -1f else 1f }
        }

    /**
     * G-Flow: cambio de pestaña. La anterior se va rápido (90 ms) y la nueva aparece con un
     * fundido corto, así nunca se ven las dos a la vez.
     */
    fun tabTransition(): ContentTransform =
        if (enabled) {
            // G-Flow: como en las pestañas de iOS/Pixel, el cambio es casi instantáneo. La pestaña nueva
            // se arma desde cero (hasta ~90 ms en el primer cuadro): una animación larga se cortaba
            // a la mitad y se veía a saltos. La anterior se oculta al instante (sin superponerse) y
            // la nueva entra con un fundido corto que empieza casi opaco.
            fadeIn(tween(Motion.FADE_MS, easing = Motion.EaseOut), initialAlpha = TAB_INITIAL_ALPHA)
                .togetherWith(fadeOut(snap()))
        } else {
            EnterTransition.None togetherWith ExitTransition.None
        }

    fun predictiveBackTransition(
        pattern: NavigationPattern = NavigationPattern.Default,
        origin: TransformOrigin = TransformOrigin.Center,
    ): ContentTransform = transition(pattern, isPop = true, origin = origin, gesture = true)
}

private const val GESTURE_SPAN_MS = 300
private const val TAB_INITIAL_ALPHA = 0.85f

@Composable
fun rememberNavigationMotion(): NavigationMotion {
    val scheme = MaterialTheme.motionScheme
    val scale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    return remember(scheme, scale) { NavigationMotion(scheme, scale > 0f) }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun NavSharedTransitionLayout(
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable () -> Unit,
) {
    val parent = LocalNavSharedTransitionScope.current
    val parentOverlay = LocalNavOverlayCoordinates.current
    if (parent != null) {
        Box(modifier.onPlaced { parentOverlay?.contentCoordinates = it }, contentAlignment = contentAlignment) { content() }
        return
    }
    val overlay = remember { NavOverlayCoordinates() }
    SharedTransitionLayout(modifier) {
        CompositionLocalProvider(
            LocalNavSharedTransitionScope provides this,
            LocalNavOverlayCoordinates provides overlay,
        ) {
            Box(
                Modifier.fillMaxSize().resetPopupSource(LocalNavigationContainerState.current).onPlaced { overlay.coordinates = it },
                contentAlignment = contentAlignment,
            ) { content() }
        }
    }
}

@Composable
fun NavigationTransition(
    route: Screen,
    content: @Composable (Screen) -> Unit,
) {
    val savedState = rememberSaveableStateHolder()
    val containers = LocalNavigationContainerState.current
    val navigator = LocalNavigator.current
    NavSharedTransitionLayout {
        PredictiveNavigationContent(
            targetState = route,
            previousState = navigator.previousRoute ?: route,
            backEnabled = navigator.canGoBack,
            onBack = { navigator.goBack() },
            modifier = Modifier.fillMaxSize(),
            isPop = containers?.change?.isPop == true,
            pattern = { source, destination -> containers?.pagePattern(source, destination) ?: navigationPattern(source, destination) },
            origin = { containers?.pageOrigin(it) ?: TransformOrigin.Center },
        ) { destination ->
            NavigationDestination(destination, this) {
                savedState.SaveableStateProvider(destination.toString()) { content(destination) }
            }
        }
    }
}

@Composable
fun NavigationContentProvider(
    vararg values: ProvidedValue<*>,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(*values) { NavSharedTransitionLayout(content = content) }
}
