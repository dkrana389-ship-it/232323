package com.glasscall.app

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class CallActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        applyBackdrop()
        setContent {
            CallScreen(onClose = { finish() })
        }
    }

    /**
     * Android 12+: the wallpaper behind this translucent window is blurred by the system.
     * Older devices (or blur disabled): a soft dusk gradient is used instead.
     */
    private fun applyBackdrop() {
        val blurOk = Build.VERSION.SDK_INT >= 31 && windowManager.isCrossWindowBlurEnabled
        if (blurOk) {
            window.setBackgroundDrawable(ColorDrawable(Color.argb(70, 12, 8, 30)))
            window.setBackgroundBlurRadius(120)
        } else {
            window.setBackgroundDrawable(
                GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(0xFF140E30.toInt(), 0xFF3B1C58.toInt(), 0xFF8A3A5E.toInt())
                )
            )
        }
    }
}
