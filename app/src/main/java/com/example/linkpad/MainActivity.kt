package com.example.linkpad

import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.linkpad.input.GamepadInputController
import com.example.linkpad.ui.LinkPadScreen
import com.example.linkpad.ui.theme.LinkPadTheme

class MainActivity : ComponentActivity() {

    private lateinit var inputController: GamepadInputController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        inputController = GamepadInputController()
        inputController.start(this)

        val autoProbe = intent.getBooleanExtra(EXTRA_AUTO_PROBE, false)
        setContent {
            LinkPadTheme {
                LinkPadScreen(
                    autoProbe = autoProbe,
                    inputController = inputController,
                )
            }
        }
    }

    override fun onDestroy() {
        inputController.stop()
        super.onDestroy()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (inputController.onKeyEvent(event)) return true
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (inputController.onGenericMotionEvent(event)) return true
        return super.dispatchGenericMotionEvent(event)
    }

    companion object {
        /** Permite lanzar el probe con --ez auto_probe true desde ADB. */
        const val EXTRA_AUTO_PROBE = "auto_probe"
    }
}
