# UI responsive de LinkPad

## Objetivo

Interfaz Jetpack Compose / Material 3 inspirada en `Interfaz LinkPad_ Control y Diagnóstico 3D.png`, adaptada por espacio disponible (`WindowSizeClass`), con zonas seguras y sin controles redundantes.

## Estructura

```text
ui/
├── theme/       Color.kt (tokens), Theme.kt (oscuro fijo), Type.kt
├── state/       LinkPadModels.kt, LinkPadViewModel.kt
├── navigation/  LinkPadDestination.kt, LinkPadNavigation.kt
├── components/  StatusComponents.kt, InputComponents.kt, ModeCard.kt, DiagnosticsCard.kt
├── screens/     Home, MotionControl, Settings, About, DeveloperSettings
└── visualizer/  Controller3DView.kt
```

`MainActivity` delega `dispatchKeyEvent`/`dispatchGenericMotionEvent` al `LinkPadViewModel`, que conserva el controlador de entrada, sensores, háptica, `HidProbe` y los *senders* al rotar.

## Navegación

Secciones: **Inicio**, **Control por Movimiento**, **Configuración** y **Acerca de**.

- **Compact:** barra superior (`LinkPad` + chip de conexión) y barra inferior con las 4 secciones.
- **Medium:** `NavigationRail` + barra superior.
- **Expanded:** barra lateral **retráctil** (botón de chevron alterna entre 224 dp con etiquetas y 76 dp solo iconos; estado conservado con `rememberSaveable`) + chip de conexión a la derecha.

El antiguo apartado **Visualizador 3D** se unificó en Inicio (`Controller3DView` + `InputStatusPanel` + leyenda), y **Diagnóstico** pasó a ser una `ModalBottomSheet` (`DiagnosticsCard`) que se abre al pulsar el chip de conexión superior. Desde la hoja se puede repetir el diagnóstico y abrir «Configuración requerida».

## Zonas seguras

`MainActivity` usa `enableEdgeToEdge()` y `LinkPadRoot` envuelve todos los layouts en `Modifier.safeDrawingPadding()`, que incluye barra de estado, recorte de cámara (`displayCutout`), barra de navegación y gestos del sistema. Los `Scaffold` usan `contentWindowInsets = WindowInsets(0)` para evitar doble padding.

## Elementos retirados

- Porcentaje de batería: eliminados `PhoneBatteryMonitor`, `BatteryUiState`, `BatteryStatusCard` y sus referencias en el ViewModel y la navegación (Android ya muestra la batería en la barra de estado).
- Botón de engranaje en las barras superiores: Configuración ya está en la navegación.
- Pantallas `VisualizerScreen` y `DiagnosticsScreen`, y rutas `VISUALIZER` / `DIAGNOSTICS`.

## Dependencias

- `androidx.navigation:navigation-compose 2.8.4`
- `androidx.compose.material:material-icons-extended` (BOM `2024.09.00`)
- `androidx.compose.material3:material3-window-size-class` (BOM `2024.09.00`)

## Validación

- `./gradlew assembleDebug testDebugUnitTest`: **BUILD SUCCESSFUL**, 21 tests unitarios.
- Dispositivo `moto g86 power 5G` (Android 15):
  - Portrait: barra superior y contenido por debajo de la barra de estado y el agujero de cámara (`LinkPad` en y≈168 px), sin batería ni engranaje, 4 destinos en la barra inferior.
  - Landscape: barra lateral contraíble (224 dp ↔ 76 dp) con persistencia al rotar; chip de conexión a la derecha sin solapamiento; visualizador y entradas unificados en Inicio.
  - Pulsar el chip de conexión abre `ModalBottomSheet` con el diagnóstico real («HID registrado, sin host») tanto en portrait como en landscape.
  - Registro HID conservado al rotar.

## Limitaciones

- No se probaron tablets ni ventanas redimensionables; el comportamiento se basa en `WindowSizeClass`.
- No existe aún el modelo `.glb` ni renderizador 3D; `Controller3DView` es el punto de extensión.
- Modo Híbrido y envío de movimiento a Windows siguen pendientes.
