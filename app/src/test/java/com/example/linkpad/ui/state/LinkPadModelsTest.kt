package com.example.linkpad.ui.state

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkPadModelsTest {

    @Test
    fun `no afirma HID disponible solo porque Bluetooth este encendido`() {
        val state = HidUiState(
            bluetoothGranted = true,
            notificationsGranted = true,
            bluetoothEnabled = true,
        )
        val diagnostics = buildDiagnostics(state)

        assertEquals(DiagnosticOutcome.CONFIG_REQUIRED, diagnostics.outcome)
        assertFalse(diagnostics.checks.first { it.label == "Servicio Bluetooth HID accesible" }.passed)
    }

    @Test
    fun `permisos pendientes tienen prioridad sobre el resto`() {
        val diagnostics = buildDiagnostics(HidUiState(bluetoothEnabled = true))

        assertEquals(DiagnosticOutcome.MISSING_PERMISSIONS, diagnostics.outcome)
    }

    @Test
    fun `registro y host conectado producen estado correcto`() {
        val state = HidUiState(
            bluetoothGranted = true,
            notificationsGranted = true,
            bluetoothEnabled = true,
            proxyAvailable = true,
            registered = true,
            hostConnected = true,
            hostName = "PC-Windows",
        )
        val diagnostics = buildDiagnostics(state)

        assertEquals(DiagnosticOutcome.OK, diagnostics.outcome)
        assertTrue(diagnostics.checks.all { it.passed })
        assertEquals("PC-Windows", diagnostics.checks.last().detail)
    }

    @Test
    fun `modelo de mando se construye desde el estado real`() {
        val state = com.example.linkpad.core.GamepadState(
            buttons = setOf(com.example.linkpad.core.GamepadButton.A),
            leftStickX = 0.5f,
        )
        val ui = ControllerUiState.from(state, connected = true)

        assertTrue(ui.isUsbConnected)
        assertEquals(0.5f, ui.leftStickX)
        assertTrue(com.example.linkpad.core.GamepadButton.A in ui.activeButtons)
    }
}
