<div align="center">
  <img src="assets/gflow/logo.png" alt="G-Flow" width="128" height="128" />
  <h1>G-Flow</h1>
  <p><strong>Reproductor de música para Android con diseño Pixel, animaciones fluidas y pantalla a 120 Hz.</strong></p>
  <p>
    <a href="https://github.com/GeoL21/G-Flow/releases/latest">
      <img src="https://img.shields.io/github/v/release/GeoL21/G-Flow?style=for-the-badge&label=Descargar&color=7FD0CF&labelColor=121A1A" alt="Descargar la última versión" />
    </a>
    <img src="https://img.shields.io/badge/Android-7.0%2B-7FD0CF?style=for-the-badge&labelColor=121A1A" alt="Android 7.0 o superior" />
    <a href="LICENSE">
      <img src="https://img.shields.io/badge/Licencia-GPL--3.0-7FD0CF?style=for-the-badge&labelColor=121A1A" alt="Licencia GPL-3.0" />
    </a>
  </p>
</div>

---

<div align="center">
  <table>
    <tr>
      <td align="center"><img src="assets/gflow/inicio.png" alt="Inicio" width="240" /><br /><sub><strong>Inicio</strong></sub></td>
      <td align="center"><img src="assets/gflow/vinilo.png" alt="Reproductor de vinilo" width="240" /><br /><sub><strong>Vinilo</strong> · toma el color de la portada</sub></td>
      <td align="center"><img src="assets/gflow/biblioteca.png" alt="Biblioteca" width="240" /><br /><sub><strong>Biblioteca</strong></sub></td>
    </tr>
    <tr>
      <td align="center"><img src="assets/gflow/musica-local.png" alt="Música local" width="240" /><br /><sub><strong>Música local</strong></sub></td>
      <td align="center"><img src="assets/gflow/estilo.png" alt="Reproductor Carátula total" width="240" /><br /><sub><strong>Carátula total</strong> · uno de los estilos del reproductor</sub></td>
      <td align="center"><img src="assets/gflow/ecualizador.png" alt="Ecualizador" width="240" /><br /><sub><strong>Ecualizador</strong></sub></td>
    </tr>
  </table>
</div>

---

## Descarga

Descarga el APK desde **[Releases](https://github.com/GeoL21/G-Flow/releases/latest)** e instálalo en tu teléfono (Android 7.0 o superior).

- **Paquete:** `com.geol.gflow`
- Las actualizaciones se publican en la misma página de Releases.

## Lo que tiene G-Flow

- **Diseño Pixel:** fuente Google Sans Flex, colores Material You tomados de tu fondo de pantalla y tres variantes del ícono (normal, claro y colores de Google).
- **Animaciones con física real:** resortes, inercia y efecto liga al llegar al final de las listas; transiciones entre pantallas como en iOS, con gesto de atrás que sigue al dedo.
- **120 Hz de verdad:** el reproductor pide la frecuencia alta solo mientras hay movimiento y la deja bajar en reposo para ahorrar batería.
- **Reproductor de vinilo:** el disco toma el color de la portada, gira con inercia y se puede rayar con el dedo como un DJ.
- **Barra de avance en onda** que se aplana al pausar.
- **Varios estilos de reproductor:** Carátula total, Póster con arco (con letras sincronizadas), Pixel expresivo y Vinilo. Se cambian desde el botón de paleta.
- **Tus descargas a la vista:** se guardan en `Música/G-Flow` y se marcan con un check verde.
- **Todo en una app:** streaming, descargas sin conexión, radio en vivo, música local, letras sincronizadas y ecualizador.
- **Sin anuncios.**

## Compilar desde el código

Requiere JDK 25, Android SDK 37.1, NDK r30 y CMake 4.1.2:

```bash
git submodule update --init --recursive
./gradlew :androidApp:assembleRelease
```

La firma del APK publicado es propia y no forma parte del repositorio.

---

## Agradecimientos

G-Flow está basado en **[Elegant](https://github.com/darwinsin822/Elegant)**, de Darwin. Gracias por su trabajo, que hizo posible este proyecto.

La lista completa de proyectos de código abierto de los que proviene el código, con sus autores y licencias, está en [NOTICE](NOTICE).

## Licencia

G-Flow es software libre bajo la **[GNU General Public License v3.0](LICENSE)**. El código fuente completo está en este repositorio.
