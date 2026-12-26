# Iteración N — Sensores del teléfono y respuesta háptica

## Objetivo

Capturar acelerómetro y giroscopio del teléfono, mostrarlos en la interfaz y enviarlos a Windows por HID; recibir rumble desde Windows y aplicarlo al vibrador del teléfono.

## Fase N1 — Compatibilidad (validada en hardware)

Dispositivo: `motorola moto g86 power 5G`, Android 15, build `V2VN35.73-37`.

```bash
adb shell dumpsys sensorservice | grep -i -E 'accelerometer|gyroscope'
adb shell dumpsys vibrator_manager | grep -i -A20 'Vibrators:'
```

Resultado:
- Acelerómetro: `icm45621_acc` (TDK, `android.sensor.accelerometer`).
- Giroscopio: `icm45621_gyro` (TDK, `android.sensor.gyroscope`).
- Vibrador: `Vibrator (id=1)`, `supportedEffects = [CLICK, DOUBLE_CLICK, TICK, HEAVY_CLICK, TEXTURE_TICK]`, `capabilitiesFlags = 0` → **sin control de amplitud**.

Consecuencia: la intensidad del rumble se aproxima modulando el ciclo de trabajo de una pulsación repetida; si el vibrador tuviera control de amplitud se usaría el valor 0-255 directamente.

## Descriptor ampliado

| Report ID | Tipo | Tamaño | Contenido |
|---|---|---|---|
| 1 | Input | 9 bytes | Gamepad (sin cambios). |
| 2 | Input | 12 bytes | Acel X/Y/Z + Giro X/Y/Z, `int16` little-endian, escala 1/1000 (m/s² y rad/s). Colección vendor-defined `0xFF00`. |
| 3 | Output | 2 bytes | Intensidad de rumble para motores izquierdo y derecho (0-255). |

El descriptor sigue declarando `SUBCLASS2_GAMEPAD`; los reportes nuevos son genéricos y requieren un cliente HID en Windows que conozca este formato.

## Archivos

| Archivo | Explicación |
|---|---|
| `sensor/SensorSnapshot.kt` | `Vector3` y estado de disponibilidad/lecturas. |
| `sensor/DeviceSensorsController.kt` | `SensorEventListener` para acelerómetro y giroscopio a `SENSOR_DELAY_UI`. |
| `sensor/SensorReportEncoder.kt` | Codifica el Report ID 2 de 12 bytes. |
| `sensor/SensorHidSender.kt` | Envía el Report ID 2 al host conectado. |
| `haptic/RumbleMapper.kt` | Lógica pura de intensidad y ciclo de trabajo. |
| `haptic/HapticController.kt` | Aplica vibración con `Vibrator`/`VibratorManager` según capacidades. |
| `hid/HidProbeDescriptor.kt` | Añade Report ID 2 y 3. |
| `hid/HidProbe.kt` | Atiende `onSetReport` y `onInterruptData` para rumble. |
| `ui/LinkPadScreen.kt` | Tarjeta «Sensores del teléfono» y ciclo de vida de sensores/vibrador. |
| `AndroidManifest.xml` | Añade `VIBRATE`. |
| `gradle/libs.versions.toml`, `app/build.gradle.kts` | Añade `lifecycle-runtime-compose` para `LocalLifecycleOwner` sin deprecación. |

## Compilación y pruebas

```bash
export JAVA_HOME=/opt/android-studio/jbr
./gradlew assembleDebug testDebugUnitTest
```

Resultado: **BUILD SUCCESSFUL**, 17 tests unitarios (12 existentes + 5 nuevos):
- Descriptor con tres reportes (72 bits input ID 1, 96 bits input ID 2, 16 bits output ID 3).
- Codificación de sensores (escala, little endian, recorte int16, sensores ausentes).
- Mapeo de rumble (intensidad y ciclo de trabajo).

## Validación en hardware real

- Acelerómetro y giroscopio se muestran en vivo: p. ej. `0.51, -0.11, 9.84 m/s²` y `-0.00, -0.00, 0.00 rad/s` en reposo.
- Nuevo descriptor aceptado: `registerApp -> true`, `onAppStatusChanged(registered=true)`.
- Los sensores se detienen en `ON_STOP` y el vibrador se cancela al detener la app.

**Pendiente de validar con Windows:** recepción del Report ID 2, envío del Report ID 3 (rumble), y regresión del gamepad tras cambiar el descriptor. No existe todavía una utilidad cliente en Windows; habrá que olvidar y volver a emparejar «LinkPad Probe» al probar el descriptor nuevo.

## Riesgos

- Windows no consume reportes vendor-defined sin software específico.
- El rumble de juegos genéricos no está garantizado sobre HID estándar.
- El vibrador no tiene control de amplitud: la intensidad es aproximada.
- Cambiar el descriptor invalida el emparejamiento previo.
