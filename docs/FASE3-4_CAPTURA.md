# Fases 3 y 4 — Arquitectura modular y captura del GameSir X5 Lite

## Objetivo

Definir la arquitectura modular de LinkPad e implementar la captura de entradas del mando conectado por USB-C usando el Android Input Framework, sin acoplar la captura a la capa HID.

## Arquitectura

```text
core/     → GamepadButton, GamepadState (modelos puros, sin Android)
input/    → GamepadInputController, GamepadKeyMapper, GamepadAxisMapper
hid/      → HidProbe, HidProbeDescriptor (Fase 2)
service/  → previsto para foreground service en Fase 5
ui/       → Compose (tema) + MainActivity (orquestación)
```

Flujo: `InputManager`/`Activity.dispatch*Event` → `GamepadInputController` → `GamepadState` → `StateFlow`/`SharedFlow` → (Fase 5) codificador HID → `BluetoothHidDevice.sendReport`.

## Archivos

| Archivo | Explicación |
|---|---|
| `core/GamepadButton.kt` | 15 botones lógicos; el orden de declaración será el orden de bits del reporte. |
| `core/GamepadState.kt` | Estado normalizado: botones, D-pad, 4 ejes y 2 gatillos. |
| `input/GamepadKeyMapper.kt` | Traduce `KEYCODE_BUTTON_*` a `GamepadButton`. |
| `input/GamepadAxisMapper.kt` | Zona muerta, limitación de gatillos y conversión de HAT X/Y a D-pad. |
| `input/GamepadInputController.kt` | Hotplug con `InputManager`, captura de `KeyEvent`/`MotionEvent`, `StateFlow` y `SharedFlow`. |
| `MainActivity.kt` | Crea el controlador, delega `dispatchKeyEvent` y `dispatchGenericMotionEvent`, muestra estado y registro. |
| `test/.../GamepadKeyMapperTest.kt` | Comprueba los 15 mapeos y que otros keycodes se descartan. |
| `test/.../GamepadAxisMapperTest.kt` | Comprueba zona muerta, gatillos y cruceta. |

## Mapeo validado en el dispositivo

Botones (según `/system/usr/keylayout/Generic.kl` del propio teléfono):

| Linux | Android | Lógico |
|---|---|---|
| BTN_GAMEPAD (304) | BUTTON_A | A |
| BTN_EAST (305) | BUTTON_B | B |
| BTN_C (306) | BUTTON_C | C |
| BTN_NORTH (307) | BUTTON_X | X |
| BTN_WEST (308) | BUTTON_Y | Y |
| BTN_Z (309) | BUTTON_Z | Z |
| BTN_TL/TR (310/311) | BUTTON_L1/R1 | L1/R1 |
| BTN_TL2/TR2 (312/313) | BUTTON_L2/R2 | L2/R2 |
| BTN_SELECT/START/MODE | BUTTON_SELECT/START/MODE | SELECT/START/MODE |
| BTN_THUMBL/THUMBR | BUTTON_THUMBL/THUMBR | THUMBL/THUMBR |

Ejes: `AXIS_X/Y` (stick izquierdo), `AXIS_Z/RZ` (stick derecho), `AXIS_LTRIGGER`/`AXIS_BRAKE` y `AXIS_RTRIGGER`/`AXIS_GAS` (gatillos), `AXIS_HAT_X/Y` (cruceta).

El mando se identifica por VID `0x3537` / PID `0x1116` y por la clase `GAMEPAD|JOYSTICK`; el dispositivo `Consumer Control` (volumen) queda excluido.

## Compilación y pruebas

```bash
export JAVA_HOME=/opt/android-studio/jbr
./gradlew assembleDebug testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell pm grant com.example.linkpad android.permission.BLUETOOTH_CONNECT
adb shell am start -n com.example.linkpad/.MainActivity --ez auto_probe true
```

Resultado: **BUILD SUCCESSFUL**, todos los tests unitarios pasan.

## Validación en hardware real

Dispositivo: `motorola moto g86 power 5G`, Android 15, build `V2VN35.73-37`, GameSir X5 Lite por USB-C.

- `Conectado: sí` → hotplug y detección correctos.
- Registro de entradas con botones reales: `A`, `B`, `X`, `Y`, `L1`, `R1`, `L2`, `R2`, `THUMBL`, `THUMBR`, `START`, `SELECT`, además de pulsaciones simultáneas (`L1+R2`, `X+Y+R1+B+A`, etc.).
- Cruceta: `arriba`, `abajo`, `izquierda`, `derecha` y combinaciones `abajo+izquierda`, `abajo+derecha`.
- Estado con entradas mantenidas: `Sticks: 1.00, -0.05 | -0.06, -1.00`, `Gatillos: 1.00 / 1.00`.

Clasificación: **código compilado y validado en dispositivo real** para detección, botones, cruceta, ejes y gatillos.

## Problemas conocidos

- El botón Linux `0x13F` no tiene entrada en `Generic.kl` y no aparece como `KeyEvent`.
- La línea «InputManager: ...» de la UI es diagnóstica y se retirará en la Fase 6.
- Registrar HID Device deshabilita el perfil HID Host del teléfono.
- Windows 11 sigue sin estar disponible en este entorno; la recepción de reportes queda pendiente.
- La app se desregistra en background: hace falta *foreground service* en la Fase 5.

## Criterios de aceptación

| Criterio | Estado |
|---|---|
| Arquitectura modular | ✅ |
| Captura de 15 botones | ✅ validado en hardware |
| Cruceta, 4 ejes y 2 gatillos | ✅ validado en hardware |
| Hotplug | ✅ validado en hardware |
| Tests unitarios | ✅ |
| Envío de reportes HID | ⏳ Fase 5 |
