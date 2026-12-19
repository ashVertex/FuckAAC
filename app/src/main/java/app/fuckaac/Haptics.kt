package app.fuckaac

import android.content.Context
import android.os.VibrationEffect
import android.os.VibrationEffect.Composition
import android.os.VibratorManager

/** Vibración del botón de encendido, con la intensidad elegida en los ajustes. */
object Haptics {
    const val OFF = 0
    const val SOFT = 1
    const val NORMAL = 2
    const val STRONG = 3

    val LEVELS = intArrayOf(OFF, SOFT, NORMAL, STRONG)

    fun name(level: Int): Int = when (level) {
        OFF -> R.string.haptics_off
        SOFT -> R.string.haptics_soft
        STRONG -> R.string.haptics_strong
        else -> R.string.haptics_normal
    }

    /** Encender: doble golpe firme. Apagar: un toque corto y más flojo. */
    fun play(context: Context, turningOn: Boolean, level: Int = Settings.haptics(context)) {
        if (level == OFF) return
        val vibrator = context.getSystemService(VibratorManager::class.java).defaultVibrator
        if (!vibrator.hasVibrator()) return
        val scale = when (level) {
            SOFT -> 0.35f
            STRONG -> 1f
            else -> 0.7f
        }
        val primitives = vibrator.areAllPrimitivesSupported(
            Composition.PRIMITIVE_CLICK,
            Composition.PRIMITIVE_TICK,
        )
        val effect = if (primitives) {
            val composition = VibrationEffect.startComposition()
            if (turningOn) {
                composition.addPrimitive(Composition.PRIMITIVE_CLICK, scale)
                    .addPrimitive(Composition.PRIMITIVE_CLICK, scale * 0.8f, 70)
            } else {
                composition.addPrimitive(Composition.PRIMITIVE_TICK, scale)
            }
            composition.compose()
        } else {
            val amplitude = (255 * scale).toInt().coerceIn(1, 255)
            if (turningOn) {
                VibrationEffect.createWaveform(
                    longArrayOf(0, 25, 70, 20),
                    intArrayOf(0, amplitude, 0, amplitude),
                    -1,
                )
            } else {
                VibrationEffect.createOneShot(15, amplitude)
            }
        }
        vibrator.vibrate(effect)
    }
}
