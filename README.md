<div align="center">
  <img src="assets/elegant-logo.png" alt="Elegant" width="136" height="136" />
  <h1>Elegant</h1>
  <p><strong>Reproductor musical audiófilo para Android en Negro Obsidiana &amp; Dorado Champán con estética Vinyl/Poster, Audio Pipeline en vivo y ReChord Audio Studio.</strong></p>

  <p>
    <a href="https://github.com/darwinsin822/Elegant/releases/download/v14.0.4/Elegant-v14.0.4.apk">
      <img src="https://img.shields.io/badge/Descargar%20APK-v14.0.4%20(30.3%20MB)-E8C882?style=for-the-badge&logo=android&logoColor=090A0D&labelColor=090A0D" alt="Descargar Elegant v14.0.4 APK" />
    </a>
    <a href="https://github.com/darwinsin822/Elegant/releases/latest">
      <img src="https://img.shields.io/github/v/release/darwinsin822/Elegant?style=for-the-badge&color=E8C882&labelColor=090A0D" alt="Último Release" />
    </a>
    <a href="https://github.com/darwinsin822/Elegant/blob/main/LICENSE">
      <img src="https://img.shields.io/github/license/darwinsin822/Elegant?style=for-the-badge&labelColor=090A0D" alt="Licencia GPL-3.0" />
    </a>
  </p>

  <p>
    <a href="https://github.com/darwinsin822/Elegant/releases/download/v14.0.4/Elegant-v14.0.4.apk"><strong>⬇ Descarga directa · Elegant v14.0.4 APK (Android 7.0+ · ARM64 / ARMv7)</strong></a>
  </p>
</div>

---

## Capturas

<div align="center">
  <table>
    <tr>
      <td align="center">
        <img src="assets/screenshots/elegant-home.jpg" alt="Elegant Inicio" width="260" />
        <br />
        <sub><strong>Inicio</strong> · Identidad Negro Obsidiana &amp; Dorado Champán con mini-player dinámico</sub>
      </td>
      <td align="center">
        <img src="assets/screenshots/elegant-vinyl-player.jpg" alt="Elegant Reproductor Vinilo" width="260" />
        <br />
        <sub><strong>Reproductor Vinyl</strong> · Disco dorado giratorio, barra de continuidad y tinte por carátula</sub>
      </td>
    </tr>
    <tr>
      <td align="center">
        <img src="assets/screenshots/elegant-audio-studio.jpg" alt="Elegant Audio Studio" width="260" />
        <br />
        <sub><strong>Audio Studio</strong> · Ecualizador de 12 bandas, Preamp, Limitador y ReplayGain</sub>
      </td>
      <td align="center">
        <img src="assets/screenshots/elegant-audio-pipeline.jpg" alt="Elegant Audio Pipeline" width="260" />
        <br />
        <sub><strong>Audio Pipeline</strong> · Fidelity Score en vivo y ruta de señal detallada</sub>
      </td>
    </tr>
  </table>
</div>

---

## Descarga

- **[Descargar Elegant v14.0.4 APK](https://github.com/darwinsin822/Elegant/releases/download/v14.0.4/Elegant-v14.0.4.apk)** (`30.3 MB` · `Android 7.0+` · `ARM64 / ARMv7`)
- **Página de Releases:** [github.com/darwinsin822/Elegant/releases/latest](https://github.com/darwinsin822/Elegant/releases/latest)
- **Paquete:** `com.elegant.music` (`versionCode 158`)
- **SHA-256:** `6daa5efe5099e2040e125cdefd22af62d0401d877599cfea6b77657b034680cf`

---

## Características principales

- **Identidad Negro Obsidiana & Dorado Champán:** paleta propia (`#090A0D` / `#E8C882`) en toda la app, splash screen y nuevo logo adaptativo/monocromático.
- **Skins Vinyl, Picture Disc y Poster:** reproducción envolvente con vinilo giratorio, brazo metálico animado, fondo dinámico por carátula y póster curvo con letras sincronizadas.
- **ReChord Audio Studio (10 funciones integradas):**
  1. **Vinyl Studio** (RPM `33⅓` / `45` / `78`, tamaño de etiqueta, intensidad de surcos y reflejo especular).
  2. **Scratch / Pitch Scrubbing** táctil sobre el disco giratorio.
  3. **Audio Path Banner** en tiempo real (`BIT-PERFECT` / `HI-RES DIRECT` / `ORIGINAL QUALITY` / `ANDROID MIXER`).
  4. **Ecualizador gráfico de 12 bandas** con Preamp, Limitador suave y 8 presets audiófilos.
  5. **ReplayGain & Normalización** (*Off*, *Track*, *Album*, *Smart Auto*).
  6. **Memoria de volumen por salida / DAC** con límite seguro (*Safe Cap %*).
  7. **Monitor de buffer look-ahead de 3 pistas** y estado *Gapless*.
  8. **Lead-In Silence configurable** (`0–500 ms`) y *Sample-Rate Switching*.
  9. **Modo horizontal (Landscape)** dedicado para Vinyl y Poster.
  10. **Bucle A-B interactivo** con marcadores en la barra de progreso y **temporizador de sesión (Fade-Out)**.
- **Audio Pipeline & Fidelity Score:** visualización en vivo de la ruta de señal (`TRACK INFO` → `DECODER` → `RESAMPLER` → `OUTPUT`).
- **Optimizado para Android real:** binarios ARM64/ARMv7 únicamente, R8, WebP adaptativos (`-17.4%` de peso frente al build inicial).
- **Streaming, descargas offline, radio en vivo y música local** en una sola app sin anuncios.

---

## Compilación desde el código fuente

Requiere JDK 21/25, Android SDK 37.1, NDK r30 y CMake 4.1.2:

```bash
git submodule update --init --recursive
./gradlew :androidApp:assembleRelease --no-daemon --max-workers=1
```

---

## Licencia

Distribuido bajo la licencia [GNU General Public License v3.0 (GPL-3.0)](LICENSE).
