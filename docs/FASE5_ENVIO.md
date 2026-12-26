# Fase 5 — Codificación y envío de reportes HID

## Objetivo

Convertir el `GamepadState` capturado en un reporte HID válido, enviarlo por el canal de interrupción Bluetooth con `sendReport`, y mantener el registro de la app aunque pase a segundo plano.

## Arquitectura

```text
GamepadInputController.events
  → GamepadHidSender (conflate)
  → GamepadReportEncoder.encode()
  → BluetoothHidDevice.sendReport(host, 1, report)
```

## Archivos

| Archivo | Explicación |
|---|---|
| `hid/GamepadReportEncoder.kt` | Codifica 16 botones, D-pad, 4 ejes y 2 gatillos en 9 bytes (Report ID 1). |
| `hid/GamepadHidSender.kt` | Suscribe los eventos del mando y envía el reporte al host conectado. |
| `hid/HidProbe.kt` | Expone el proxy y el host conectado; el `ProbeStatus` incluye `host`. |
| `service/LinkPadForegroundService.kt` | Mantiene la app en foreground con notificación persistente (`connectedDevice`). |
| `MainActivity.kt` | Solicita permisos, arranca/detiene el servicio y coordena el envío. |
| `AndroidManifest.xml` | Añade `POST_NOTIFICATIONS`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_CONNECTED_DEVICE` y declara el servicio. |
| `test/.../GamepadReportEncoderTest.kt` | 4 tests de codificación de reportes. |

## Formato del reporte

| Byte | Contenido |
|---|---|
| 0-1 | Máscara de 16 botones, little endian (bit `ordinal`, 0..14; bit 15 libre). |
| 2 | Hat switch: 0 arriba, 1 arriba-derecha, 2 derecha, 3 abajo-derecha, 4 abajo, 5 abajo-izquierda, 6 izquierda, 7 arriba-izquierda, 8 centro. |
| 3-6 | X, Y, Z, Rz en [0,255], centro 128. |
| 7-8 | Gatillos izquierdo y derecho en [0,255]. |

## Compilación y pruebas

```bash
export JAVA_HOME=/opt/android-studio/jbr
./gradlew assembleDebug testDebugUnitTest
```

Resultado: **BUILD SUCCESSFUL**, 12 tests unitarios pasan (incluidos los 4 del codificador).

## Validación en hardware real

- `APLICACIÓN HID REGISTRADA` y `App registrada: sí` tras activar el perfil HID Device.
- `dumpsys activity services` muestra `LinkPadForegroundService` con `isForeground=true`, `foregroundId=1001` y tipo `connectedDevice` (0x10).
- Tras pulsar Home, esperar 6 segundos y reabrir la app, el registro sigue activo: **el foreground service evita la desregistración**.
- No hay errores de `ForegroundService` ni de notificaciones en `logcat`.

Clasificación: **código compilado**; codificación **validada por tests unitarios**; registro y foreground service **validados en hardware real**. El envío efectivo a un host Windows **no se ha podido validar** porque no hay equipo Windows en este entorno.

## Instrucciones para la prueba con Windows 11 (pendiente)

1. Activar en el teléfono: Opciones de desarrollador → Dispositivo Bluetooth HID.
2. Abrir LinkPad y pulsar «Probar perfil HID».
3. En Windows: Bluetooth → Agregar dispositivo → «LinkPad Probe».
4. Comprobar en Panel de control → Dispositivos de juego que los ejes y botones responden.
5. Capturar `btsnoop_hci.log` si hay problemas de descriptor.

## Problemas conocidos

- Sin host conectado, `GamepadHidSender` no envía nada (`host == null`).
- El host puede poner el dispositivo en `PROTOCOL_BOOT_MODE`; el prototipo no implementa aún reportes de boot.
- El descriptor declara 16 botones, pero solo los 15 primeros bits están asignados.
- Windows 11 no está disponible aquí; la recepción de reportes queda pendiente.

## Criterios de aceptación

| Criterio | Estado |
|---|---|
| Reporte de 9 bytes codificado | ✅ tests unitarios |
| Envío por `sendReport` | ✅ implementado / ⏳ sin host para validar |
| Foreground service | ✅ validado en hardware |
| Persistencia en background | ✅ validado en hardware |
| Recepción en Windows 11 | ⏳ pendiente |
