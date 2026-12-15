package app.fuckaac

import android.annotation.SuppressLint
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothCodecConfig
import android.bluetooth.BluetoothCodecStatus
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.companion.CompanionDeviceManager
import android.content.Context
import android.os.SystemClock
import android.util.Log
import java.lang.reflect.InvocationTargetException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

const val TAG = "FuckAAC"

enum class Outcome { APPLIED, FELL_BACK, FAILED, NOT_LINKED }

/** Lee y cambia el códec A2DP. Todo salvo [worker] y [isLinked] bloquea: úsalo desde [worker]. */
@SuppressLint("MissingPermission")
object CodecSwitcher {
    /** Un solo hilo, para que dos cambios nunca se pisen. */
    val worker: ExecutorService = Executors.newSingleThreadExecutor()

    private const val POLL_MS = 300L

    // API interna: Android la permite a las apps vinculadas al dispositivo (CompanionDeviceManager).
    private val getStatus by lazy {
        BluetoothA2dp::class.java.getMethod("getCodecStatus", BluetoothDevice::class.java)
    }
    private val setPreference by lazy {
        BluetoothA2dp::class.java.getMethod(
            "setCodecConfigPreference",
            BluetoothDevice::class.java,
            BluetoothCodecConfig::class.java,
        )
    }

    /** Falso si esta versión de Android oculta la API de códecs a las apps. */
    val isSupported: Boolean by lazy {
        (call { getStatus; setPreference; true } ?: false)
            .also { Log.i(TAG, "API de códecs accesible: $it") }
    }

    fun isLinked(context: Context, device: BluetoothDevice): Boolean =
        context.getSystemService(CompanionDeviceManager::class.java).myAssociations
            .any { it.deviceMacAddress?.toString().equals(device.address, ignoreCase = true) }

    /** Ejecuta [block] con el perfil A2DP, o devuelve null si Bluetooth no responde. */
    fun <T> withA2dp(context: Context, block: (BluetoothA2dp) -> T): T? {
        val adapter = context.getSystemService(BluetoothManager::class.java).adapter ?: return null
        val ready = CountDownLatch(1)
        var proxy: BluetoothA2dp? = null
        val listener = object : BluetoothProfile.ServiceListener {
            override fun onServiceConnected(profile: Int, service: BluetoothProfile) {
                proxy = service as BluetoothA2dp
                ready.countDown()
            }

            override fun onServiceDisconnected(profile: Int) = Unit
        }
        if (!adapter.getProfileProxy(context.applicationContext, listener, BluetoothProfile.A2DP)) {
            return null
        }
        ready.await(2, TimeUnit.SECONDS)
        val a2dp = proxy ?: return null
        return try {
            block(a2dp)
        } finally {
            adapter.closeProfileProxy(BluetoothProfile.A2DP, a2dp)
        }
    }

    /** Aplica el códec elegido; si es LDAC y no se puede, recurre a SBC. */
    fun apply(context: Context, a2dp: BluetoothA2dp, device: BluetoothDevice): Outcome {
        if (!isLinked(context, device)) return Outcome.NOT_LINKED
        val target = Settings.codec(context)
        return when {
            switchTo(a2dp, device, target) -> Outcome.APPLIED
            target == BluetoothCodecConfig.SOURCE_CODEC_TYPE_LDAC &&
                switchTo(a2dp, device, BluetoothCodecConfig.SOURCE_CODEC_TYPE_SBC) ->
                Outcome.FELL_BACK
            else -> Outcome.FAILED
        }
    }

    fun currentCodec(a2dp: BluetoothA2dp, device: BluetoothDevice): Int? =
        status(a2dp, device)?.codecConfig?.codecType

    private fun switchTo(a2dp: BluetoothA2dp, device: BluetoothDevice, type: Int): Boolean {
        // Recién conectados, la lista de códecs puede tardar: está completa cuando incluye SBC.
        val status = poll(2_000) {
            status(a2dp, device)?.takeIf {
                it.capability(BluetoothCodecConfig.SOURCE_CODEC_TYPE_SBC) != null
            }
        } ?: return false
        if (status.codecConfig?.codecType != type) {
            val capability = status.capability(type)
            if (capability == null) {
                Log.i(TAG, "${codecName(type)} no está entre los códecs disponibles")
                return false
            }
            if (!request(a2dp, device, capability)) return false
        }
        // Dos lecturas seguidas iguales: así no damos por bueno un cambio que se revierte al momento.
        var matches = 0
        return poll(2_500) {
            matches = if (currentCodec(a2dp, device) == type) matches + 1 else 0
            true.takeIf { matches >= 2 }
        } ?: false
    }

    private fun request(
        a2dp: BluetoothA2dp,
        device: BluetoothDevice,
        capability: BluetoothCodecConfig,
    ): Boolean {
        // Android rechaza la petición si no lleva un único valor de cada parámetro: pedimos el mayor.
        val config = BluetoothCodecConfig.Builder()
            .setCodecType(capability.codecType)
            .setCodecPriority(BluetoothCodecConfig.CODEC_PRIORITY_HIGHEST)
            .setSampleRate(capability.sampleRate.takeHighestOneBit())
            .setBitsPerSample(capability.bitsPerSample.takeHighestOneBit())
            .setChannelMode(capability.channelMode.takeHighestOneBit())
            .build()
        Log.i(TAG, "Pidiendo $config")
        return call { setPreference.invoke(a2dp, device, config); true } ?: false
    }

    private fun status(a2dp: BluetoothA2dp, device: BluetoothDevice): BluetoothCodecStatus? =
        call { getStatus.invoke(a2dp, device) as BluetoothCodecStatus? }

    private fun BluetoothCodecStatus.capability(type: Int) =
        codecsSelectableCapabilities.firstOrNull { it.codecType == type }

    private fun <T> call(block: () -> T): T? = try {
        block()
    } catch (e: InvocationTargetException) {
        Log.e(TAG, "Bluetooth ha rechazado la llamada", e.targetException)
        null
    } catch (e: ReflectiveOperationException) {
        Log.e(TAG, "Esta versión de Android no da acceso a la API de códecs", e)
        null
    }

    private fun <T : Any> poll(timeoutMs: Long, read: () -> T?): T? {
        val deadline = SystemClock.elapsedRealtime() + timeoutMs
        while (true) {
            read()?.let { return it }
            if (SystemClock.elapsedRealtime() >= deadline) return null
            Thread.sleep(POLL_MS)
        }
    }
}

fun codecName(type: Int): String = when (type) {
    BluetoothCodecConfig.SOURCE_CODEC_TYPE_SBC -> "SBC"
    BluetoothCodecConfig.SOURCE_CODEC_TYPE_AAC -> "AAC"
    BluetoothCodecConfig.SOURCE_CODEC_TYPE_APTX -> "aptX"
    BluetoothCodecConfig.SOURCE_CODEC_TYPE_APTX_HD -> "aptX HD"
    BluetoothCodecConfig.SOURCE_CODEC_TYPE_LDAC -> "LDAC"
    BluetoothCodecConfig.SOURCE_CODEC_TYPE_OPUS -> "Opus"
    8 -> "SSC" // Samsung Seamless Codec, fuera de la API pública.
    else -> "códec $type"
}
