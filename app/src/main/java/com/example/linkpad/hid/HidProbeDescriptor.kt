package com.example.linkpad.hid

/**
 * Descriptor HID de LinkPad con tres reportes:
 *
 * - Report ID 1 (Input, 9 bytes): gamepad, sin cambios respecto al prototipo validado.
 * - Report ID 2 (Input, 12 bytes): acelerómetro y giroscopio, 6 enteros int16 little-endian
 *   con escala 1/1000 (m/s² y rad/s), en una colección vendor-defined (0xFF00).
 * - Report ID 3 (Output, 2 bytes): intensidad de rumble para los motores izquierdo y derecho.
 *
 * Los reportes de sensores y rumble son genéricos: requieren un cliente HID en Windows que
 * conozca este formato, ya que los juegos estándar no los consumen automáticamente.
 */
object HidProbeDescriptor {
    const val REPORT_ID: Byte = 1
    const val REPORT_PAYLOAD_SIZE = 9

    const val GAMEPAD_REPORT_ID: Byte = 1
    const val SENSOR_REPORT_ID: Byte = 2
    const val RUMBLE_REPORT_ID: Byte = 3

    const val GAMEPAD_REPORT_SIZE = 9
    const val SENSOR_REPORT_SIZE = 12
    const val RUMBLE_REPORT_SIZE = 2

    private fun b(value: Int): Byte = value.toByte()

    val REPORT_DESCRIPTOR: ByteArray = byteArrayOf(
        // --- Colección principal: Game Pad ---
        b(0x05), b(0x01),                   // Usage Page (Generic Desktop)
        b(0x09), b(0x05),                   // Usage (Game Pad)
        b(0xA1), b(0x01),                   // Collection (Application)
        b(0x85), GAMEPAD_REPORT_ID,         //   Report ID (1)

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

        // Output: rumble (2 bytes)
        b(0x06), b(0x00), b(0xFF),          //   Usage Page (Vendor Defined 0xFF00)
        b(0x09), b(0x01),                   //   Usage (Vendor 1)
        b(0x09), b(0x02),                   //   Usage (Vendor 2)
        b(0x15), b(0x00),                   //   Logical Minimum (0)
        b(0x26), b(0xFF), b(0x00),          //   Logical Maximum (255)
        b(0x75), b(0x08),                   //   Report Size (8)
        b(0x95), b(0x02),                   //   Report Count (2)
        b(0x85), RUMBLE_REPORT_ID,          //   Report ID (3)
        b(0x91), b(0x02),                   //   Output (Data, Var, Abs) -> 16 bits

        b(0xC0),                            // End Collection

        // --- Colección de sensores ---
        b(0x06), b(0x00), b(0xFF),          // Usage Page (Vendor Defined 0xFF00)
        b(0x09), b(0x03),                   // Usage (Vendor 3)
        b(0xA1), b(0x01),                   // Collection (Application)
        b(0x85), SENSOR_REPORT_ID,          //   Report ID (2)
        b(0x09), b(0x04),                   //   Usage (Vendor 4: accel X)
        b(0x09), b(0x05),                   //   Usage (Vendor 5: accel Y)
        b(0x09), b(0x06),                   //   Usage (Vendor 6: accel Z)
        b(0x09), b(0x07),                   //   Usage (Vendor 7: gyro X)
        b(0x09), b(0x08),                   //   Usage (Vendor 8: gyro Y)
        b(0x09), b(0x09),                   //   Usage (Vendor 9: gyro Z)
        b(0x16), b(0x00), b(0x80),          //   Logical Minimum (-32768)
        b(0x26), b(0xFF), b(0x7F),          //   Logical Maximum (32767)
        b(0x75), b(0x10),                   //   Report Size (16)
        b(0x95), b(0x06),                   //   Report Count (6)
        b(0x81), b(0x02),                   //   Input (Data, Var, Abs) -> 96 bits

        b(0xC0)                             // End Collection
    )
}
