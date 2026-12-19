package com.example.myapplication.utils

import android.content.Context
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object FeedbackUtils {

    // Haptic feedback when photo is captured
    fun captureHaptic(context: Context) {
        vibrate(context, 50)
    }

    // Haptic feedback when analysis starts
    fun analyzeHaptic(context: Context) {
        vibrate(context, 30)
    }

    // Success haptic + sound when result is ready
    fun successFeedback(context: Context) {
        vibrate(context, 100)
        // Double vibration for success
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val vibrator = getVibrator(context)
            val pattern = longArrayOf(0, 80, 100, 80)
            vibrator?.vibrate(
                VibrationEffect.createWaveform(pattern, -1)
            )
        }
    }

    // Error haptic
    fun errorFeedback(context: Context) {
        vibrate(context, 200)
    }

    private fun vibrate(context: Context, durationMs: Long) {
        val vibrator = getVibrator(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(
                VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(durationMs)
        }
    }

    private fun getVibrator(context: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }
}