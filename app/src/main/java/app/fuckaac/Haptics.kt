package app.fuckaac

import android.content.Context
import android.os.VibrationEffect
import android.os.VibratorManager

/**
 * Vibración del botón de encendido. La fuerza va de 0 (desactivada) a 100.
 * Sube la intensidad y también la duración del golpe: así el máximo se nota de verdad,
 * aunque el motor del móvil tenga poco margen de intensidad.
 */
object Haptics {
    const val DEFAULT = 35

    fun play(context: Context, turningOn: Boolean, strength: Int = Settings.haptics(context)) {
        if (strength <= 0) return
        val vibrator = context.getSystemService(VibratorManager::class.java).defaultVibrator
        if (!vibrator.hasVibrator()) return
        val f = strength.coerceIn(1, 100) / 100f
        val amplitude = if (vibrator.hasAmplitudeControl()) {
            (40 + 215 * f).toInt().coerceIn(1, 255)
        } else {
            VibrationEffect.DEFAULT_AMPLITUDE
        }
        val pulse = (8 + 52 * f).toLong() // de 8 ms a 60 ms
        val effect = if (turningOn) {
            // Doble golpe: el segundo algo más corto.
            VibrationEffect.createWaveform(
                longArrayOf(0, pulse, 70, pulse * 3 / 4),
                intArrayOf(0, amplitude, 0, amplitude),
                -1,
            )
        } else {
            VibrationEffect.createOneShot(pulse * 2 / 3, amplitude)
        }
        vibrator.vibrate(effect)
    }
}
