# Changelog

Todos los cambios relevantes de **Elegant** se documentan en este archivo siguiendo el formato [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

## [14.0.4] - 2026-12-15

### Added
- Identidad visual propia **Negro Obsidiana & Dorado Champán** (`#090A0D` / `#E8C882`), splash screen y logotipo adaptativo/monocromático para `com.elegant.music` (`versionCode 158`).
- Reproductor unificado `ElegantNowPlayingScreen` con skins **Vinilo Clásico** (`VINYL`), **Disco de Arte** (`PICTURE_DISC`), **Póster Letras** (`POSTER`) y **Clásico** (`DEFAULT`), con selector de 5 acabados de vinilo y brazo metálico articulado.
- **ReChord Audio Studio** (`ReChordAudioStudioDialog`) con 10 funciones integradas: Vinyl Studio (RPM `33⅓` / `45` / `78`, tamaño de etiqueta, surcos y reflejo especular), Scratch/Pitch Scrubbing táctil, Audio Path Banner (`BIT-PERFECT` / `HI-RES DIRECT` / `ORIGINAL QUALITY` / `ANDROID MIXER`), ecualizador gráfico de 12 bandas con Preamp y Limitador, ReplayGain, memoria de volumen por salida/DAC con Safe Cap, monitor de buffer look-ahead de 3 pistas y Gapless, Lead-In Silence (`0–500 ms`), modo horizontal dedicado y bucle A-B con temporizador Fade-Out.
- Modal **Audio Pipeline** (`AudioPipelineDialog`) con medidor animado *Fidelity Score* (`0–100`) y ruta de señal en vivo (`TRACK INFO` → `DECODER` → `RESAMPLER` → `OUTPUT`).
- Documentación formal de cumplimiento GPL-3.0: archivos `NOTICE`, `CHANGELOG.md`, secciones de atribución en `README.md` y encabezados de trazabilidad en archivos derivados.

### Changed
- Reemplazo del identificador de paquete a `com.elegant.music` y etiquetas de aplicación a `Elegant` / `Elegant Debug` en `androidApp/build.gradle.kts`.
- Integración de `ElegantPlayerHost` y `ElegantSkinPickerDialog` en `PlayerScreen.kt`, conectando progreso en vivo, sincronización palabra por palabra (`WordTimestamp`), traducción/romanización y salidas de audio de MetroSpot.
- Optimización de compilación Android para dispositivos ARM64 / ARMv7 con R8 y recursos WebP adaptativos.

### Derived from
- **MetroSpot** (`darwinsin822/MetroSpot`, GPL-3.0): base de streaming InnerTubeX (`v0.11.9`), descargas offline multi-motor, radio en vivo (Radio-Browser), música local, letras sincronizadas, Listen Together y Google Cast / DLNA.
- **Metrolist** (`MetrolistGroup/Metrolist`, GPL-3.0) e **InnerTune** (`z-huang/InnerTune`, GPL-3.0): arquitectura base Kotlin Multiplatform / Compose y núcleo de cliente YouTube Music.
- **ReChord** (`dabestakoh/ReChord`, GPL-3.0), **BitChord** (`kushagrasinghx/BitChord`, GPL-3.0), **Mochy Music** (`realidkroo/Mochy-Music`, GPL-3.0) y **Auris** (`OreoMuncher45/Auris`, GPL-3.0): inspiración visual y funcional de los skins Vinyl/Poster, Audio Path Banner, Audio Studio y Audio Fidelity UI.
