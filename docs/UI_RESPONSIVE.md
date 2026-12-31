# UI responsive de LinkPad

## Objetivo

Interfaz Jetpack Compose / Material 3 inspirada en `Interfaz LinkPad_ Control y Diagnóstico 3D.png`, adaptada por espacio disponible (`WindowSizeClass`), con zonas seguras y alineada con la skill `modern-jetpack-compose`.

## Estructura

```text
ui/
├── theme/       Color.kt (tokens), Theme.kt (colorScheme + LocalLinkPadAccents), Type.kt
├── state/       LinkPadModels.kt, LinkPadViewModel.kt
├── navigation/  LinkPadDestination.kt, LinkPadNavigation.kt
├── components/  StatusComponents.kt, InputComponents.kt, ModeCard.kt, DiagnosticsCard.kt
├── screens/     Home, Settings, About, DeveloperSettings
└── visualizer/  Controller3DView.kt
```

## Navegación

Secciones: **Inicio**, **Configuración** y **Acerca de**.

- **Compact:** `Scaffold` con `NavigationBar` inferior (3 destinos) y barra superior.
- **Medium:** `Scaffold` con `NavigationRail`.
- **Expanded:** barra lateral **retráctil** (224 dp ↔ 76 dp, `rememberSaveable`).

Los controles de **Movimiento** (sensibilidad, modo cámara, inversión, calibración, estado real de acelerómetro y giroscopio) se encuentran dentro de **Configuración**. El anterior apartado Visualizador 3D está unificado en **Inicio** (`Controller3DView` + `InputStatusPanel` + leyenda). **Diagnóstico** se abre como `ModalBottomSheet` al pulsar el chip de conexión superior.

La hoja de diagnóstico usa un único `LazyColumn` con `key` por fila para que, en landscape, se puedan desplazar todas las comprobaciones y los botones.

## Zonas seguras

Se sigue el enfoque de la skill: fondo edge-to-edge y `Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(...))` selectivo por barra (superior, inferior, izquierda/derecha según cutout), en lugar de un padding uniforme global. Los `Scaffold` declaran `contentWindowInsets = WindowInsets.safeDrawing` y aplican `innerPadding` al contenido.

En Expanded, el inset superior+izquierdo se aplica al `Row` raíz, **no dentro de la barra lateral**: así el ancho contraído de 76 dp no se reduce con el recorte de la cámara y los iconos permanecen visibles. En estado contraído se oculta el logo y los iconos se centran.

## Alineación con `modern-jetpack-compose`

- **UDF:** `LinkPadRoot` recoge los `StateFlow` con `collectAsStateWithLifecycle()` y pasa solo estado inmutable y callbacks a los layouts y pantallas; los ViewModel no se pasan en profundidad.
- **Tokens:** la paleta se centraliza en `Color.kt` y se expone mediante `MaterialTheme.colorScheme` + `LocalLinkPadAccents`; los composables no usan `Color(...)` directos.
- **Accesibilidad:** `role`, `onClickLabel` y objetivos táctiles `heightIn(min = 48.dp)` en elementos interactivos personalizados, iconos + texto para estados (nunca solo color).
- **Rendimiento:** `@Immutable` en `LayoutContent`, `LazyColumn` con `key` para las comprobaciones, `graphicsLayer` para rotación del teléfono y lectura de estado en el nivel más bajo posible.
- **Efectos:** permisos y arranque automático en `LaunchedEffect(Unit)`; sin efectos en el cuerpo de composición.

## Validación

- `./gradlew assembleDebug testDebugUnitTest`: **BUILD SUCCESSFUL**, 21 tests unitarios.
- Dispositivo `moto g86 power 5G` (Android 15):
  - Portrait: barra superior por debajo de barra de estado y agujero de cámara, sin bandas uniformes extra; 3 destinos en la barra inferior.
  - Landscape: barra lateral contraíble con insets laterales; chip de conexión sin solapamiento.
  - Hoja de diagnóstico en landscape: `LazyColumn` desplazable llega a la última comprobación y a «Repetir diagnóstico» / «Cerrar».
  - Configuración incluye los controles y lecturas reales de sensores (`Acelerómetro: Disponible`, `Giroscopio: Disponible`, sensibilidad 70 %).

## Limitaciones

- No se probaron tablets ni ventanas redimensionables; el comportamiento se basa en `WindowSizeClass`.
- No existe aún el modelo `.glb` ni renderizador 3D; `Controller3DView` es el punto de extensión.
- Modo Híbrido y envío de movimiento a Windows siguen pendientes.
