# G-Flow — brief para Claude Code

G-Flow es un fork de **Elegant** (github.com/darwinsin822/Elegant, GPL-3.0) que hace Jorge Ortiz para usarlo en su Pixel 9 Pro XL (pantalla LTPO de 1–120 Hz, Android 18 beta). Empieza de cero: no se reutiliza nada de un G-Flow anterior.

## Objetivo
**Solo se cambia la interfaz y se mejoran las animaciones.** Se conservan todas las funciones de Elegant: música local, ReChord Audio Studio (EQ de 12 bandas, ReplayGain, gapless, A-B, etc.), Audio Pipeline, streaming (InnerTube), descargas, radio en vivo y las 3 skins (Vinilo, Picture Disc, Poster) con letras sincronizadas.

**Prohibido tocar el sonido:** nada del motor de reproducción, decodificadores (`opusDecoder`), DSP, EQ, ReplayGain, búferes ni cadena de audio. Si un cambio de UI obliga a tocar algo de eso, para y pregunta.

## Skills de este repo (leer antes de trabajar)
- `.claude/skills/animaciones-ios27/SKILL.md` — resortes estilo iOS 27, inercia, efecto liga y reglas de 120 Hz.
- `.claude/skills/pixelui/SKILL.md` — estándar visual PixelUI (Material You, estilo Pixel).
Ambas piden **bosquejo previo y aprobación de Jorge** antes de escribir código.

## Fase 0 — preparar el fork
1. Leer `CLAUDE.md`, `AGENTS.md`, `README.md` y `NOTICE` originales y respetarlos.
2. Dejar solo Android: quitar `iosApp`, `desktopApp`, `flatpak`, `aur`, `metro-wv2-helper` (si solo sirve al escritorio) y sus entradas en `settings.gradle.kts` y en CI. Conservar `shared`, `androidApp`, `opusDecoder` y lo que Android necesite. Comprobar que compila antes de seguir.
3. `applicationId` → `com.geol.gflow` (que conviva con Elegant). Nombre visible: **G-Flow**.
4. Conservar `LICENSE`, `NOTICE` y créditos; agregar a NOTICE y a "Acerca de": "G-Flow — Software desarrollado por Jorge Ortiz, basado en Elegant".
5. Firma: con la keystore propia de Jorge en su PC. Nunca pedir, mostrar ni subir la llave.
6. Compilar: `./gradlew :androidApp:assembleRelease --no-daemon --max-workers=1` (JDK 21/25, SDK 37.1, NDK r30, CMake 4.1.2). Instalar con `adb install -r`.

## Fase 1 — base de movimiento y tema
- Crear `ui/motion/Motion.kt` con la tabla de la skill de animaciones y los helpers con `visibilityThreshold`.
- Crear/ajustar `ui/theme/` según PixelUI.
- `grep` de `spring(`, `tween(`, `animateFloatAsState(` etc. con números fuera de `Motion.kt` y reemplazarlos.
- Si hay ajustes viejos de velocidad de animación, quitarlos con migración.

## Fase 2 — mapa de animaciones (aprobado por Jorge)
| Parte | Movimiento |
|---|---|
| Mini reproductor → completo | Arrastre 1:1 (umbral 10 dp); al soltar SheetDrag con la velocidad del dedo; interrumpible |
| Vinilo girando | Rotación continua ligada a la reproducción (33/45 RPM según Audio Studio); al pausar, frena con inercia; al reanudar, acelera con Smooth |
| Scratch | Seguimiento 1:1; al soltar, inercia 0.998 y vuelve a la velocidad de giro |
| Barra de avance **en onda** | Lo reproducido es una onda senoidal que se desplaza (≈4 dp de amplitud, ≈34 dp de longitud, un ciclo cada ~1.4 s); lo que falta es una línea recta con un hueco de 8 dp tras el indicador y un punto al final. El indicador es una barrita vertical redondeada (5×22 dp) que crece a ×1.35 al arrastrar (Interactive). Al pausar, la amplitud baja a 0 con Smooth (queda recta) y al reanudar vuelve a ondular. Arrastre 1:1. Dibujar en `Canvas` dentro de `drawWithCache`/`drawBehind`, leyendo fase y amplitud solo en la fase de dibujo (sin recomponer). Si la versión de Material 3 trae `LinearWavyProgressIndicator`, se puede partir de él, pero con estos resortes |
| Play/Pausa | Cambio de ícono con Micro |
| Botones y toggles | Button (escala 0.92 al tocar) |
| Cambio de skin | PushPop con fundido |
| Letras sincronizadas | Desplazamiento Smooth a la línea actual; resaltado con fundido de 150 ms |
| EQ de 12 bandas | Deslizadores 1:1, Interactive al soltar |
| Reordenar cola | Vecinos Micro, soltar Interactive |
| Listas y cuadrículas | Inercia + efecto liga; aparición escalonada (60 ms por elemento, 30 ms por fila en cuadrículas) |
| Menús y diálogos | ContextMenu / Alert |
| Navegación entre pantallas | PushPop + predictive back animado |

## Reglas de 120 Hz (obligatorias)
1. Animar solo en `graphicsLayer { }` (translation, scale, rotation, alpha) y usar las versiones con lambda (`Modifier.offset { }`, `drawBehind`, `graphicsLayer { }`), para que el valor se lea en la fase de dibujo y no recomponga.
2. Nada de layout ni asignaciones de objetos por frame. Usar `derivedStateOf` y lambdas estables; marcar las clases de UI `@Immutable`/`@Stable`.
3. El vinilo y la carátula se dibujan una vez en caché (`graphicsLayer { compositingStrategy = Offscreen }` o `drawWithCache`) y solo rotan.
4. Pedir la frecuencia alta mientras haya animación o gesto con la API de *frame rate* (Android 15+: `View.requestedFrameRate` / `Modifier.preferredFrameRate` si existe en la versión de Compose); en reposo, dejar que la pantalla LTPO baje para ahorrar batería.
5. Generar un **Baseline Profile** (módulo `:baselineprofile`, recorridos: abrir app, scroll en biblioteca, abrir reproductor, cambiar skin) y compilar release con R8.
6. Accesibilidad: si `ANIMATOR_DURATION_SCALE == 0`, todo pasa a fundido de 150 ms.

## Medición
Antes y después de cada fase: `adb shell dumpsys gfxinfo com.geol.gflow reset`, usar la pantalla, y luego `adb shell dumpsys gfxinfo com.geol.gflow framestats`. Meta: percentil 90 por debajo de 8.3 ms y casi sin janky frames. Informar a Jorge las cifras en una tabla corta.

## Forma de trabajar
- Una fase a la vez, con commits pequeños y descriptivos en español.
- Bosquejo → aprobación → código → compilar → medir → mostrar resultado.
- Todos los textos de la interfaz en español.
