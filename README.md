# LinkPad

Aplicación Android nativa que usa un **GameSir X5 Lite** conectado por USB-C al teléfono como un **gamepad Bluetooth HID** para un PC con Windows 11.

Estado actual: **prototipo funcional en Android**, con captura del mando y registro HID validados en hardware real. La recepción en Windows 11 queda pendiente de probar en un equipo Windows.

## Requisitos

### Hardware
- Teléfono Motorola `moto g86 power 5G` (validado; Android 15, build `V2VN35.73-37`).
- GameSir X5 Lite conectado por USB-C (VID `0x3537`, PID `0x1116`).
- PC con Windows 11 para la validación final (no disponible en el entorno de desarrollo actual).

### Software
- Android Studio con JDK incluido (`/opt/android-studio/jbr` en este entorno).
- Android SDK 36 (`compileSdk`/`targetSdk = 36`), `minSdk = 28`.
- En el teléfono: **Ajustes → Opciones de desarrollador → Dispositivo Bluetooth HID** activado. Sin esta opción el stack solo expone HID Host y `BluetoothHidDevice` no se enlaza.
- Bluetooth activado.

## Arquitectura

```text
app/src/main/java/com/example/linkpad/
├── core/     Modelos puros: GamepadButton, GamepadState
├── input/    InputManager, KeyEvent/MotionEvent → GamepadState
├── hid/      Descriptor, codificador de reportes, envío y probe HID
├── sensor/   Acelerómetro y giroscopio + envío por HID (Report ID 2)
├── haptic/   Rumble recibido por HID (Report ID 3) → vibrador
├── service/  Foreground service (mantiene el registro en background)
├── ui/       Compose: theme, state (ViewModel), navigation, components, screens, visualizer
└── MainActivity.kt  Orquestación y delegación de eventos de entrada
```

Flujo de datos:

```text
GameSir X5 Lite (USB-C)
  → Android Input Framework
  → GamepadInputController
  → GamepadState (StateFlow / SharedFlow)
  → GamepadReportEncoder (9 bytes, Report ID 1)
  → BluetoothHidDevice.sendReport
  → Windows 11
```

## Compilación

```bash
export JAVA_HOME=/opt/android-studio/jbr
./gradlew assembleDebug testDebugUnitTest
```

## Instalación y ejecución

```bash
adb connect 192.168.1.76:36839            # o el puerto que muestre tu teléfono
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell pm grant com.example.linkpad android.permission.BLUETOOTH_CONNECT
adb shell pm grant com.example.linkpad android.permission.POST_NOTIFICATIONS
adb shell svc bluetooth enable
adb shell am start -n com.example.linkpad/.MainActivity --ez auto_probe true
```

`--ez auto_probe true` inicia el registro HID automáticamente; también se puede pulsar **Iniciar HID** en la interfaz.

Para comprobar que el perfil está disponible:

```bash
adb shell dumpsys bluetooth_manager | grep -i -A20 'Enabled Profile Services'
```

Debe aparecer `HID_DEVICE`.

## Pruebas

Unitarias: `./gradlew testDebugUnitTest` (21 tests: descriptor multi-reporte, mapeo de botones, ejes, codificación de reportes, sensores, rumble y estados de diagnóstico).

Validación en hardware ya realizada:
- Detección y hotplug del mando; 15 botones, cruceta, 4 ejes y 2 gatillos.
- `getProfileProxy(HID_DEVICE)` → `registerApp` → `onAppStatusChanged(registered=true)`.
- Foreground service activo y registro persistente tras enviar la app a background.

Pendiente: emparejamiento con Windows 11 y calibración del gamepad en Windows.

## Limitaciones conocidas

- El botón Linux `0x13F` del mando no está mapeado en `Generic.kl` y no llega como `KeyEvent`.
- El descriptor declara 16 botones; solo los 15 primeros están asignados.
- No se implementa el protocolo de boot mode de HID.
- Registrar HID Device deshabilita el perfil HID Host del teléfono.
- La opción de desarrollador «Dispositivo Bluetooth HID» es un requisito de despliegue en este Motorola.

## Documentación

- `docs/FASE2_PROBE.md` — compatibilidad Bluetooth HID y solución al perfil desactivado.
- `docs/FASE3-4_CAPTURA.md` — arquitectura y captura del mando.
- `docs/FASE5_ENVIO.md` — codificación, envío y foreground service.
- `docs/FASE_N_SENSORES_HAPTICA.md` — sensores, rumble y descriptor ampliado.
- `docs/UI_RESPONSIVE.md` — interfaz responsive, navegación y decisiones de estado.
- `docs/ADR.md` — decisiones técnicas.
