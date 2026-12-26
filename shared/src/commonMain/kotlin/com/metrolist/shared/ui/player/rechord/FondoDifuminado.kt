/*
 * G-Flow — Software desarrollado por GeoL, basado en el trabajo de Darwin (Elegant).
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.ui.player.rechord

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.size.Scale
import com.metrolist.shared.ui.motion.Motion
import com.metrolist.shared.ui.utils.configurePreparedArtwork
import com.metrolist.shared.ui.utils.pixelsToImageBitmap
import com.metrolist.shared.ui.utils.toImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt

private const val ANCHO = 72
private const val ALTO = 144

/** Margen que se calcula de más para que el desenfoque no oscurezca los bordes. */
private const val MARGEN = 16
internal const val ANCHO_FUENTE = ANCHO + 2 * MARGEN
internal const val ALTO_FUENTE = ALTO + 2 * MARGEN

/** Tres pasadas de caja de este radio equivalen a un desenfoque gaussiano cercano a 7 px. */
private const val RADIO_CAJA = 6
private const val SATURACION = 1.4f
private const val BRILLO = 1.35f

private val VELO = Color(0xFF0C0606)
private const val VELO_ARRIBA = 0.10f
private const val VELO_MEDIO = 0.50f
private const val VELO_MEDIO_EN = 0.58f
private const val VELO_ABAJO = 0.66f
private const val VELO_HORIZONTAL = 0.62f

/** Desde esta altura puede haber texto encima, y desde la segunda, texto sobre botones. */
private const val INICIO_TEXTO = 0.36f
private const val INICIO_BOTONES = 0.60f
private const val CONTRASTE_TEXTO = 4.6f

/** Parte del tope de luz a partir de la cual se comprime. */
private const val RODILLA = 0.4f

/** Fondo listo para pintar y el color más vivo de la carátula. */
@Immutable
internal class FondoCalculado(
    val imagen: ImageBitmap,
    val semilla: Color,
)

internal fun opacidadVelo(altura: Float): Float =
    if (altura < VELO_MEDIO_EN) {
        VELO_ARRIBA + (VELO_MEDIO - VELO_ARRIBA) * altura / VELO_MEDIO_EN
    } else {
        VELO_MEDIO + (VELO_ABAJO - VELO_MEDIO) * (altura - VELO_MEDIO_EN) / (1f - VELO_MEDIO_EN)
    }

/** El fondo tal como se ve, con el velo encima. */
internal fun conVelo(
    pixel: Color,
    altura: Float,
): Color {
    val a = opacidadVelo(altura)
    return Color(
        red = pixel.red * (1f - a) + VELO.red * a,
        green = pixel.green * (1f - a) + VELO.green * a,
        blue = pixel.blue * (1f - a) + VELO.blue * a,
    )
}

/**
 * Color más vivo de la carátula: reparte los píxeles en 12 matices, pesa cada uno por su viveza y
 * promedia el matiz que gana. Una portada gris devuelve gris.
 */
internal fun colorVivo(pixeles: IntArray): Color {
    val sumas = Array(12) { FloatArray(4) }
    for (pixel in pixeles) {
        val r = (pixel shr 16 and 0xFF) / 255f
        val g = (pixel shr 8 and 0xFF) / 255f
        val b = (pixel and 0xFF) / 255f
        val viveza = maxOf(r, g, b) - minOf(r, g, b)
        val peso = viveza + 0.001f
        val matiz = if (viveza == 0f) 0f else Color(r, g, b).hueAndSaturation().first
        val suma = sumas[(matiz / 30f).toInt() % 12]
        suma[0] += peso
        suma[1] += r * peso
        suma[2] += g * peso
        suma[3] += b * peso
    }
    val mejor = sumas.maxBy { it[0] }
    if (mejor[0] <= 0f) return Color.Unspecified
    return Color(
        (mejor[1] / mejor[0]).coerceIn(0f, 1f),
        (mejor[2] / mejor[0]).coerceIn(0f, 1f),
        (mejor[3] / mejor[0]).coerceIn(0f, 1f),
    )
}

private fun desenfocar(
    canal: FloatArray,
    ancho: Int,
    alto: Int,
) {
    val lado = 2 * RADIO_CAJA + 1
    val linea = FloatArray(maxOf(ancho, alto))

    fun pasada(
        inicio: Int,
        paso: Int,
        largo: Int,
    ) {
        for (i in 0 until largo) linea[i] = canal[inicio + i * paso]
        var suma = 0f
        for (k in -RADIO_CAJA..RADIO_CAJA) suma += linea[k.coerceIn(0, largo - 1)]
        for (i in 0 until largo) {
            canal[inicio + i * paso] = suma / lado
            suma += linea[(i + RADIO_CAJA + 1).coerceAtMost(largo - 1)] - linea[(i - RADIO_CAJA).coerceAtLeast(0)]
        }
    }
    repeat(3) {
        for (y in 0 until alto) pasada(y * ancho, 1, ancho)
        for (x in 0 until ancho) pasada(x, ancho, alto)
    }
}

/**
 * Desenfoca una carátula de [ANCHO_FUENTE] × [ALTO_FUENTE], sube saturación y brillo, y oscurece solo
 * lo que haría ilegible el texto de [paleta]. Devuelve [ANCHO] × [ALTO] píxeles.
 */
internal fun difuminar(
    fuente: IntArray,
    paleta: ReChordPalette,
): IntArray {
    val canales = Array(3) { c -> FloatArray(fuente.size) { (fuente[it] shr (16 - 8 * c) and 0xFF) / 255f } }
    canales.forEach { desenfocar(it, ANCHO_FUENTE, ALTO_FUENTE) }

    val luzTexto = minOf(paleta.accent.luminance(), paleta.onBackgroundMuted.luminance())
    val topeTexto = (luzTexto + 0.05f) / CONTRASTE_TEXTO - 0.05f
    // Los botones suman blanco al fondo: debajo de ellos el tope es más bajo.
    val grisBoton = topeTexto.pow(1f / 2.2f)
    val topeBoton = ((grisBoton - BUTTON_ALPHA) / (1f - BUTTON_ALPHA)).coerceAtLeast(0.02f).pow(2.2f)

    return IntArray(ANCHO * ALTO) { i ->
        val x = i % ANCHO
        val y = i / ANCHO
        val origen = (y + MARGEN) * ANCHO_FUENTE + x + MARGEN
        val r = canales[0][origen]
        val g = canales[1][origen]
        val b = canales[2][origen]
        val luz = 0.213f * r + 0.715f * g + 0.072f * b

        fun ajustar(v: Float) = ((luz + (v - luz) * SATURACION) * BRILLO).coerceIn(0f, 1f)
        var color = Color(ajustar(r), ajustar(g), ajustar(b))
        val altura = (y + 0.5f) / ALTO
        val tope =
            when {
                altura >= INICIO_BOTONES -> {
                    topeBoton
                }

                altura >= INICIO_TEXTO -> {
                    topeTexto + (topeBoton - topeTexto) * (altura - INICIO_TEXTO) / (INICIO_BOTONES - INICIO_TEXTO)
                }

                // Más arriba no hay texto: se suelta poco a poco para que no se note el corte.
                else -> {
                    1f + (topeTexto - 1f) * (altura / INICIO_TEXTO).pow(0.6f)
                }
            }
        // La luz se comprime poco a poco al acercarse al tope: un recorte seco dejaría una franja.
        val visto = conVelo(color, altura).luminance()
        val rodilla = tope * RODILLA
        if (visto > rodilla) {
            val meta = rodilla + (tope - rodilla) * (1f - exp(-(visto - rodilla) / (tope - rodilla)))
            var factor = 1f
            repeat(6) {
                val actual = conVelo(Color(color.red * factor, color.green * factor, color.blue * factor), altura).luminance()
                if (actual > meta) factor *= (meta / actual).pow(1f / 1.8f)
            }
            color = Color(color.red * factor, color.green * factor, color.blue * factor)
        }
        (0xFF shl 24) or ((color.red * 255f).roundToInt() shl 16) or
            ((color.green * 255f).roundToInt() shl 8) or (color.blue * 255f).roundToInt()
    }
}

private fun calcularFondo(
    caratula: ImageBitmap,
    colorAuxiliar: Color,
): FondoCalculado {
    val lienzo = ImageBitmap(ANCHO_FUENTE, ALTO_FUENTE)
    val recorte = minOf(caratula.width, caratula.height)
    CanvasDrawScope().draw(
        Density(1f),
        LayoutDirection.Ltr,
        Canvas(lienzo),
        Size(ANCHO_FUENTE.toFloat(), ALTO_FUENTE.toFloat()),
    ) {
        drawRect(Color.Black)
        drawImage(
            caratula,
            srcOffset = IntOffset((caratula.width - recorte) / 2, (caratula.height - recorte) / 2),
            srcSize = IntSize(recorte, recorte),
            dstOffset = IntOffset((ANCHO_FUENTE - ALTO_FUENTE) / 2, 0),
            dstSize = IntSize(ALTO_FUENTE, ALTO_FUENTE),
            filterQuality = FilterQuality.High,
        )
    }
    val pixeles = IntArray(ANCHO_FUENTE * ALTO_FUENTE)
    lienzo.readPixels(pixeles)
    val semilla = colorVivo(pixeles)
    val paleta = ReChordPalette.fromSeed(semilla, colorAuxiliar)
    return FondoCalculado(pixelsToImageBitmap(difuminar(pixeles, paleta), ANCHO, ALTO), semilla)
}

private suspend fun cargarFondo(
    contexto: PlatformContext,
    url: String,
    colorAuxiliar: Color,
): FondoCalculado? =
    withContext(Dispatchers.Default) {
        val pedido =
            ImageRequest
                .Builder(contexto)
                .data(url)
                .size(ALTO_FUENTE, ALTO_FUENTE)
                .scale(Scale.FILL)
                .configurePreparedArtwork()
                .build()
        val imagen = (SingletonImageLoader.get(contexto).execute(pedido) as? SuccessResult)?.image
        imagen?.let { calcularFondo(it.toImageBitmap(), colorAuxiliar) }
    }

/**
 * Fondo de la canción actual. Se calcula una sola vez por carátula, fuera del hilo principal, y
 * después se preparan las [vecinas]; no se guarda ninguna otra.
 */
@Composable
internal fun rememberFondo(
    url: String?,
    vecinas: List<String>,
    colorAuxiliar: Color,
): State<FondoCalculado?> {
    val contexto = LocalPlatformContext.current
    val cache = remember { mutableMapOf<String, FondoCalculado>() }
    val estado = remember { mutableStateOf<FondoCalculado?>(null) }
    LaunchedEffect(url, vecinas) {
        if (url.isNullOrBlank()) {
            estado.value = null
        } else {
            val actual = cache[url] ?: cargarFondo(contexto, url, colorAuxiliar)?.also { cache[url] = it }
            estado.value = actual
        }
        cache.keys.retainAll((vecinas + listOfNotNull(url)).toSet())
        for (vecina in vecinas) {
            if (vecina !in cache) cargarFondo(contexto, vecina, colorAuxiliar)?.let { cache[vecina] = it }
        }
    }
    return estado
}

/** Pinta el fondo y funde uno con otro al cambiar de canción. En reposo no pide cuadros. */
@Composable
internal fun FondoDifuminado(
    fondo: FondoCalculado?,
    paleta: ReChordPalette,
    modifier: Modifier = Modifier,
) {
    var anterior by remember { mutableStateOf<FondoCalculado?>(null) }
    var actual by remember { mutableStateOf(fondo) }
    val aparicion = remember { Animatable(1f) }
    LaunchedEffect(fondo) {
        if (fondo !== actual) {
            aparicion.snapTo(0f)
            anterior = actual
            actual = fondo
            aparicion.animateTo(1f, Motion.backdropFade())
            anterior = null
        }
    }
    Spacer(
        modifier.drawBehind {
            val alfa = aparicion.value
            val nuevo = actual
            if (nuevo == null || (anterior == null && alfa < 1f)) {
                drawRect(Brush.verticalGradient(listOf(paleta.backgroundTop, paleta.backgroundBottom)))
            }
            anterior?.let { pintar(it.imagen, 1f) }
            if (nuevo != null) {
                pintar(nuevo.imagen, alfa)
            } else if (anterior != null) {
                drawRect(Brush.verticalGradient(listOf(paleta.backgroundTop, paleta.backgroundBottom)), alpha = alfa)
            }
            drawRect(
                Brush.verticalGradient(
                    0f to VELO.copy(alpha = VELO_ARRIBA),
                    VELO_MEDIO_EN to VELO.copy(alpha = VELO_MEDIO),
                    1f to VELO.copy(alpha = VELO_ABAJO),
                ),
            )
            // En horizontal hay texto desde arriba, donde la imagen no trae tope de luz.
            if (size.width > size.height) drawRect(VELO.copy(alpha = VELO_HORIZONTAL))
        },
    )
}

/** Estira la imagen a la pantalla: así cada altura conserva el tope de luz con que se calculó. */
private fun DrawScope.pintar(
    imagen: ImageBitmap,
    alfa: Float,
) {
    drawImage(
        imagen,
        dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
        alpha = alfa,
        filterQuality = FilterQuality.Low,
    )
}
