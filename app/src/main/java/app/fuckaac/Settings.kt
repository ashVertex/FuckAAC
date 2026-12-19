package app.fuckaac

import android.annotation.SuppressLint
import android.bluetooth.BluetoothCodecConfig
import android.content.Context

/** Ajustes de LDAC. 0 significa «automático»: decide el móvil. */
data class LdacConfig(val sampleRate: Int, val bitsPerSample: Int, val quality: Int)

enum class LdacPreset { AUTO, FIDELITY, HIRES, CUSTOM }

object Ldac {
    // Valores de codecSpecific1 que entiende la pila Bluetooth de Android.
    const val QUALITY_HIGH = 1000
    const val QUALITY_STANDARD = 1001
    const val QUALITY_CONNECTION = 1002
    const val QUALITY_ADAPTIVE = 1003

    val SAMPLE_RATES = intArrayOf(
        BluetoothCodecConfig.SAMPLE_RATE_44100,
        BluetoothCodecConfig.SAMPLE_RATE_48000,
        BluetoothCodecConfig.SAMPLE_RATE_88200,
        BluetoothCodecConfig.SAMPLE_RATE_96000,
    )
    val BITS = intArrayOf(
        BluetoothCodecConfig.BITS_PER_SAMPLE_16,
        BluetoothCodecConfig.BITS_PER_SAMPLE_24,
        BluetoothCodecConfig.BITS_PER_SAMPLE_32,
    )
    val QUALITIES = intArrayOf(QUALITY_ADAPTIVE, QUALITY_HIGH, QUALITY_STANDARD, QUALITY_CONNECTION)

    fun config(preset: LdacPreset, custom: LdacConfig): LdacConfig = when (preset) {
        LdacPreset.AUTO -> LdacConfig(0, 0, 0)
        // Casi toda la música está a 44,1 kHz: así el móvil no tiene que convertirla.
        LdacPreset.FIDELITY -> LdacConfig(
            BluetoothCodecConfig.SAMPLE_RATE_44100,
            BluetoothCodecConfig.BITS_PER_SAMPLE_24,
            QUALITY_HIGH,
        )
        LdacPreset.HIRES -> LdacConfig(
            BluetoothCodecConfig.SAMPLE_RATE_96000,
            BluetoothCodecConfig.BITS_PER_SAMPLE_24,
            QUALITY_HIGH,
        )
        LdacPreset.CUSTOM -> custom
    }

    fun rateName(rate: Int): String = when (rate) {
        BluetoothCodecConfig.SAMPLE_RATE_44100 -> "44,1 kHz"
        BluetoothCodecConfig.SAMPLE_RATE_48000 -> "48 kHz"
        BluetoothCodecConfig.SAMPLE_RATE_88200 -> "88,2 kHz"
        BluetoothCodecConfig.SAMPLE_RATE_96000 -> "96 kHz"
        else -> "Automática"
    }

    fun bitsName(bits: Int): String = when (bits) {
        BluetoothCodecConfig.BITS_PER_SAMPLE_16 -> "16 bits"
        BluetoothCodecConfig.BITS_PER_SAMPLE_24 -> "24 bits"
        BluetoothCodecConfig.BITS_PER_SAMPLE_32 -> "32 bits"
        else -> "Automático"
    }

    /** A 44,1 y 88,2 kHz, LDAC usa 909/606/303 kbps en lugar de 990/660/330. */
    fun qualityName(quality: Int, rate: Int = 0): String {
        val family44 = rate == BluetoothCodecConfig.SAMPLE_RATE_44100 ||
            rate == BluetoothCodecConfig.SAMPLE_RATE_88200
        return when (quality) {
            QUALITY_HIGH -> if (family44) "909 kbps · calidad" else "990 kbps · calidad"
            QUALITY_STANDARD -> if (family44) "606 kbps · normal" else "660 kbps · normal"
            QUALITY_CONNECTION -> if (family44) "303 kbps · conexión" else "330 kbps · conexión"
            QUALITY_ADAPTIVE -> "Adaptativa según la conexión"
            else -> "Automática"
        }
    }
}

object Settings {
    /** Códecs A2DP que conoce Android, en el orden en que se muestran. AAC no está: es el enemigo. */
    @Suppress("DEPRECATION")
    @SuppressLint("InlinedApi") // Constantes: el número vale igual en versiones anteriores.
    val KNOWN_CODECS = listOf(
        BluetoothCodecConfig.SOURCE_CODEC_TYPE_SBC,
        BluetoothCodecConfig.SOURCE_CODEC_TYPE_LDAC,
        BluetoothCodecConfig.SOURCE_CODEC_TYPE_APTX,
        BluetoothCodecConfig.SOURCE_CODEC_TYPE_APTX_HD,
        BluetoothCodecConfig.SOURCE_CODEC_TYPE_LC3,
        BluetoothCodecConfig.SOURCE_CODEC_TYPE_OPUS,
    )

    private const val KEY_ENABLED = "enabled"
    private const val KEY_CODEC = "codec"
    private const val KEY_ASKED_BATTERY = "asked_battery"
    private const val KEY_HAPTICS = "haptics"
    private const val KEY_PHONE_CODECS = "phone_codecs"
    private const val KEY_LDAC_PRESET = "ldac_preset"
    private const val KEY_LDAC_RATE = "ldac_rate"
    private const val KEY_LDAC_BITS = "ldac_bits"
    private const val KEY_LDAC_QUALITY = "ldac_quality"

    private fun prefs(context: Context) =
        context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun isEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_ENABLED, true)

    fun setEnabled(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean(KEY_ENABLED, value).apply()

    fun codec(context: Context): Int =
        prefs(context).getInt(KEY_CODEC, BluetoothCodecConfig.SOURCE_CODEC_TYPE_SBC)
            .takeIf { it != BluetoothCodecConfig.SOURCE_CODEC_TYPE_AAC }
            ?: BluetoothCodecConfig.SOURCE_CODEC_TYPE_SBC

    fun setCodec(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_CODEC, value).apply()

    fun haptics(context: Context): Int = prefs(context).getInt(KEY_HAPTICS, Haptics.NORMAL)

    fun setHaptics(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_HAPTICS, value).apply()

    /** Códecs que ha declarado el móvil la última vez que hubo auriculares; null si nunca. */
    fun phoneCodecs(context: Context): Set<Int>? =
        prefs(context).getStringSet(KEY_PHONE_CODECS, null)?.mapNotNull { it.toIntOrNull() }?.toSet()

    fun setPhoneCodecs(context: Context, value: Set<Int>) =
        prefs(context).edit().putStringSet(KEY_PHONE_CODECS, value.map { it.toString() }.toSet())
            .apply()

    fun ldacPreset(context: Context): LdacPreset =
        LdacPreset.entries.getOrNull(prefs(context).getInt(KEY_LDAC_PRESET, 0)) ?: LdacPreset.AUTO

    fun setLdacPreset(context: Context, value: LdacPreset) =
        prefs(context).edit().putInt(KEY_LDAC_PRESET, value.ordinal).apply()

    fun ldacCustom(context: Context): LdacConfig {
        val prefs = prefs(context)
        return LdacConfig(
            prefs.getInt(KEY_LDAC_RATE, 0),
            prefs.getInt(KEY_LDAC_BITS, 0),
            prefs.getInt(KEY_LDAC_QUALITY, 0),
        )
    }

    fun setLdacCustom(context: Context, value: LdacConfig) =
        prefs(context).edit()
            .putInt(KEY_LDAC_RATE, value.sampleRate)
            .putInt(KEY_LDAC_BITS, value.bitsPerSample)
            .putInt(KEY_LDAC_QUALITY, value.quality)
            .apply()

    fun ldac(context: Context): LdacConfig = Ldac.config(ldacPreset(context), ldacCustom(context))

    /** Devuelve true solo la primera vez, para pedir la exención de batería una única vez. */
    fun firstBatteryAsk(context: Context): Boolean {
        val prefs = prefs(context)
        if (prefs.getBoolean(KEY_ASKED_BATTERY, false)) return false
        prefs.edit().putBoolean(KEY_ASKED_BATTERY, true).apply()
        return true
    }
}
