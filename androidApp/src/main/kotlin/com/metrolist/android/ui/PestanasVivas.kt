/*
 * Copyright (C) 2026 GeoL — G-Flow
 * Basado en RetainedRootNavDisplay de Metrolist Project & MetroSpot Contributors (GPL-3.0)
 * Licencia: GPL-3.0
 */

package com.metrolist.android.ui

import kotlinx.coroutines.delay
import com.metrolist.android.LocalMiniPlayerBottomInset
import android.content.ComponentCallbacks2
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.rememberLifecycleOwner
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneState
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.NavigationEventTransitionState.InProgress
import com.metrolist.shared.ui.motion.Motion
import com.metrolist.shared.ui.motion.trasArmar
import com.metrolist.shared.ui.navigation.LocalRootContentActive
import com.metrolist.shared.ui.navigation.NavigationState
import com.metrolist.shared.ui.navigation.Screen
import com.metrolist.shared.ui.navigation.rememberNavigationMotion

private const val CLAVE_PESTANAS = "gflow_pestanas"
private const val ALFA_INICIAL = 0.85f
private const val GESTO_MS = 300
private const val DESPERTAR_MS = 250L
private const val ESPACIO_MS = 600L

/** Alcance de animación de las pestañas, que viven debajo de NavDisplay y no dentro de él. */
internal val LocalAlcancePestanas = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

private class AlcancePestanas(
    override val transition: Transition<EnterExitState>,
) : AnimatedVisibilityScope

private val Scene<NavKey>.esPestanas: Boolean
    get() = entries.lastOrNull()?.contentKey == CLAVE_PESTANAS

/** Lugar transparente que ocupan las pestañas en NavDisplay; lo que se ve lo dibuja [CapaPestanas]. */
@Composable
internal fun rememberEntradaPestanas(navigationState: NavigationState): NavEntry<NavKey> =
    remember(navigationState) {
        NavEntry<NavKey>(
            key = navigationState.startRoute,
            contentKey = CLAVE_PESTANAS,
            metadata = navTabMetadata,
        ) { Box(Modifier.fillMaxSize()) }
    }

/**
 * Las pestañas ya abiertas, siempre armadas debajo de las pantallas de detalle. Cambiar de pestaña o
 * volver de un álbum no reconstruye nada (costaba entre 34 y 61 ms en un solo cuadro).
 *
 * Se mueve igual que las demás pantallas: un tercio a la izquierda y con fundido al abrir un detalle,
 * y de regreso al volver, siguiendo el dedo en el gesto atrás.
 */
@Composable
internal fun CapaPestanas(
    navigationState: NavigationState,
    entryProvider: (NavKey) -> NavEntry<NavKey>,
    sceneState: SceneState<NavKey>,
    gesto: NavigationEventTransitionState,
    modifier: Modifier = Modifier,
) {
    val alFrente = sceneState.currentScene.esPestanas
    val animada = rememberNavigationMotion().enabled
    val destino = if (alFrente) EnterExitState.Visible else EnterExitState.PostExit
    val estado = remember { SeekableTransitionState(destino) }
    val avance = (gesto as? InProgress)?.takeIf { !alFrente && sceneState.previousScenes.lastOrNull()?.esPestanas == true }
    val arrastrando = avance != null
    val progreso by rememberUpdatedState(avance?.latestEvent?.progress ?: 0f)
    LaunchedEffect(destino, arrastrando, animada) {
        when {
            !animada || navigationState.containers.change?.isTabSwitch == true && !arrastrando -> estado.snapTo(destino)
            arrastrando -> snapshotFlow { progreso }.collect { estado.seekTo(it, EnterExitState.Visible) }
            estado.currentState != estado.targetState -> estado.animateTo(destino, Motion.pushPop(Motion.THRESHOLD_SCALE_ALPHA))
            else -> estado.animateTo(destino)
        }
    }
    val transicion = rememberTransition(estado, label = "pestanas")
    val alcance = remember(transicion) { AlcancePestanas(transicion) }
    val salida =
        transicion.animateFloat(
            transitionSpec = {
                if (arrastrando) tween(GESTO_MS, easing = LinearEasing) else Motion.pushPop(Motion.THRESHOLD_SCALE_ALPHA).trasArmar()
            },
            label = "salidaPestanas",
        ) { if (it == EnterExitState.Visible) 0f else 1f }
    val visible = estado.currentState == EnterExitState.Visible || estado.targetState == EnterExitState.Visible
    // La pestaña se entera de que se ocultó cuando la animación terminó, y de que volvió un momento
    // después, ya quieta: ese aviso la hace recomponerse y en movimiento costaba varios cuadros.
    val quieta = estado.currentState == EnterExitState.Visible
    var asentada by remember { mutableStateOf(quieta) }
    LaunchedEffect(quieta) {
        if (quieta && !asentada) delay(DESPERTAR_MS)
        asentada = quieta
    }
    // El espacio inferior de los detalles es otro (sin barra). Las pestañas conservan el suyo.
    val espacio = LocalMiniPlayerBottomInset.current
    var espacioPestanas by remember { mutableStateOf(espacio) }
    LaunchedEffect(alFrente, espacio) {
        if (alFrente) {
            delay(ESPACIO_MS)
            espacioPestanas = espacio
        }
    }

    CompositionLocalProvider(LocalAlcancePestanas provides alcance, LocalMiniPlayerBottomInset provides espacioPestanas) {
        Box(
            modifier.fillMaxSize().graphicsLayer {
                translationX = -size.width / 3f * salida.value
                alpha = 1f - salida.value
            },
        ) { PestanasVivas(navigationState, entryProvider, visible = visible, alFrente = alFrente, asentada = asentada) }
    }
}

@Composable
private fun PestanasVivas(
    navigationState: NavigationState,
    entryProvider: (NavKey) -> NavEntry<NavKey>,
    visible: Boolean,
    alFrente: Boolean,
    asentada: Boolean,
) {
    val estados = rememberSaveableStateHolder()
    val actual = navigationState.topLevelRoute
    var abiertas by remember { mutableStateOf(emptyList<Screen>()) }
    val armadas = if (!visible || actual in abiertas) abiertas else abiertas + actual
    SideEffect { if (abiertas != armadas) abiertas = armadas }
    val visibleAhora by rememberUpdatedState(visible)
    SoltarConPocaMemoria { abiertas = if (visibleAhora) listOf(navigationState.topLevelRoute) else emptyList() }

    armadas.forEach { raiz ->
        key(raiz) {
            val elegida = raiz == actual
            val activa = elegida && asentada
            val entrada = remember(entryProvider) { entryProvider(raiz) }
            val ciclo = rememberLifecycleOwner(maxLifecycle = if (activa) Lifecycle.State.RESUMED else Lifecycle.State.CREATED)
            CompositionLocalProvider(LocalLifecycleOwner provides ciclo, LocalRootContentActive provides activa) {
                estados.SaveableStateProvider(raiz.toString()) {
                    // La elegida sigue medida y en su sitio debajo del detalle (transparente): volver no la recoloca.
                    Pestana(elegida = elegida, visible = elegida, activa = elegida && alFrente, primera = armadas.size == 1) {
                        entrada.Content()
                    }
                }
            }
        }
    }
}

@Composable
private fun Pestana(
    elegida: Boolean,
    visible: Boolean,
    activa: Boolean,
    primera: Boolean,
    contenido: @Composable () -> Unit,
) {
    val animada = rememberNavigationMotion().enabled
    // Nace ya con el alfa inicial: el primer cuadro nunca sale opaco y luego parpadea.
    val alfa = remember(elegida) { Animatable(if (elegida && animada && !primera) ALFA_INICIAL else 1f) }
    LaunchedEffect(alfa) { alfa.animateTo(1f, tween(Motion.FADE_MS, easing = Motion.EaseOut)) }
    Layout(
        content = contenido,
        modifier =
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = alfa.value }
                .then(if (activa) Modifier else Modifier.clearAndSetSemantics { })
                .onPreviewKeyEvent { !activa }
                .focusProperties { canFocus = activa }
                .focusGroup(),
    ) { medibles, limites ->
        // Oculta no se mide, no se coloca, no se dibuja ni recibe toques.
        val hijos = if (visible) medibles.map { it.measure(limites) } else emptyList()
        layout(limites.maxWidth, limites.maxHeight) { hijos.forEach { it.place(0, 0) } }
    }
}

/** Si Android avisa que falta memoria, quedan solo la pestaña visible y su posición guardada. */
@Composable
private fun SoltarConPocaMemoria(soltar: () -> Unit) {
    val accion by rememberUpdatedState(soltar)
    val context = LocalContext.current.applicationContext
    DisposableEffect(context) {
        val aviso =
            object : ComponentCallbacks2 {
                @Suppress("DEPRECATION")
                override fun onTrimMemory(level: Int) {
                    // UI_HIDDEN llega siempre al salir de la app: no significa que falte memoria.
                    if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW && level != ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) accion()
                }

                @Deprecated("Lo exige ComponentCallbacks antes de la API 34")
                override fun onLowMemory() = accion()

                override fun onConfigurationChanged(newConfig: Configuration) = Unit
            }
        context.registerComponentCallbacks(aviso)
        onDispose { context.unregisterComponentCallbacks(aviso) }
    }
}
