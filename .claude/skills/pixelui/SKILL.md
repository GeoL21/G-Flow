---
name: "pixelui"
description: "Estándar visual PixelUI de Jorge (Material You, estilo Pixel) para sus APK y PWA; úsala al crear o cambiar cualquier pantalla de G-Flow."
---

# PixelUI — estándar visual de Jorge (versión para G-Flow)

PixelUI es el estándar de interfaz de todas las apps de Jorge. Se inspira en la interfaz de Google Pixel (Android 17/18, Material 3 Expressive) y en la app Mornye. Esta versión está adaptada a un reproductor de música nativo (Jetpack Compose). Todos los textos de la interfaz van en español.

## Cómo usar esta skill
1. Antes de tocar código, muestra un **bosquejo** de la pantalla (puede ser ASCII o una tabla: zona → componente → estilo) y espera la aprobación de Jorge.
2. Los tokens (colores, tipografía, formas, espaciados) van en un solo lugar: `ui/theme/` (`Color.kt`, `Type.kt`, `Shape.kt`, `Theme.kt`). Nada de colores o tamaños con números sueltos en las pantallas.
3. Las animaciones siguen la skill `animaciones-ios27` (archivo `ui/motion/Motion.kt`).

## Paleta
- **Siempre Material You dinámico** (`dynamicLightColorScheme` / `dynamicDarkColorScheme`, Android 12+), tomado del fondo de pantalla. Si no hay color dinámico, usar una paleta tonal neutra derivada de un azul-violeta suave.
- Colores **un poco más saturados** que el Material You por defecto (aprox. +8–12 % de croma en primary/secondary/tertiary), sin ser estridentes. Las superficies quedan neutras para que el color no predomine en las listas.
- En el reproductor a pantalla completa, el fondo puede tomar el tono de la carátula (Palette API), mezclado con `surface` para conservar el contraste.
- Modo claro y oscuro automáticos según el sistema. Contraste de texto AA como mínimo.
- El color vino de la clínica **no** se usa, salvo que Jorge lo pida.

## Tipografía
- Google Sans Flex / Google Sans (si la licencia lo permite) o, si no, Roboto Flex.
- **Letra más gruesa que la de Material por defecto:** cuerpo en 500, títulos en 600–700. Tiene que leerse bien en el teléfono.
- **Título grande** al inicio de cada pantalla principal (estilo `displaySmall`/`headlineLarge`), que se encoge a la barra superior al hacer scroll (`LargeTopAppBar` con `exitUntilCollapsedScrollBehavior`).

## Formas y superficies
- Esquinas grandes y redondeadas: tarjetas 24–28 dp, botones en píldora, carátulas 16–20 dp.
- Tarjetas con `surfaceContainer`/`surfaceContainerHigh`, sin sombras fuertes (elevación tonal).
- Íconos Material Symbols Rounded, con relleno cuando están activos.

## Navegación y estructura
- **Sin botón de atrás** en la interfaz: el regreso se hace con el gesto del sistema (predictive back de Android 14+ animado).
- Barra de navegación inferior (o flotante tipo píldora) para las secciones principales.
- Mini reproductor flotante encima de la barra inferior, en píldora, que se expande al reproductor completo arrastrándolo.
- Contenido de borde a borde (`enableEdgeToEdge`), respetando los insets.
- En pantallas anchas (tablet, horizontal) el contenido ocupa todo el ancho: nada de espacios vacíos.

## Reproductor
- La barra de avance siempre va **en onda** (estilo Material 3 Expressive, como la de su isla dinámica): onda que se mueve en lo reproducido, línea recta en lo que falta, indicador en barrita vertical; se aplana al pausar.

## Reglas de Jorge
- Nada de tarjetas de avance ni anillos de progreso que ocupen pantalla sin aportar.
- Lo funcional manda: no quitar funciones ni cambiar su comportamiento por estética.
- Pie de la pantalla "Acerca de": "Software desarrollado por Jorge Ortiz", conservando los créditos y la licencia del proyecto original.
- Cada app lleva su propio ícono redondo y adaptable (con versión temática/monocroma para Android 13+).

## Revisión antes de entregar
Revisar cada pantalla contra esta lista (de preferencia con un subagente que no haya hecho el trabajo): paleta dinámica, peso de letra, título grande, sin botón de atrás, esquinas, español en todos los textos, modo oscuro y claro, y animaciones según `animaciones-ios27`.
