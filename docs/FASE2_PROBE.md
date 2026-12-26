# Fase 2 — Probe de compatibilidad Bluetooth HID Device

## Objetivo

Comprobar en el dispositivo real (`motorola moto g86 power 5G`, Android 15 / API 35, build `V2VN35.73-37`) que el stack Bluetooth expone el perfil HID Device y que Android acepta el registro de una aplicación HID con un descriptor de gamepad.

**No se envían reportes todavía.** El envío de reportes y el mapeo del mando se implementan en las fases 4 y 5.

## Archivos involucrados

| Archivo | Cambio |
|---|---|
| `app/src/main/AndroidManifest.xml` | Añade `android.permission.BLUETOOTH_CONNECT`. |
| `app/src/main/java/com/example/linkpad/hid/HidProbeDescriptor.kt` | Descriptor HID de gamepad (Report ID 1, 9 bytes de payload). |
| `app/src/main/java/com/example/linkpad/hid/HidProbe.kt` | `getProfileProxy(HID_DEVICE)` + `registerApp` + callbacks. |
| `app/src/main/java/com/example/linkpad/MainActivity.kt` | Pantalla Compose con estado y registro de eventos. |
| `app/src/test/java/com/example/linkpad/hid/HidProbeDescriptorTest.kt` | Test unitario del descriptor. |

## Compilación

```bash
export JAVA_HOME=/opt/android-studio/jbr
./gradlew assembleDebug testDebugUnitTest
```

## Instalación y ejecución

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

La app muestra un botón «Probar perfil HID». Si el permiso no está concedido, primero solicita `BLUETOOTH_CONNECT`.

Para ejecutar el probe sin tocar la pantalla (útil desde ADB):

```bash
adb shell pm grant com.example.linkpad android.permission.BLUETOOTH_CONNECT
adb shell am start -n com.example.linkpad/.MainActivity --ez auto_probe true
adb logcat | grep -i linkpad
```

El registro que muestra la pantalla es el texto del propio log; no se usa `Log.d`, por lo que `logcat` no mostrará estas líneas: se leen en la interfaz. Para automatizar la comprobación se añadirá un `Log.d` en la siguiente iteración **solo si** hace falta.

## Criterios de aceptación

1. El test unitario del descriptor pasa (los items `Input` suman 72 bits = 9 bytes).
2. `getProfileProxy(HID_DEVICE) -> true`.
3. `onServiceConnected(profile=...)` entrega un `BluetoothHidDevice`.
4. `registerApp -> true` y `onAppStatusChanged(registered=true)`.

Si el paso 2 o 3 falla, el stack del Motorola no soporta el rol HID Device: **se documenta el bloqueo y no se avanza a la fase 3**.

## Resultado obtenido en hardware real (12-07-2026)

### Primer intento (bloqueo resuelto)

Inicialmente `dumpsys bluetooth_manager` mostraba `Enabled Profile Services: HID_HOST` y **no** `HID_DEVICE`; `getProfileProxy` devolvía `true` pero `onServiceConnected` nunca llegaba. La causa fue la opción de desarrollador **«Dispositivo Bluetooth HID»** desactivada en el Motorola.

**Solución aplicada:** activar **Ajustes → Opciones de desarrollador → Dispositivo Bluetooth HID** (descripción: «El teléfono se puede usar como teclado o mouse Bluetooth»), alternar el interruptor y reiniciar Bluetooth:

```bash
adb shell svc bluetooth disable
adb shell svc bluetooth enable
adb shell dumpsys bluetooth_manager | grep -i -A20 'Enabled Profile Services'
```

Después de eso aparece `HID_DEVICE` en la lista de perfiles habilitados.

### Resultado final del probe

| Paso | Resultado |
|---|---|
| Test unitario del descriptor | ✅ PASADO (72 bits = 9 bytes). |
| Bluetooth activado y permiso concedido | ✅ |
| `getProfileProxy(HID_DEVICE)` | ✅ Devuelve `true`. |
| `onServiceConnected(profile=19)` | ✅ Entrega `BluetoothHidDevice`. |
| `registerApp` | ✅ Devuelve `true`. |
| `onAppStatusChanged(registered=true)` | ✅ «APLICACIÓN HID REGISTRADA». |

### Conclusión

**La Fase 2 supera su puerta crítica:** el `moto g86 power 5G` soporta Bluetooth HID Device una vez activada la opción de desarrollador. El registro HID funciona con el descriptor propuesto.

Queda **pendiente no crítica**: validar el emparejamiento con Windows 11 y que el sistema lo enumere como *HID-compliant game controller*. Ese equipo no está disponible en el entorno Linux de desarrollo.

## Riesgos conocidos

- El app se desregistra automáticamente al pasar a background; en la versión final hará falta un *foreground service*.
- Registrar esta app deshabilita el perfil HID Host del teléfono.
- Windows 11 no está disponible en el entorno Linux de desarrollo: la comprobación de *HID-compliant game controller* queda pendiente de un equipo Windows.
- El botón `0x13F` del X5 Lite no tiene entrada en `Generic.kl` y probablemente no llegue como `KeyEvent`.
