# Decisiones técnicas (ADR)

## ADR-001 — Bluetooth Classic HID Device, no XInput

- **Estado:** aceptado.
- **Contexto:** el objetivo es que Windows 11 reconozca el teléfono como un gamepad.
- **Decisión:** usar `BluetoothHidDevice` (HID Device sobre Bluetooth Classic).
- **Consecuencias:** Windows debe mostrar un *HID-compliant game controller*. No se persigue compatibilidad XInput/Xbox en el prototipo; eso requeriría otro protocolo y probablemente software adicional en Windows.

## ADR-002 — minSdk 28, targetSdk/compileSdk 36

- **Estado:** aceptado.
- **Contexto:** `BluetoothHidDevice` existe desde API 28. El equipo validado ejecuta Android 15 (API 35), pero la plantilla del proyecto usaba SDK 36.
- **Decisión:** conservar `minSdk = 28` y `targetSdk = compileSdk = 36`.
- **Consecuencias:** hay que solicitar `BLUETOOTH_CONNECT` en tiempo de ejecución y permisos de notificaciones/servicio en foreground.

## ADR-003 — Descriptor de gamepad de 9 bytes

- **Estado:** aceptado, provisional.
- **Contexto:** se necesitaba un descriptor válido para registrar la app y comprobar el stack.
- **Decisión:** Report ID 1; 16 botones, hat switch de 8 bits, X/Y/Z/Rz y Rx/Ry de 8 bits. Payload de 9 bytes.
- **Consecuencias:** validado por tests unitarios y aceptado por `registerApp`. El mapeo de usos HID a botones del mando se tratará como hipótesis hasta comprobarlo en Windows.

## ADR-004 — Foreground service

- **Estado:** aceptado.
- **Contexto:** la documentación oficial indica que una app HID se desregistra automáticamente si deja de estar en foreground.
- **Decisión:** servicio en foreground con notificación persistente y tipo `connectedDevice`.
- **Consecuencias:** se solicita `POST_NOTIFICATIONS`; se ha verificado que el registro sobrevive al envío de la app a background.

## ADR-005 — Opción de desarrollador como requisito

- **Estado:** aceptado.
- **Contexto:** el Motorola inicialmente solo exponía `HID_HOST`; `getProfileProxy` devolvía `true` pero nunca llegaba `onServiceConnected`.
- **Decisión:** documentar y exigir **Dispositivo Bluetooth HID** en Opciones de desarrollador, alternar el interruptor y reiniciar Bluetooth.
- **Consecuencias:** la app no puede activar ese perfil por sí sola desde una API pública; la instalación debe incluir este paso manual.

## ADR-006 — Un único módulo Gradle con paquetes por responsabilidad

- **Estado:** aceptado.
- **Contexto:** el proyecto es un prototipo con una sola APK.
- **Decisión:** mantener `:app` y organizar `core`, `input`, `hid`, `service` y `ui` como paquetes.
- **Consecuencias:** menos configuración y compilaciones más rápidas; se podrá dividir en módulos cuando haya varios consumidores de los modelos.

## ADR-007 — Captura mediante Activity.dispatch*Event

- **Estado:** aceptado.
- **Contexto:** Android entrega los eventos del mando a la ventana con foco; no hay una API pública para suscribirse globalmente a eventos de otro dispositivo.
- **Decisión:** delegar `dispatchKeyEvent` y `dispatchGenericMotionEvent` desde `MainActivity` al `GamepadInputController`, filtrando por VID/PID y clase `GAMEPAD|JOYSTICK`.
- **Consecuencias:** la captura solo funciona mientras la app tiene foco; el controlador queda acoplado a la Activity pero el estado resultante es independiente.

## ADR-008 — Usar los ejes normalizados de Android

- **Estado:** aceptado.
- **Contexto:** el kernel expone ejes 0..255, pero Android `dumpsys input` muestra rangos normalizados y `flat`/`fuzz` ya aplicados.
- **Decisión:** leer `MotionEvent.getAxisValue` y aplicar una zona muerta adicional del 8 % antes de codificar.
- **Consecuencias:** no se depende de los valores crudos de `/dev/input`; el codificador recibe valores en `[-1, 1]` y gatillos en `[0, 1]`.
