# UI responsive de LinkPad

## Objetivo

Interfaz Jetpack Compose / Material 3 con estética **glass**, inspirada en `Interfaz LinkPad_ Control y Diagnóstico 3D.png`, alineada con la skill `modern-jetpack-compose`.

## Estructura

```text
ui/
├── theme/       Color.kt (tokens), Theme.kt (colorScheme + LocalLinkPadAccents glass), Type.kt
├── state/       LinkPadModels.kt, LinkPadViewModel.kt
├── navigation/  LinkPadDestination.kt, LinkPadNavigation.kt
├── components/  StatusComponents.kt, InputComponents.kt, DiagnosticsCard.kt
├── screens/     Home, Settings, About, DeveloperSettings
└── visualizer/  Controller3DView.kt
```

## Estética glass

Sin librerías de terceros: `LocalLinkPadAccents` expone `glassSurface`, `glassSurfaceStrong`, `glassHighlight` y `glassBorder` definidos en el tema. `SectionCard` y las barras superior/inferior usan superficies translúcidas con borde y brillo superior (`drawBehind` con gradiente). Esto da profundidad de vidrio sin desenfoque real del fondo.

## Navegación

Secciones: **Inicio**, **Configuración** y **Acerca de**.

- **Portrait (`ROTATION_0`):** `Scaffold` con `topBar` + `BottomAppBar` en el borde inferior.
- **Landscape (`ROTATION_90` / `ROTATION_270`):** la navegación conserva el **borde físico inferior del teléfono**, que pasa a ser un lateral de la ventana (`ROTATION_90` → derecha, `ROTATION_270` → izquierda, verificado con `dumpsys window` y el recorte de cámara). Se dibuja un raíl vertical de 80 dp contra-rotado 90° (`Modifier.rotate`) usando **el mismo composable `LinkPadNavigationItems`** que en portrait: píldora de selección, iconos y etiquetas Material 3 idénticos y girando juntos. Al devolver el teléfono a portrait la barra se lee upright en el mismo orden. Así la barra **no consume altura** en landscape y el contenido aprovecha toda la pantalla. La barra superior ocupa todo el ancho de la ventana, por encima del raíl, sin recortes incluso con `font_scale = 1.3`.

`WindowSizeClass` solo decide si el contenido de Inicio se muestra en una o dos columnas.

El chip de conexión abre la hoja modal de diagnóstico (`DiagnosticsCard`, `LazyColumn` con `key`) con superficie **opaca** `MaterialTheme.colorScheme.surface` y scrim oscuro para garantizar contraste. La barra inferior permanece anclada al borde inferior en portrait y landscape; al rotar, sus iconos y textos se recolocan de forma natural sin moverse a los lados.

Los controles de Movimiento viven en Configuración. Configuración no muestra encabezado ni botón de retorno (tampoco Acerca de ni Configuración requerida) y solo conserva las tarjetas Conexión, Controles, Movimiento, Visualización y **Registro** (últimos eventos y limpieza); el acceso al diagnóstico está únicamente en el chip superior y «Acerca de» reúne versión y permisos.

## Inicio

- **Landscape:** vista única **sin scroll**; `Row` con `Controller3DView` (weight 1.6) e `InputStatusPanel(compact = true)` (weight 1) compartiendo toda la altura disponible. Se eliminaron las tarjetas de modo y el botón HID del Inicio horizontal (disponible en Configuración) para que quepan ambos sticks, gatillos y botones A/B/X/Y sin recorte.
- **Portrait:** columna desplazable con visualizador, panel completo de entradas y acción HID.

## Zonas seguras

Fondo edge-to-edge y `Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(...))` selectivo en la barra superior (`Top + Horizontal`) e inferior (`Bottom + Horizontal`), con `contentWindowInsets = WindowInsets.safeDrawing` y aplicación de `innerPadding` al contenido del `Scaffold`.

## Alineación con `modern-jetpack-compose`

UDF (ViewModel no se pasa en profundidad; `collectAsStateWithLifecycle()`), tokens de `MaterialTheme` + `LocalLinkPadAccents`, `@Immutable` en `LayoutContent`, `LazyColumn` con `key`, objetivos táctiles ≥48 dp, semántica `role`/`onClickLabel`, `BoxWithConstraints` para adaptar el visualizador al alto disponible y `LaunchedEffect(Unit)` para permisos/arranque.

## Validación

- `./gradlew assembleDebug testDebugUnitTest`: **BUILD SUCCESSFUL**, 21 tests.
- Dispositivo `moto g86 power 5G` (Android 15):
  - Landscape: **0 nodos `scrollable="true"`** en Inicio; visibles visualizador, ambos joysticks, `L: 0%`, `R: 0%`, `Botones Activos` A/B/X/Y, barra inferior `Inicio · Configuración · Acerca de`. También con `font_scale = 1.3`.
  - Portrait: barra inferior, visualizador y panel completos, acción «Iniciar HID».

## Limitaciones

- El efecto glass no incluye blur real del fondo (requeriría dependencia externa).
- No se probaron tablets ni ventanas redimensionables.
- Modelo `.glb`, Modo Híbrido y envío de movimiento a Windows siguen pendientes.
