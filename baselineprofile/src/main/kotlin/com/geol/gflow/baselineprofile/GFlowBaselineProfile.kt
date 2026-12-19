/*
 * G-Flow — Software desarrollado por GeoL, basado en el trabajo de Darwin (Elegant).
 * Licencia: GPL-3.0
 */

package com.geol.gflow.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Rule
import java.util.regex.Pattern
import org.junit.Test
import org.junit.runner.RunWith

private const val PAQUETE = "com.geol.gflow.benchmark"
private const val ESPERA_MS = 5_000L

/**
 * Recorridos típicos de G-Flow para el Baseline Profile: abrir la app, desplazarse por Inicio,
 * cambiar de pestaña, desplazarse por Biblioteca, reproducir, abrir el reproductor y cambiar de
 * estilo. Si algún elemento no aparece (por ejemplo, sin conexión), ese paso se salta.
 */
@RunWith(AndroidJUnit4::class)
class GFlowBaselineProfile {
    @get:Rule
    val regla = BaselineProfileRule()

    @Test
    fun generar() =
        regla.collect(packageName = PAQUETE, includeInStartupProfile = true) {
            device.executeShellCommand("pm grant $PAQUETE android.permission.POST_NOTIFICATIONS")
            pressHome()
            startActivityAndWait()
            device.waitForIdle()
            pasarBienvenida(device)
            device.wait(Until.hasObject(By.text("Inicio")), ESPERA_MS)

            desplazar(device)
            tocarTexto(device, "Biblioteca")
            desplazar(device)
            tocarTexto(device, "Música local")
            tocarTexto(device, "Buscar")
            device.pressBack()
            tocarTexto(device, "Inicio")

            // Reproducir algo para que aparezca el mini reproductor.
            device.findObject(By.desc("Reproducción aleatoria"))?.click()
            device.wait(Until.hasObject(By.desc("Pausar")), ESPERA_MS)
            // Abrir el reproductor arrastrando el mini reproductor hacia arriba.
            val alto = device.displayHeight
            device.swipe(device.displayWidth / 3, (alto * 0.87).toInt(), device.displayWidth / 3, alto / 5, 12)
            Thread.sleep(2_000)
            device.findObject(By.desc("Cambiar estilo"))?.click()
            Thread.sleep(1_500)
            device.findObject(By.desc("Cambiar estilo"))?.click()
            Thread.sleep(1_500)
            device.pressBack()
            device.waitForIdle()
        }

    /**
     * La copia de prueba se instala limpia y abre la bienvenida: se avanza con "No" en las
     * preguntas opcionales y con el botón principal en el resto, hasta ver la barra de pestañas.
     */
    private fun pasarBienvenida(device: UiDevice) {
        val principal = Pattern.compile("Comenzar( la)? configuración|Begin setup|Continuar|Continue|Finalizar|Finish|Sí|Yes")
        repeat(12) {
            if (device.hasObject(By.text("Inicio")) && device.hasObject(By.text("Biblioteca"))) return
            val boton = device.findObject(By.text("No")) ?: device.findObject(By.text(principal))
            boton?.click()
            device.waitForIdle()
            Thread.sleep(1_500)
        }
    }

    private fun tocarTexto(
        device: UiDevice,
        texto: String,
    ) {
        device.findObject(By.text(texto))?.click()
        device.waitForIdle()
        Thread.sleep(1_200)
    }

    // Deslizamientos por coordenadas: la lista puede recomponerse a mitad del gesto y un objeto de
    // UiAutomator quedaría obsoleto.
    private fun desplazar(device: UiDevice) {
        val x = device.displayWidth / 2
        val alto = device.displayHeight
        repeat(2) {
            device.swipe(x, (alto * 0.70).toInt(), x, (alto * 0.25).toInt(), 8)
            Thread.sleep(900)
        }
        device.swipe(x, (alto * 0.30).toInt(), x, (alto * 0.75).toInt(), 8)
        Thread.sleep(900)
    }
}
