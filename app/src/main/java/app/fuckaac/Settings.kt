package app.fuckaac

import android.bluetooth.BluetoothCodecConfig
import android.content.Context

object Settings {
    private const val KEY_LDAC = "ldac"

    private fun prefs(context: Context) =
        context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun useLdac(context: Context): Boolean = prefs(context).getBoolean(KEY_LDAC, false)

    fun setUseLdac(context: Context, value: Boolean) =
        prefs(context).edit().putBoolean(KEY_LDAC, value).apply()

    fun codec(context: Context): Int =
        if (useLdac(context)) BluetoothCodecConfig.SOURCE_CODEC_TYPE_LDAC
        else BluetoothCodecConfig.SOURCE_CODEC_TYPE_SBC
}
