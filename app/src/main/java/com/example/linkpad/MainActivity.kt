package com.example.linkpad

import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.linkpad.ui.navigation.LinkPadRoot
import com.example.linkpad.ui.state.LinkPadViewModel
import com.example.linkpad.ui.theme.LinkPadTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LinkPadViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val autoStartHid = intent.getBooleanExtra(EXTRA_AUTO_PROBE, false)
        setContent {
            LinkPadTheme {
                LinkPadRoot(viewModel = viewModel, autoStartHid = autoStartHid)
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (viewModel.onKeyEvent(event)) return true
        return super.dispatchKeyEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (viewModel.onGenericMotionEvent(event)) return true
        return super.dispatchGenericMotionEvent(event)
    }

    companion object {
        /** Permite lanzar el HID automáticamente: adb shell am start ... --ez auto_probe true */
        const val EXTRA_AUTO_PROBE = "auto_probe"
    }
}
