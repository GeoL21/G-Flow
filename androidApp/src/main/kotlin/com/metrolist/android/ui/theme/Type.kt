/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.theme

import android.content.Context
import android.content.res.AssetManager
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.metrolist.android.utils.AppFontManager
import com.metrolist.android.utils.QuickFontManager
import com.metrolist.shared.settings.FontOption
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.MetrolistTypography
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Fuentes resueltas de la app: [rounded] solo existe con Google Sans Flex (títulos con el eje ROND). */
internal class AppFonts(
    val normal: FontFamily,
    val rounded: FontFamily = normal,
    val isFlex: Boolean = false,
)

/** true mientras la fuente activa es Google Sans Flex (la predeterminada de G-Flow). */
@Composable
fun isGoogleSansFlexActive(): Boolean {
    val activeFontId = Settings.shared.androidActiveFontId
    return activeFontId == GoogleSansFlex.ID ||
        (activeFontId.isEmpty() && Settings.shared.appFont != FontOption.GOOGLE_SANS && Settings.shared.androidCustomFontFile.isBlank())
}

@Composable
fun getAppTypography(): Typography {
    val context = LocalContext.current
    val appFont = Settings.shared.appFont
    val customFontFile = Settings.shared.androidCustomFontFile
    val activeFontId = Settings.shared.androidActiveFontId
    val initial = remember(context) { GoogleSansFlex.fonts(context.assets) }
    val fonts by produceState(initial, appFont, customFontFile, activeFontId) {
        value = withContext(Dispatchers.IO) { resolveFonts(context, appFont, customFontFile, activeFontId) }
    }
    val typography = MetrolistTypography()
    val font = fonts.normal
    val round = fonts.rounded
    // Con Google Sans Flex se usan los valores de PixelCaps: títulos redondeados y título grande de 36 sp.
    val headlineMedium =
        if (fonts.isFlex) {
            typography.headlineMedium.copy(fontFamily = round, fontSize = 36.sp, lineHeight = 44.sp)
        } else {
            typography.headlineMedium.copy(fontFamily = font)
        }

    return Typography(
        fontFamily = font,
        displayLarge = typography.displayLarge.copy(fontFamily = round),
        displayMedium = typography.displayMedium.copy(fontFamily = round),
        displaySmall = typography.displaySmall.copy(fontFamily = round),
        headlineLarge = typography.headlineLarge.copy(fontFamily = round),
        headlineMedium = headlineMedium,
        headlineSmall = typography.headlineSmall.copy(fontFamily = round),
        titleLarge = typography.titleLarge.copy(fontFamily = round),
        titleMedium = typography.titleMedium.copy(fontFamily = font),
        titleSmall = typography.titleSmall.copy(fontFamily = round),
        bodyLarge = typography.bodyLarge.copy(fontFamily = font),
        bodyMedium = typography.bodyMedium.copy(fontFamily = font),
        bodySmall = typography.bodySmall.copy(fontFamily = font),
        labelLarge = typography.labelLarge.copy(fontFamily = font),
        labelMedium = typography.labelMedium.copy(fontFamily = font),
        labelSmall = typography.labelSmall.copy(fontFamily = font),
    )
}

private fun resolveFonts(
    context: Context,
    appFont: FontOption,
    customFontFile: String,
    activeFontId: String,
): AppFonts {
    if (activeFontId == GoogleSansFlex.ID) return GoogleSansFlex.fonts(context.assets)
    val family = resolveFontFamily(context, appFont, customFontFile, activeFontId)
    return family?.let { AppFonts(it) } ?: GoogleSansFlex.fonts(context.assets)
}

/**
 * Google Sans Flex, incluida en la app (assets/fuentes, licencia OFL). Valores de PixelCaps:
 * cada grosor se dibuja [REFUERZO] puntos más grueso (eje 'wght', no cambia el ancho) y los
 * títulos usan el eje de redondez ROND al máximo.
 */
object GoogleSansFlex {
    const val ID = "google_sans_flex"
    private const val ARCHIVO = "fuentes/GoogleSansFlex.ttf"
    private const val REFUERZO = 100

    /** Tamaño del texto con esta fuente (como PixelCaps antes del 2026-12-18: sin agrandar). */
    const val ESCALA_TEXTO = 1.0f

    private val GROSORES = listOf(300, 400, 500, 600, 700, 800)

    @OptIn(ExperimentalTextApi::class)
    private fun familia(
        assets: AssetManager,
        redonda: Boolean,
    ): FontFamily =
        FontFamily(
            GROSORES.map { w ->
                val grosor = FontVariation.weight((w + REFUERZO).coerceAtMost(1000))
                Font(
                    ARCHIVO,
                    assets,
                    FontWeight(w),
                    variationSettings =
                        if (redonda) {
                            FontVariation.Settings(grosor, FontVariation.Setting("ROND", 100f))
                        } else {
                            FontVariation.Settings(grosor)
                        },
                )
            },
        )

    private var cache: AppFonts? = null

    internal fun fonts(assets: AssetManager): AppFonts =
        cache ?: AppFonts(familia(assets, redonda = false), familia(assets, redonda = true), isFlex = true).also { cache = it }
}

private fun resolveFontFamily(
    context: Context,
    appFont: FontOption,
    customFontFile: String,
    activeFontId: String,
): FontFamily? {
    when (activeFontId) {
        QuickFontManager.SYSTEM_ID -> {
            return FontFamily.Default
        }

        QuickFontManager.CUSTOM_ID -> {
            return AppFontManager.loadFontFamily(context, customFontFile)
        }

        else -> {
            if (QuickFontManager.isSupportedId(activeFontId)) {
                return QuickFontManager.loadFontFamily(context, activeFontId)
            }
        }
    }

    if (activeFontId.isNotEmpty()) return FontFamily.Default

    if (appFont == FontOption.GOOGLE_SANS) {
        return QuickFontManager.loadFontFamily(context, QuickFontManager.GOOGLE_SANS_ID)
    }

    if (customFontFile.isNotBlank()) {
        val customFont = AppFontManager.loadFontFamily(context, customFontFile)
        if (customFont != FontFamily.Default) return customFont
    }

    // Sin otra fuente elegida, G-Flow usa Google Sans Flex.
    return null
}
