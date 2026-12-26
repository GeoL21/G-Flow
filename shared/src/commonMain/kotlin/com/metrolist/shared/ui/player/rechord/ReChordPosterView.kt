/*
 * Copyright (C) 2026 ReChord / BitChord / Mochy Music / Auris Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Rehecho por GeoL en 2026 para G-Flow (Póster con arco)
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.player.rechord

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.gflow_album_name
import com.metrolist.shared.generated.resources.gflow_lyrics_loading
import com.metrolist.shared.generated.resources.gflow_lyrics_none
import com.metrolist.shared.generated.resources.gflow_next_song
import com.metrolist.shared.generated.resources.gflow_song_progress
import com.metrolist.shared.ui.motion.Motion
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.roundToInt

private const val PARTE_PORTADA = 0.38f
private val ALTO_ARCO = 120.dp
private val SOBRESALE_ARCO = 26.dp
private val ZONA_TOQUE_ARCO = 32.dp
private const val ESPERA_BUSQUEDA_MS = 800L
private val ALTO_PANTALLA_BAJA = 690.dp

/** Póster con arco: portada arriba, progreso en arco sobre su borde y letra sincronizada. */
@Composable
internal fun PosterConArco(
    datos: DatosReproductor,
    acciones: AccionesReproductor,
    deslizador: DeslizadorPortada,
    escala: () -> Float,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val pantallaBaja = maxHeight < ALTO_PANTALLA_BAJA
        val altoPortada = maxHeight * PARTE_PORTADA
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            Box(Modifier.fillMaxWidth().height(altoPortada)) {
                PortadaDeslizable(
                    datos = datos,
                    acciones = acciones,
                    deslizador = deslizador,
                    escala = escala,
                    desvanecerDesde = 0.45f,
                    modifier = Modifier.fillMaxSize(),
                )
                ArcoProgreso(
                    datos = datos,
                    alBuscar = acciones.buscar,
                    modifier = Modifier.align(Alignment.BottomCenter).offset(y = SOBRESALE_ARCO),
                )
            }
            LetraPoster(
                datos = datos,
                alAbrir = acciones.letra,
                siguientes = if (pantallaBaja) 1 else 2,
                modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 34.dp),
            )
            Cabecera(datos, acciones)
            FilaControles(datos, acciones)
            PildoraInferior(datos, acciones)
        }
    }
}

/** Curva cuadrática del arco: sube hacia la derecha, como en el diseño. */
private class CurvaArco(
    ancho: Float,
    densidad: Float,
) {
    val inicio = Offset(18f * densidad, 96f * densidad)
    val control = Offset(ancho * 0.6f, 92f * densidad)
    val fin = Offset(ancho - 18f * densidad, 26f * densidad)

    fun punto(u: Float): Offset = lerp(lerp(inicio, control, u), lerp(control, fin, u), u)

    /** Avance que corresponde a una posición horizontal del dedo. */
    fun avanceEn(x: Float): Float {
        var bajo = 0f
        var alto = 1f
        repeat(18) {
            val medio = (bajo + alto) / 2f
            if (punto(medio).x < x) bajo = medio else alto = medio
        }
        return bajo
    }

    /** Tramo desde el inicio hasta [u], sin repartir la curva en segmentos. */
    fun trazar(
        camino: Path,
        u: Float,
    ) {
        camino.rewind()
        camino.moveTo(inicio.x, inicio.y)
        val c = lerp(inicio, control, u)
        val p = punto(u)
        camino.quadraticTo(c.x, c.y, p.x, p.y)
    }
}

private fun DrawScope.textoConContorno(
    texto: TextLayoutResult,
    posicion: Offset,
    color: Color,
) {
    drawText(
        texto,
        Color.Black.copy(alpha = 0.55f),
        posicion,
        drawStyle = Stroke(width = 3.dp.toPx(), join = StrokeJoin.Round),
    )
    // El trazo del contorno se queda en el texto medido: hay que pedir el relleno a propósito.
    drawText(texto, color, posicion, drawStyle = Fill)
}

@Composable
private fun ArcoProgreso(
    datos: DatosReproductor,
    alBuscar: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val densidad = LocalDensity.current.density
    val buscarActual by rememberUpdatedState(alBuscar)
    val progresoActual by rememberUpdatedState(datos.progreso)
    var arrastre by remember { mutableStateOf<Float?>(null) }
    // Al soltar se muestra el punto elegido hasta que la canción lo alcanza.
    var pendiente by remember { mutableStateOf<Float?>(null) }
    LaunchedEffect(pendiente) {
        if (pendiente != null) {
            delay(ESPERA_BUSQUEDA_MS)
            pendiente = null
        }
    }

    fun mostrado(): Float {
        val actual = progresoActual().coerceIn(0f, 1f)
        return arrastre ?: pendiente?.takeIf { abs(it - actual) > 0.01f } ?: actual
    }
    val anunciado by remember { derivedStateOf { (mostrado() * 100f).roundToInt() / 100f } }
    val medidor = rememberTextMeasurer()
    val estilo = LocalTextStyle.current.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium)
    val descripcion = stringResource(Res.string.gflow_song_progress)
    val paleta = datos.paleta
    val marcas = datos.marcas

    Spacer(
        modifier
            .fillMaxWidth()
            .height(ALTO_ARCO)
            .semantics {
                contentDescription = descripcion
                progressBarRangeInfo = ProgressBarRangeInfo(anunciado, 0f..1f)
                if (!datos.enVivo) {
                    setProgress { destino ->
                        buscarActual(destino.coerceIn(0f, 1f))
                        true
                    }
                }
            }.then(
                if (datos.enVivo) {
                    Modifier
                } else {
                    Modifier.pointerInput(Unit) {
                        val umbral = Motion.TOUCH_SLOP_DP.dp.toPx()
                        val zona = ZONA_TOQUE_ARCO.toPx()
                        awaitEachGesture {
                            val toque = awaitFirstDown(requireUnconsumed = false)
                            val curva = CurvaArco(size.width.toFloat(), densidad)
                            // Fuera de la franja del arco, el gesto es de la portada.
                            if (abs(toque.position.y - curva.punto(curva.avanceEn(toque.position.x)).y) > zona) return@awaitEachGesture
                            toque.consume()
                            var ultimo = toque.position
                            var cancelado = false
                            while (true) {
                                val cambio = awaitPointerEvent().changes.firstOrNull { it.id == toque.id }
                                if (cambio == null) {
                                    cancelado = true
                                    break
                                }
                                ultimo = cambio.position
                                if (!cambio.pressed) {
                                    cambio.consume()
                                    break
                                }
                                val dx = ultimo.x - toque.position.x
                                val dy = ultimo.y - toque.position.y
                                if (arrastre == null && abs(dy) > umbral && abs(dy) > abs(dx)) {
                                    cancelado = true
                                    break
                                }
                                if (arrastre != null || abs(dx) > umbral) {
                                    arrastre = curva.avanceEn(ultimo.x)
                                    cambio.consume()
                                }
                            }
                            if (!cancelado) {
                                val destino = curva.avanceEn(ultimo.x)
                                pendiente = destino
                                buscarActual(destino)
                            }
                            arrastre = null
                        }
                    }
                },
            ).graphicsLayer()
            .drawWithCache {
                val curva = CurvaArco(size.width, densidad)
                val completo = Path().also { curva.trazar(it, 1f) }
                val activo = Path()
                val sombra = Stroke(12.dp.toPx(), cap = StrokeCap.Round)
                val trazo = Stroke(7.dp.toPx(), cap = StrokeCap.Round)
                val total = medidor.measure(datos.duracion, estilo)
                val calidad = datos.calidad?.let { medidor.measure(it, estilo.copy(fontSize = 13.sp)) }
                val margen = 18.dp.toPx()
                val baseTiempo = 106.dp.toPx()
                onDrawBehind {
                    val u = mostrado()
                    drawPath(completo, Color.Black.copy(alpha = 0.28f), style = sombra)
                    drawPath(completo, Color.White.copy(alpha = 0.42f), style = trazo)
                    curva.trazar(activo, u)
                    drawPath(activo, paleta.accent, style = trazo)
                    for (marca in marcas) drawCircle(marca.color, 4.dp.toPx(), curva.punto(marca.fraction))
                    drawCircle(paleta.accent, 9.dp.toPx(), curva.punto(u))
                    textoConContorno(medidor.measure(datos.tiempo(), estilo), Offset(margen, baseTiempo), paleta.onBackground)
                    textoConContorno(total, Offset(size.width - margen - total.size.width, 46.dp.toPx()), paleta.onBackground)
                    calidad?.let {
                        textoConContorno(it, Offset(size.width - margen - it.size.width, baseTiempo), paleta.onBackgroundMuted)
                    }
                }
            },
    )
}

/** Línea activa grande y las que siguen, atenuadas. Al cambiar de línea suben con Panel. */
@Composable
private fun LetraPoster(
    datos: DatosReproductor,
    alAbrir: () -> Unit,
    siguientes: Int,
    modifier: Modifier = Modifier,
) {
    val letra = datos.letra
    val paleta = datos.paleta
    val desplazamiento = remember { Animatable(0f) }
    val primera = remember { arrayOf<Any?>(null) }
    val salto = with(LocalDensity.current) { 30.dp.toPx() }
    LaunchedEffect(datos.idCancion, letra.indice) {
        val clave = datos.idCancion to letra.indice
        if (primera[0] != null && primera[0] != clave && !Motion.reduced) {
            desplazamiento.snapTo(salto)
            desplazamiento.animateTo(0f, Motion.panel(Motion.THRESHOLD_POSITION_PX))
        }
        primera[0] = clave
    }
    val lineas =
        if (letra.lineas.isNotEmpty()) {
            letra.lineas
        } else {
            listOfNotNull(
                stringResource(if (letra.cargando) Res.string.gflow_lyrics_loading else Res.string.gflow_lyrics_none),
                datos.album?.takeIf { it.isNotBlank() }?.let { stringResource(Res.string.gflow_album_name, it) },
                datos.siguiente?.takeIf { it.isNotBlank() }?.let { stringResource(Res.string.gflow_next_song, it) },
            )
        }
    Box(
        modifier
            .fillMaxHeight()
            .clipToBounds()
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = alAbrir)
            .padding(horizontal = MARGEN_LATERAL),
        contentAlignment = Alignment.CenterStart,
    ) {
        Column(
            modifier = Modifier.graphicsLayer { translationY = desplazamiento.value },
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (letra.lineas.isEmpty()) {
                Text(lineas.first(), color = paleta.onBackground, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
            } else {
                LineaActiva(letra.activa, datos.palabraActiva, paleta)
            }
            letra.secundaria?.takeIf { it.isNotBlank() && letra.lineas.isNotEmpty() }?.let {
                Text(it, color = paleta.onBackgroundMuted, fontSize = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            lineas.drop(1).take(siguientes).forEachIndexed { i, linea ->
                Text(
                    text = linea,
                    color = paleta.accent.copy(alpha = if (i == 0) 0.6f else 0.35f),
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Resaltado palabra por palabra: la activa brilla y las que faltan quedan atenuadas. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LineaActiva(
    linea: String,
    palabraActiva: () -> Int,
    paleta: ReChordPalette,
) {
    val palabras = remember(linea) { linea.trim().split(Regex("\\s+")).filter { it.isNotEmpty() } }
    val activa = palabraActiva()
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        palabras.forEachIndexed { i, palabra ->
            val color by animateColorAsState(
                targetValue = if (i <= activa) paleta.onBackground else paleta.onBackground.copy(alpha = 0.55f),
                animationSpec = Motion.fadeIn(),
                label = "colorPalabra",
            )
            val escala =
                animateFloatAsState(
                    targetValue = if (i == activa) 1.05f else 1f,
                    animationSpec = Motion.snappy(Motion.THRESHOLD_SCALE_ALPHA),
                    label = "escalaPalabra",
                )
            Text(
                text = palabra,
                color = color,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                modifier =
                    Modifier.graphicsLayer {
                        // Crece desde la izquierda para no salirse del margen al empezar una línea.
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        scaleX = escala.value
                        scaleY = escala.value
                    },
            )
        }
    }
}
