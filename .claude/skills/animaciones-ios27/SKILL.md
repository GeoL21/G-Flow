---
name: "animaciones-ios27"
description: "Aplicar animaciones estilo iOS 27 (resortes, inercia, efecto liga) en las APK y PWA de Jorge; úsala al crear o cambiar animaciones de sus apps."
---

# Animaciones estilo iOS 27 para las apps de Jorge

Investigación de Jorge (dic 2026), revisada y corregida. Sirve para sus APK nativas (Jetpack Compose / Views: RePixeL, PixelCaps, etc.) y sus PWA (JS/CSS). Todo en español.

## Cómo usar esta skill
1. Antes de tocar código, muestra un **bosquejo** (tabla: parte de la app → resorte → detalle) y espera aprobación.
2. Los valores van **fijos en el código**, en un solo archivo de movimiento (`ui/motion/Motion.kt` en Android, `motion.js` en PWA). Sin sección de ajustes para ellos, salvo que Jorge la pida.
3. Si la app tiene ajustes viejos de velocidad o tipo de resorte, elimínalos con migración para que no falle al actualizar.
4. En APK: Claude Code compila y firma en el PC de Jorge con su propia keystore. Nunca pedir ni subir la llave.
5. Ofrecer una prueba HTML interactiva (con comparación "iOS 27 / Android por defecto" y "Cámara lenta") cuando el cambio sea visible.

## Contexto de iOS 27 (verificado)
- iOS 27 (WWDC, 8 jun 2026) mantiene el motor de resortes de iOS 17 (duration + bounce; presets .smooth, .snappy, .bouncy, .interactiveSpring). Apple no publicó coeficientes nuevos.
- Cifras oficiales: apps abren hasta 30 % más rápido, Fotos aparece hasta 70 % más rápido en bibliotecas grandes, AirDrop hasta 80 % más rápido, Archivos en iPadOS hasta 5× más rápido. Liquid Glass ganó un deslizador de transparencia/tinte.
- NO confirmado (no usar como dato): "nuevo planificador de CPU", cámara 0.65 s vs 0.98 s.

## Fórmulas (iOS → Android, masa = 1)
- `stiffness k = (2π / duration)²`
- `dampingRatio ζ = 1 − bounce` si bounce ≥ 0; `ζ = 1 / (1 + bounce)` si bounce < 0
- `damping d = 2 · ζ · √k`
- `duration` de Apple es el periodo de oscilación, no el tiempo total. El asentamiento (0.1 %) tarda más.
- Resortes con masa ≠ 1: dividir k y d entre la masa.

## Tabla de resortes

| Nombre | Uso | duration | bounce | stiffness | ζ |
|---|---|---|---|---|---|
| Smooth | .smooth / transición sin rebote | 0.50 | 0.00 | 157.91 | 1.000 |
| Snappy | .snappy / soltar carrusel, agregar/quitar | 0.50 | 0.15 | 157.91 | 0.850 |
| Bouncy | .bouncy | 0.50 | 0.30 | 157.91 | 0.700 |
| Interactive | .interactiveSpring / soltar arrastre | 0.15 | 0.14 | 1754.60 | 0.860 |
| PushPop | cambio de pantalla | 0.30 | 0.00 | 438.65 | 1.000 |
| SwipeRelease | soltar swipe | 0.30 | 0.15 | 438.65 | 0.850 |
| Panel | bottom sheet suave | 0.35 | 0.00 | 322.27 | 1.000 |
| SheetDrag | sheet/cajón arrastrable (iOS medido, m5 k900 d124) | — | — | 180.00 | 0.924 |
| IslandExpand | isla dinámica, expandir | 0.40 | 0.20 | 246.74 | 0.800 |
| IslandCollapse | isla dinámica, cerrar | 0.40 | 0.00 | 246.74 | 1.000 |
| ContextMenu | menú contextual (iOS medido, m5 k900 d104) | — | — | 180.00 | 0.775 |
| Alert | alertas (iOS medido, m5 k900 d88) | — | — | 180.00 | 0.656 |
| Micro | microinteracción, botón → píldora | 0.25 | 0.15 | 631.65 | 0.850 |
| Button | toque de botón/toggle | 0.20 | 0.10 | 986.96 | 0.900 |
| SuccessPop | ícono/check de éxito | 0.20 | 0.20 | 986.96 | 0.800 |
| Keyboard | teclado iOS 26 medido | 0.38 | 0.00 | 555.03 | 1.000 |

Correcciones: el `.spring()` histórico de SwiftUI es response **0.55** (k ≈ 130.5, ζ 0.825), no 0.5. El resorte clásico de UIKit (m3 k1000 d500, ζ 4.56) tarda ~3.4 s en asentarse: no usarlo; usar PushPop.

Defaults de Compose como referencia: StiffnessMedium 1500 (≈0.16 s, casi 10× más rígido que iOS), MediumLow 400 (≈PushPop), Low 200 (≈.smooth), VeryLow 50 (lento). DampingRatioLowBouncy 0.75, MediumBouncy 0.5 (demasiado), HighBouncy 0.2 (no usar).

## Curvas y tiempos (solo para lo que no se arrastra)
- easeInOut `cubicBezier(0.42, 0, 0.58, 1)`; easeOut `cubicBezier(0, 0, 0.58, 1)`
- .spring de respaldo `cubicBezier(0.38, 0.70, 0.125, 1.00)`; .slide `cubicBezier(0.33, 0.52, 0.25, 0.99)`
- Fundido de contenido: 150 ms easeOut. Salida de menú: 200 ms easeInOut. Resaltado de toque: alfa 1 → 0.4 → 1 en 200 ms.
- Alerta: escala 0.8 ↔ 1, oscurecido 0.30 s. Sheet: entrada 0.50 s / salida 0.25 s.
- Insertar/borrar en lista: escala 0.7 ↔ 1 con alfa, 0.30 s.
- Escalonado: 60 ms por elemento para pocos elementos; en cuadrículas grandes, **30 ms por fila**.

## Tacto
- Umbral de arrastre: **10 dp**; luego seguimiento 1:1 con el dedo.
- Al soltar: velocidad real del dedo (`VelocityTracker`) como `initialVelocity` del resorte.
- Inercia (r = 0.998 normal, 0.99 rápida): distancia proyectada `= (v0/1000) · r / (1 − r)`; posición en t ms `= v0/1000 · (r^t − 1) / ln(r)`.
- Efecto liga: `b = (1 − 1 / (x · 0.55 / d + 1)) · d` (x = exceso, d = tamaño del contenedor). Al soltar, vuelve con Snappy + velocidad.
- Umbrales de corte: **0.002** en escala/alfa, **1 px** en posición/tamaño (`visibilityThreshold` en Compose, `minimumVisibleChange` en SpringForce).

## Reglas obligatorias
1. **Interrumpible:** nada arrastrable usa duración fija; un gesto a mitad de animación cambia el destino del mismo resorte conservando la velocidad (`Animatable.animateTo`, sin `snapTo`).
2. **120 Hz:** animar en `graphicsLayer { }` (Android) o `transform`/`opacity`/`clip-path` (web); nada de re-layout ni asignaciones por frame.
3. **Ventanas superpuestas (p. ej. PixelCaps):** ventana de tamaño fijo; la forma se anima por dentro. Nunca `updateViewLayout` por frame (causa tirones y "palpitación"). Fuera de la forma visible, los toques pasan a la app de abajo.
4. **Accesibilidad:** si `ANIMATOR_DURATION_SCALE == 0` (Android) o `prefers-reduced-motion` (web), todo pasa a fundido de 150 ms easeOut.
5. La animación de abrir una app desde un launcher de terceros la controla Android: solo se anima el toque previo y el regreso.
6. Comprobar con `grep` que no quedan `spring(`/`tween(` con números fuera del archivo de movimiento, y en APK revisar `adb shell dumpsys gfxinfo <paquete> framestats`.

## Plantilla Android (`ui/motion/Motion.kt`)
```kotlin
object Motion {
    val Smooth         = SpringSpec(stiffness = 157.91f,  dampingRatio = 1.000f)
    val Snappy         = SpringSpec(stiffness = 157.91f,  dampingRatio = 0.850f)
    val Interactive    = SpringSpec(stiffness = 1754.60f, dampingRatio = 0.860f)
    val PushPop        = SpringSpec(stiffness = 438.65f,  dampingRatio = 1.000f)
    val SheetDrag      = SpringSpec(stiffness = 180.00f,  dampingRatio = 0.924f)
    val IslandExpand   = SpringSpec(stiffness = 246.74f,  dampingRatio = 0.800f)
    val IslandCollapse = SpringSpec(stiffness = 246.74f,  dampingRatio = 1.000f)
    val ContextMenu    = SpringSpec(stiffness = 180.00f,  dampingRatio = 0.775f)
    val Micro          = SpringSpec(stiffness = 631.65f,  dampingRatio = 0.850f)
    val Button         = SpringSpec(stiffness = 986.96f,  dampingRatio = 0.900f)
    const val THRESHOLD_SCALE_ALPHA = 0.002f
    const val THRESHOLD_POSITION_PX = 1.0f
    const val TOUCH_SLOP_DP = 10f
    const val DECELERATION_RATE = 0.998f
    const val RUBBER_BAND_C = 0.55f
}
```
Crear helpers que devuelvan `spring<T>()` con el `visibilityThreshold` correcto.

## Plantilla PWA (`motion.js`)
Resorte en JS (semi-implícito, subpasos a 480 Hz):
```js
class Spring{constructor(x,k,z,thr){Object.assign(this,{x,t:x,v:0,k,z,thr})}
  step(dt){const c=2*this.z*Math.sqrt(this.k),n=Math.ceil(dt*480),h=dt/n;
    for(let i=0;i<n;i++){const a=-this.k*(this.x-this.t)-c*this.v;this.v+=a*h;this.x+=this.v*h}
    if(Math.abs(this.x-this.t)<this.thr&&Math.abs(this.v)<this.thr*30){this.x=this.t;this.v=0}}}
```
Para transiciones CSS sin arrastre, generar un `linear()` muestreando el resorte (≈40 puntos) y usar su tiempo de asentamiento como duración. Gestos con Pointer Events + `setPointerCapture`; velocidad con las últimas ~6 muestras.

## Decisiones por app (dic 2026)
- **RePixeL:** cajón con efectos "Profundidad" y "Hoja de vidrio" movidos por SheetDrag; toque de ícono Button (escala 0.92); menú de vidrio ContextMenu; carpeta en píldora IslandExpand; modo edición: vecinos Micro, soltar Interactive; widgets Snappy; scroll con inercia 0.998 + liga.
- **PixelCaps:** expandir IslandExpand, cerrar IslandCollapse; carrusel 1:1 y Snappy al soltar; botones de accesos Button, botón → píldora Micro; barras de brillo/volumen 1:1 y Interactive al soltar; no tocar los avisos (gota, barrido, luz de borde).

## No usar como Apple oficial
Los valores de Liquid Glass (tinte 0.7–0.9, refracción 1.1, borde 12 px, etc.) vienen de librerías de terceros: solo como punto de partida estético.