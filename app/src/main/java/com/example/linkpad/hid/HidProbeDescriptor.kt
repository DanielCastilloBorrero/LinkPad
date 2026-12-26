package com.example.linkpad.hid

/**
 * Descriptor HID del prototipo de gamepad usado en la fase 2.
 *
 * El objetivo de esta fase NO es fijar un mapeo definitivo de usos, sino comprobar que
 * Android acepta el registro del perfil Bluetooth HID Device con un descriptor válido.
 *
 * Estructura del reporte (Report ID 1, 9 bytes de payload):
 * - 16 botones (2 bytes, usos Button 1..16).
 * - 1 byte de D-pad (hat switch, 0..7, valor 8 = centro).
 * - 4 ejes de 8 bits: X, Y, Z, Rz (sticks izquierdo y derecho).
 * - 2 ejes de 8 bits: Rx, Ry (gatillos izquierdo y derecho).
 *
 * Los botones y ejes se codificarán en la fase 5; aquí solo se valida el registro.
 */
object HidProbeDescriptor {
    const val REPORT_ID: Byte = 1
    const val REPORT_PAYLOAD_SIZE = 9

    private fun b(value: Int): Byte = value.toByte()

    val REPORT_DESCRIPTOR: ByteArray = byteArrayOf(
        b(0x05), b(0x01),                   // Usage Page (Generic Desktop)
        b(0x09), b(0x05),                   // Usage (Game Pad)
        b(0xA1), b(0x01),                   // Collection (Application)
        b(0x85), REPORT_ID,                 //   Report ID (1)

        b(0x05), b(0x09),                   //   Usage Page (Button)
        b(0x19), b(0x01),                   //   Usage Minimum (Button 1)
        b(0x29), b(0x10),                   //   Usage Maximum (Button 16)
        b(0x15), b(0x00),                   //   Logical Minimum (0)
        b(0x25), b(0x01),                   //   Logical Maximum (1)
        b(0x95), b(0x10),                   //   Report Count (16)
        b(0x75), b(0x01),                   //   Report Size (1)
        b(0x81), b(0x02),                   //   Input (Data, Var, Abs) -> 16 bits

        b(0x05), b(0x01),                   //   Usage Page (Generic Desktop)
        b(0x09), b(0x39),                   //   Usage (Hat switch)
        b(0x15), b(0x00),                   //   Logical Minimum (0)
        b(0x25), b(0x07),                   //   Logical Maximum (7)
        b(0x35), b(0x00),                   //   Physical Minimum (0)
        b(0x46), b(0x3B), b(0x01),          //   Physical Maximum (315)
        b(0x65), b(0x14),                   //   Unit (English rotation, degrees)
        b(0x75), b(0x08),                   //   Report Size (8)
        b(0x95), b(0x01),                   //   Report Count (1)
        b(0x81), b(0x42),                   //   Input (Data, Var, Abs, Null) -> 8 bits

        b(0x09), b(0x30),                   //   Usage (X)
        b(0x09), b(0x31),                   //   Usage (Y)
        b(0x09), b(0x32),                   //   Usage (Z)
        b(0x09), b(0x35),                   //   Usage (Rz)
        b(0x15), b(0x00),                   //   Logical Minimum (0)
        b(0x26), b(0xFF), b(0x00),          //   Logical Maximum (255)
        b(0x75), b(0x08),                   //   Report Size (8)
        b(0x95), b(0x04),                   //   Report Count (4)
        b(0x81), b(0x02),                   //   Input (Data, Var, Abs) -> 32 bits

        b(0x09), b(0x33),                   //   Usage (Rx)
        b(0x09), b(0x34),                   //   Usage (Ry)
        b(0x95), b(0x02),                   //   Report Count (2)
        b(0x81), b(0x02),                   //   Input (Data, Var, Abs) -> 16 bits

        b(0xC0)                             // End Collection
    )
}
