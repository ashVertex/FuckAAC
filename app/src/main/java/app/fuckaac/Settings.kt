package app.fuckaac

import android.annotation.SuppressLint
import android.bluetooth.BluetoothCodecConfig
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Ajustes de LDAC. 0 significa «automático»: decide el móvil. */
data class LdacConfig(val sampleRate: Int, val bitsPerSample: Int, val quality: Int)

/** Preajustes que trae la app. AUTO deja que el móvil decida (normalmente, calidad adaptativa). */
enum class LdacPreset { AUTO, FIDELITY, HIRES, BALANCED, STABLE, CUSTOM }

/** Preajuste guardado por el usuario desde «Personalizado». */
data class SavedPreset(val id: Long, val name: String, val config: LdacConfig)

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
            BluetoothCodecConfig.SAMPLE_RATE_48000,
            BluetoothCodecConfig.BITS_PER_SAMPLE_24,
            QUALITY_HIGH,
        )
        LdacPreset.HIRES -> LdacConfig(
            BluetoothCodecConfig.SAMPLE_RATE_96000,
            BluetoothCodecConfig.BITS_PER_SAMPLE_32,
            QUALITY_HIGH,
        )
        LdacPreset.BALANCED -> LdacConfig(
            BluetoothCodecConfig.SAMPLE_RATE_48000,
            BluetoothCodecConfig.BITS_PER_SAMPLE_24,
            QUALITY_STANDARD,
        )
        LdacPreset.STABLE -> LdacConfig(
            BluetoothCodecConfig.SAMPLE_RATE_44100,
            BluetoothCodecConfig.BITS_PER_SAMPLE_16,
            QUALITY_CONNECTION,
        )
        LdacPreset.CUSTOM -> custom
    }

    fun rateName(context: Context, rate: Int): String = when (rate) {
        BluetoothCodecConfig.SAMPLE_RATE_44100 -> context.getString(R.string.rate_44)
        BluetoothCodecConfig.SAMPLE_RATE_48000 -> "48 kHz"
        BluetoothCodecConfig.SAMPLE_RATE_88200 -> context.getString(R.string.rate_88)
        BluetoothCodecConfig.SAMPLE_RATE_96000 -> "96 kHz"
        else -> context.getString(R.string.auto_rate)
    }

    fun bitsName(context: Context, bits: Int): String = when (bits) {
        BluetoothCodecConfig.BITS_PER_SAMPLE_16 -> "16 bits"
        BluetoothCodecConfig.BITS_PER_SAMPLE_24 -> "24 bits"
        BluetoothCodecConfig.BITS_PER_SAMPLE_32 -> "32 bits"
        else -> context.getString(R.string.auto_bits)
    }

    /** Resumen de una configuración: «44,1 kHz · 24 bits · 909 kbps». */
    fun describe(context: Context, config: LdacConfig): String =
        if (config == LdacConfig(0, 0, 0)) context.getString(R.string.ldac_auto) else listOf(
        rateName(context, config.sampleRate),
        bitsName(context, config.bitsPerSample),
        kbps(config.quality, config.sampleRate)?.let { "$it kbps" }
            ?: qualityName(context, config.quality, config.sampleRate),
    ).joinToString(" · ")

    /** A 44,1 y 88,2 kHz, LDAC usa 909/606/303 kbps en lugar de 990/660/330. */
    fun kbps(quality: Int, rate: Int): Int? {
        val family44 = rate == BluetoothCodecConfig.SAMPLE_RATE_44100 ||
            rate == BluetoothCodecConfig.SAMPLE_RATE_88200
        return when (quality) {
            QUALITY_HIGH -> if (family44) 909 else 990
            QUALITY_STANDARD -> if (family44) 606 else 660
            QUALITY_CONNECTION -> if (family44) 303 else 330
            else -> null
        }
    }

    fun qualityName(context: Context, quality: Int, rate: Int = 0): String {
        val kbps = kbps(quality, rate)
        return when (quality) {
            QUALITY_HIGH -> context.getString(R.string.q_high, kbps)
            QUALITY_STANDARD -> context.getString(R.string.q_standard, kbps)
            QUALITY_CONNECTION -> context.getString(R.string.q_connection, kbps)
            QUALITY_ADAPTIVE -> context.getString(R.string.q_adaptive)
            else -> context.getString(R.string.auto_quality)
        }
    }
}

object Settings {
    /** Códecs A2DP que conoce Android, en el orden en que se muestran. AAC va aparte, al final. */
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
    private const val KEY_HAPTICS = "haptic_strength"
    private const val KEY_PHONE_CODECS = "phone_codecs"
    private const val KEY_LDAC_CHOICE = "ldac_choice"
    private const val KEY_LDAC_SAVED = "ldac_saved"
    private const val USER_PREFIX = "user:"
    private const val KEY_ACCENT = "accent"
    private const val KEY_ACCENT_CUSTOM = "accent_custom"
    private const val KEY_ACCENT_CUSTOM_NAME = "accent_custom_name"
    private const val KEY_NOTIFY_NEW = "notify_new"
    private const val KEY_LIGHT = "light_theme"
    private const val KEY_HIDE_UNSUPPORTED = "hide_unsupported"
    private const val KEY_DEVICE_CODEC = "device_codec_"
    private const val KEY_DEVICE_LDAC = "device_ldac_"
    private const val KEY_DEVICE_CODECS = "device_codecs_"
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

    fun setCodec(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_CODEC, value).apply()

    fun haptics(context: Context): Int = prefs(context).getInt(KEY_HAPTICS, Haptics.DEFAULT)

    fun setHaptics(context: Context, value: Int) =
        prefs(context).edit().putInt(KEY_HAPTICS, value).apply()

    /** Códecs que ha declarado el móvil la última vez que hubo auriculares; null si nunca. */
    fun phoneCodecs(context: Context): Set<Int>? =
        prefs(context).getStringSet(KEY_PHONE_CODECS, null)?.mapNotNull { it.toIntOrNull() }?.toSet()

    fun setPhoneCodecs(context: Context, value: Set<Int>) =
        prefs(context).edit().putStringSet(KEY_PHONE_CODECS, value.map { it.toString() }.toSet())
            .apply()

    /** Preajuste elegido: el nombre de un [LdacPreset] o «user:<id>» para uno guardado. */
    fun ldacChoice(context: Context): String =
        prefs(context).getString(KEY_LDAC_CHOICE, null) ?: LdacPreset.AUTO.name

    fun setLdacChoice(context: Context, value: String) =
        prefs(context).edit().putString(KEY_LDAC_CHOICE, value).apply()

    fun choiceOf(preset: LdacPreset) = preset.name

    fun choiceOf(saved: SavedPreset) = USER_PREFIX + saved.id

    fun savedPresets(context: Context): List<SavedPreset> {
        val json = prefs(context).getString(KEY_LDAC_SAVED, null) ?: return emptyList()
        return try {
            val array = JSONArray(json)
            (0 until array.length()).map { i ->
                val item = array.getJSONObject(i)
                SavedPreset(
                    item.getLong("id"),
                    item.getString("name"),
                    LdacConfig(item.getInt("rate"), item.getInt("bits"), item.getInt("quality")),
                )
            }
        } catch (e: org.json.JSONException) {
            emptyList()
        }
    }

    fun setSavedPresets(context: Context, value: List<SavedPreset>) {
        val array = JSONArray()
        for (preset in value) {
            array.put(
                JSONObject()
                    .put("id", preset.id)
                    .put("name", preset.name)
                    .put("rate", preset.config.sampleRate)
                    .put("bits", preset.config.bitsPerSample)
                    .put("quality", preset.config.quality)
            )
        }
        prefs(context).edit().putString(KEY_LDAC_SAVED, array.toString()).apply()
    }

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

    /** Configuración de LDAC que hay que aplicar según el preajuste elegido. */
    fun ldac(context: Context): LdacConfig = ldacConfig(context, ldacChoice(context))

    /** Configuración de un preajuste: el nombre de un [LdacPreset] o «user:<id>». */
    fun ldacConfig(context: Context, choice: String): LdacConfig {
        if (choice.startsWith(USER_PREFIX)) {
            val id = choice.removePrefix(USER_PREFIX).toLongOrNull()
            return savedPresets(context).firstOrNull { it.id == id }?.config
                ?: Ldac.config(LdacPreset.AUTO, ldacCustom(context))
        }
        val preset = LdacPreset.entries.firstOrNull { it.name == choice } ?: LdacPreset.AUTO
        return Ldac.config(preset, ldacCustom(context))
    }

    /** Nombre que se muestra de un preajuste. */
    fun ldacChoiceName(context: Context, choice: String): String {
        if (choice.startsWith(USER_PREFIX)) {
            val id = choice.removePrefix(USER_PREFIX).toLongOrNull()
            return savedPresets(context).firstOrNull { it.id == id }?.name
                ?: context.getString(R.string.ldac_auto)
        }
        return context.getString(
            when (LdacPreset.entries.firstOrNull { it.name == choice } ?: LdacPreset.AUTO) {
                LdacPreset.AUTO -> R.string.ldac_auto
                LdacPreset.FIDELITY -> R.string.ldac_fidelity
                LdacPreset.HIRES -> R.string.ldac_hires
                LdacPreset.BALANCED -> R.string.ldac_balanced
                LdacPreset.STABLE -> R.string.ldac_stable
                LdacPreset.CUSTOM -> R.string.ldac_custom
            }
        )
    }

    fun accent(context: Context): String? = prefs(context).getString(KEY_ACCENT, null)

    fun setAccent(context: Context, value: String) =
        prefs(context).edit().putString(KEY_ACCENT, value).apply()

    /** Color personalizado (ARGB opaco), o null si nunca se ha creado. */
    fun customAccent(context: Context): Int? =
        prefs(context).takeIf { it.contains(KEY_ACCENT_CUSTOM) }?.getInt(KEY_ACCENT_CUSTOM, 0)

    /** Nombre que el usuario dio al color personalizado; null si no le puso ninguno. */
    fun customAccentName(context: Context): String? =
        prefs(context).getString(KEY_ACCENT_CUSTOM_NAME, null)?.takeIf { it.isNotBlank() }

    fun setCustomAccent(context: Context, color: Int, name: String?) = prefs(context).edit()
        .putInt(KEY_ACCENT_CUSTOM, color)
        .putString(KEY_ACCENT_CUSTOM_NAME, name?.trim()?.ifEmpty { null })
        .putString(KEY_ACCENT, Accent.CUSTOM)
        .apply()

    /** Ocultar de las listas los códecs que no admiten el móvil o los auriculares. */
    fun hideUnsupported(context: Context): Boolean =
        prefs(context).getBoolean(KEY_HIDE_UNSUPPORTED, false)

    fun setHideUnsupported(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean(KEY_HIDE_UNSUPPORTED, value).apply()

    /** Tema claro; por defecto, el oscuro. */
    fun lightTheme(context: Context): Boolean = prefs(context).getBoolean(KEY_LIGHT, false)

    fun setLightTheme(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean(KEY_LIGHT, value).apply()

    /** Avisar cuando se conecta un dispositivo que FuckAAC aún no controla. */
    fun notifyNew(context: Context): Boolean = prefs(context).getBoolean(KEY_NOTIFY_NEW, true)

    fun setNotifyNew(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean(KEY_NOTIFY_NEW, value).apply()

    // --- Ajustes propios de cada dispositivo. Sin ellos, se usan los generales. ---

    private fun key(prefix: String, address: String) = prefix + address.uppercase()

    /** Códec propio del dispositivo, o null si usa el general. */
    fun deviceCodec(context: Context, address: String): Int? =
        prefs(context).getInt(key(KEY_DEVICE_CODEC, address), -1).takeIf { it >= 0 }

    fun setDeviceCodec(context: Context, address: String, value: Int?) = prefs(context).edit().apply {
        if (value == null) remove(key(KEY_DEVICE_CODEC, address))
        else putInt(key(KEY_DEVICE_CODEC, address), value)
    }.apply()

    /** Preajuste de LDAC propio del dispositivo, o null si usa el general. */
    fun deviceLdac(context: Context, address: String): String? =
        prefs(context).getString(key(KEY_DEVICE_LDAC, address), null)

    fun setDeviceLdac(context: Context, address: String, value: String?) = prefs(context).edit().apply {
        if (value == null) remove(key(KEY_DEVICE_LDAC, address))
        else putString(key(KEY_DEVICE_LDAC, address), value)
    }.apply()

    /** Códec que se aplica a ese dispositivo: el suyo o, si no tiene, el general. */
    fun codecFor(context: Context, address: String): Int =
        deviceCodec(context, address) ?: codec(context)

    /** LDAC que se aplica a ese dispositivo: su preajuste o, si no tiene, el general. */
    fun ldacFor(context: Context, address: String): LdacConfig =
        ldacConfig(context, deviceLdac(context, address) ?: ldacChoice(context))

    /** Códecs que ofreció el dispositivo la última vez que estuvo conectado; null si nunca. */
    fun deviceCodecs(context: Context, address: String): Set<Int>? =
        prefs(context).getStringSet(key(KEY_DEVICE_CODECS, address), null)
            ?.mapNotNull { it.toIntOrNull() }?.toSet()

    fun setDeviceCodecs(context: Context, address: String, value: Set<Int>) =
        prefs(context).edit()
            .putStringSet(key(KEY_DEVICE_CODECS, address), value.map { it.toString() }.toSet())
            .apply()

    /** Olvida los ajustes de un dispositivo al quitarlo de la app. */
    fun forgetDevice(context: Context, address: String) = prefs(context).edit()
        .remove(key(KEY_DEVICE_CODEC, address))
        .remove(key(KEY_DEVICE_LDAC, address))
        .remove(key(KEY_DEVICE_CODECS, address))
        .apply()

    /** Devuelve true solo la primera vez, para pedir la exención de batería una única vez. */
    fun firstBatteryAsk(context: Context): Boolean {
        val prefs = prefs(context)
        if (prefs.getBoolean(KEY_ASKED_BATTERY, false)) return false
        prefs.edit().putBoolean(KEY_ASKED_BATTERY, true).apply()
        return true
    }
}
