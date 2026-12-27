# UI responsive de LinkPad

## Objetivo

Interfaz Jetpack Compose / Material 3 inspirada en `Interfaz LinkPad_ Control y Diagnóstico 3D.png`, adaptada por espacio disponible (`WindowSizeClass`) sin bloquear la orientación.

## Estructura

```text
ui/
├── theme/       Color.kt (tokens), Theme.kt (oscuro fijo), Type.kt
├── state/       LinkPadModels.kt, PhoneBatteryMonitor.kt, LinkPadViewModel.kt
├── navigation/  LinkPadDestination.kt, LinkPadNavigation.kt
├── components/  StatusComponents.kt, InputComponents.kt, ModeCard.kt
├── screens/     Home, Visualizer, Diagnostics, DeveloperSettings, MotionControl, Settings, About
└── visualizer/  Controller3DView.kt
```

`MainActivity` delega `dispatchKeyEvent`/`dispatchGenericMotionEvent` al `LinkPadViewModel`, que posee `GamepadInputController`, `DeviceSensorsController`, `HapticController`, `HidProbe`, `PhoneBatteryMonitor` y los *senders*. Al sobrevivir a la rotación, el registro HID no se pierde al girar el teléfono.

## Dependencias añadidas

- `androidx.navigation:navigation-compose 2.8.4`
- `androidx.compose.material:material-icons-extended` (BOM `2024.09.00`)
- `androidx.compose.material3:material3-window-size-class` (BOM `2024.09.00`)

Sin cambios en AGP, Kotlin ni versiones existentes.

## Decisiones

- **Tema:** oscuro gaming fijo (`dynamicColor = false`) con tokens en `LinkPadColors`: `#0B1020`, `#111A33`, `#1B2545`, `#2875F5`, `#30D69A`, `#FFBE55`, `#F15B68`.
- **Navegación:** barra lateral permanente en ancho Expanded, `NavigationRail` en Medium, barra inferior con menú «Más» en Compact.
- **Contenido ancho:** requiere además que la altura no sea Compact; en móvil en landscape se usa una sola columna desplazable para no comprimir el visualizador y el panel de entradas.
- **Visualizador 3D:** `Controller3DView` aislado, con ilustración vectorial que refleja entradas reales y etiqueta «Modelo 3D no disponible · vista esquemática». No se añadió SceneView/Filament.
- **Diagnóstico:** distingue Bluetooth activado, permisos, proxy HID accesible, registro de la app y host conectado; no afirma HID disponible solo porque Bluetooth esté encendido.
- **Configuración requerida:** pantalla contextual con `Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS` (fallback a ajustes generales) y re-diagnóstico al volver mediante Activity Result API, sin asumir que el usuario activó la opción.
- **Pendientes:** Modo Híbrido, envío de movimiento al PC, asignación de botones, deadzone, calidad 3D y reconexión automática se muestran como «Próximamente» o «Pendiente de implementación».

## Validación

- `./gradlew assembleDebug testDebugUnitTest`: **BUILD SUCCESSFUL**, 21 tests unitarios (17 previos + 4 de `LinkPadModelsTest`).
- Dispositivo real `moto g86 power 5G` (Android 15):
  - Portrait: barra superior con logo/estado/batería real (`68%`), visualizador, «Estado de Entradas», tarjetas de modo y navegación inferior.
  - Landscape: barra lateral con las 6 secciones, vista del controlador y panel de entradas; tarjetas de modo accesibles con scroll vertical.
  - Rotación portrait ↔ landscape con HID registrado: **el registro se mantiene** tras corregir un doble `registerApp` en `HidProbe` y `LinkPadRoot`.
  - Diagnóstico refleja estados reales: «Bluetooth desactivado» → «Perfil HID no accesible» → «HID registrado, sin host».
  - Pantalla de movimiento muestra acelerómetro y giroscopio reales (`0.63, -0.13, 9.80 m/s²`) y sensibilidad al 70 %.
  - `font_scale = 1.3`: sin crashes ni solapamientos.

## Limitaciones

- No se han probado tablets ni ventanas redimensionables; el comportamiento se basa en `WindowSizeClass` (Compact/Medium/Expanded).
- No existe aún el modelo `.glb` ni renderizador 3D.
- La combinación Motion/Híbrida y su envío a Windows siguen pendientes.
