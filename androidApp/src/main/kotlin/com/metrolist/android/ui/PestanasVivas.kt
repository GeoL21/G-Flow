/*
 * Copyright (C) 2026 GeoL — G-Flow
 * Basado en RetainedRootNavDisplay de Metrolist Project & MetroSpot Contributors (GPL-3.0)
 * Licencia: GPL-3.0
 */

package com.metrolist.android.ui

import android.content.ComponentCallbacks2
import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusGroup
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
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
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
import com.metrolist.shared.ui.motion.Motion
import com.metrolist.shared.ui.navigation.LocalRootContentActive
import com.metrolist.shared.ui.navigation.NavigationState
import com.metrolist.shared.ui.navigation.Screen
import com.metrolist.shared.ui.navigation.rememberNavigationMotion

private const val CLAVE_PESTANAS = "gflow_pestanas"
private const val ALFA_INICIAL = 0.85f

/**
 * Una sola entrada de navegación para todas las pestañas. Las que ya se abrieron quedan armadas y
 * ocultas, así cambiar de pestaña no reconstruye la pantalla (costaba entre 34 y 61 ms en un cuadro).
 */
@Composable
internal fun rememberEntradaPestanas(
    navigationState: NavigationState,
    entryProvider: (NavKey) -> NavEntry<NavKey>,
): NavEntry<NavKey> {
    // Vive fuera de la entrada: conserva el scroll cuando un álbum o artista tapa las pestañas.
    val estados = rememberSaveableStateHolder()
    return remember(navigationState, entryProvider, estados) {
        NavEntry<NavKey>(
            key = navigationState.startRoute,
            contentKey = CLAVE_PESTANAS,
            metadata = navTabMetadata,
        ) { PestanasVivas(navigationState, entryProvider, estados) }
    }
}

@Composable
private fun PestanasVivas(
    navigationState: NavigationState,
    entryProvider: (NavKey) -> NavEntry<NavKey>,
    estados: SaveableStateHolder,
) {
    val actual = navigationState.topLevelRoute
    var abiertas by remember { mutableStateOf(listOf(actual)) }
    val armadas = if (actual in abiertas) abiertas else abiertas + actual
    SideEffect { if (abiertas != armadas) abiertas = armadas }
    SoltarConPocaMemoria { abiertas = listOf(navigationState.topLevelRoute) }

    armadas.forEach { raiz ->
        key(raiz) {
            val activa = raiz == actual
            val entrada = remember(entryProvider) { entryProvider(raiz) }
            val ciclo = rememberLifecycleOwner(maxLifecycle = if (activa) Lifecycle.State.RESUMED else Lifecycle.State.CREATED)
            CompositionLocalProvider(LocalLifecycleOwner provides ciclo, LocalRootContentActive provides activa) {
                estados.SaveableStateProvider(raiz.toString()) {
                    Pestana(activa = activa, primera = armadas.size == 1) { entrada.Content() }
                }
            }
        }
    }
}

@Composable
private fun Pestana(
    activa: Boolean,
    primera: Boolean,
    contenido: @Composable () -> Unit,
) {
    val animada = rememberNavigationMotion().enabled
    // Nace ya con el alfa inicial: el primer cuadro nunca sale opaco y luego parpadea.
    val alfa = remember(activa) { Animatable(if (activa && animada && !primera) ALFA_INICIAL else 1f) }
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
        val hijos = if (activa) medibles.map { it.measure(limites) } else emptyList()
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
