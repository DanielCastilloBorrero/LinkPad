package com.example.linkpad.core

/**
 * Botones lógicos del GameSir X5 Lite, independientes de Android y del reporte HID.
 *
 * El orden de declaración se usará en la fase 5 como orden de bits del reporte.
 */
enum class GamepadButton {
    A,
    B,
    C,
    X,
    Y,
    Z,
    L1,
    R1,
    L2,
    R2,
    SELECT,
    START,
    MODE,
    THUMBL,
    THUMBR,
}
