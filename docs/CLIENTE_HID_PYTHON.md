# Cliente HID de pruebas en Python

Permite probar LinkPad desde un PC con **hidapi** (Linux con BlueZ; también portable a Windows 11).

Reportes soportados (definidos en `hid/HidProbeDescriptor.kt`):

| Report ID | Dirección | Tamaño | Contenido |
|---|---|---|---|
| 1 | Teléfono → PC | 9 bytes | Gamepad |
| 2 | Teléfono → PC | 12 bytes | Acelerómetro y giroscopio (`int16` LE / 1000) |
| 3 | PC → Teléfono | 2 bytes | Rumble (motor izquierdo, motor derecho) |

## Instalación

```bash
cd /home/daniel/AndroidStudioProjects/LinkPad
python3 -m venv .venv
.venv/bin/pip install -r tools/requirements.txt
```

En Debian/Ubuntu puede ser necesario `sudo apt install python3-venv libhidapi-hidraw0`.

## Permisos en Linux

Los `/dev/hidraw*` de este equipo pertenecen a `root:root` con modo `0600`, así que hay dos opciones:

1. Ejecutar el cliente con `sudo .venv/bin/python tools/linkpad_hid_client.py ...`, o
2. Instalar una regla udev para el producto «LinkPad Probe»:

```bash
sudo tee /etc/udev/rules.d/99-linkpad.rules <<'EOF'
SUBSYSTEM=="hidraw", ATTRS{product}=="LinkPad Probe", MODE="0660", GROUP="plugdev"
EOF
sudo udevadm control --reload-rules
sudo udevadm trigger
```

## Preparación del enlace

1. En el teléfono, activar **Opciones de desarrollador → Dispositivo Bluetooth HID** y encender Bluetooth.
2. Abrir LinkPad e iniciar el perfil HID (`Iniciar HID` o `--ez auto_probe true`).
3. En este equipo, si el emparejamiento actual no expone el perfil HID, volver a emparejar:

```bash
bluetoothctl remove 7C:A5:3E:5D:AB:0B
bluetoothctl scan on
# Buscar "LinkPad Probe", luego:
bluetoothctl pair <MAC>
bluetoothctl trust <MAC>
bluetoothctl connect <MAC>
```

## Uso

```bash
.venv/bin/python -m unittest discover -s tools -v
.venv/bin/python tools/linkpad_hid_client.py --list
.venv/bin/python tools/linkpad_hid_client.py --monitor --rate 10 --gamepad
.venv/bin/python tools/linkpad_hid_client.py --rumble 200 120 --duration 2
.venv/bin/python tools/linkpad_hid_client.py   # modo interactivo
```

En modo interactivo: `s` lee un reporte de sensores, `g` uno de gamepad, `r IZQ DER` envía rumble, `p` lo detiene, `q` sale.

## Uso en Windows 11

```powershell
py -m venv .venv
.venv\Scripts\pip install -r tools\requirements.txt
.venv\Scripts\python tools\linkpad_hid_client.py --list
.venv\Scripts\python tools\linkpad_hid_client.py --monitor --rate 10
.venv\Scripts\python tools\linkpad_hid_client.py --rumble 200 120 --duration 2
```

Si Windows reclama el dispositivo como gamepad y bloquea `hid_write`, probar `HidD_SetOutputReport` vía `ctypes`.

## Estado de validación

- ✅ **Compilado y probado por unit tests**: 8/8 tests de decodificación y codificación.
- ⚠️ **Bloqueado en este Linux (BlueZ 5.82)**: se cargó `hidp`, se encendió Bluetooth y se intentó reemparejar, pero Android rechaza el enlace HID (`btm_sec_execute_procedure: Trying to access a secure service from a temp bonding, rejecting`) y `bluetoothctl` no puede registrar un agente de emparejamiento (`Failed to register agent object`). `bluetoothctl connect` devuelve `br-connection-create-socket` y no aparece ningún `/dev/hidraw` del teléfono.
- ⏳ **Pendiente**: probar `--monitor` y `--rumble` sobre Windows 11, donde el emparejamiento HID ya está validado.

## Notas

- El cliente asume los Report IDs 1/2/3 del descriptor actual; si el descriptor cambia, actualizar las constantes y los decodificadores.
- En Linux, además de los permisos hidraw, hace falta el módulo del kernel `hidp` (`sudo modprobe hidp`).
