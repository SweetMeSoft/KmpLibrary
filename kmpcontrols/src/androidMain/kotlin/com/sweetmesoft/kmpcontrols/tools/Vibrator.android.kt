package com.sweetmesoft.kmpcontrols.tools

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import com.sweetmesoft.kmpbase.BaseAndroid.Companion.getContext

actual object Vibrator {
    @SuppressLint("MissingPermission")
    actual fun vibrate() {
        val context = getContext()
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.VIBRATE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService<VibratorManager>()
            if (vibratorManager != null) {
                if (vibratorManager.defaultVibrator.hasVibrator()) {
                    val vibrationEffect =
                        VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
                    vibratorManager.defaultVibrator.vibrate(vibrationEffect)
                }
            }
        } else {
            val vibrator = context.getSystemService<Vibrator>()
            vibrator?.vibrate(10)
        }
    }
}