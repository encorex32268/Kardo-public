package com.lihan.kardo.feature.barcode.presentation.component

import android.app.Activity
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Temporarily boosts window screen brightness to maximum while active and resumed,
 * restoring the previous brightness on pause or disposal.
 */
@Composable
internal fun ScreenBrightnessEffect(enabled: Boolean = true) {
    if (!enabled) return
    val activity = LocalContext.current as? Activity ?: return
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(activity, lifecycleOwner) {
        val window = activity.window
        val originalBrightness = window.attributes.screenBrightness

        fun applyBoost() {
            val params = window.attributes
            params.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
            window.attributes = params
        }

        fun restore() {
            val params = window.attributes
            params.screenBrightness = originalBrightness
            window.attributes = params
        }

        applyBoost()
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> restore()
                Lifecycle.Event.ON_RESUME -> applyBoost()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            restore()
        }
    }
}
