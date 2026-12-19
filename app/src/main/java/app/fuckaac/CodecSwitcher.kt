package app.fuckaac

import android.annotation.SuppressLint
import android.annotation.TargetApi
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothCodecConfig
import android.bluetooth.BluetoothCodecStatus
import android.bluetooth.BluetoothCodecType
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.companion.CompanionDeviceManager
import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.util.Log
import java.lang.reflect.InvocationTargetException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

const val TAG = "FuckAAC"

/** Lo emite Bluetooth cada vez que cambia el códec, lo cambie quien lo cambie. API interna. */
const val ACTION_CODEC_CHANGED = "android.bluetooth.a2dp.profile.action.CODEC_CONFIG_CHANGED"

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

    /** Aplica el códec elegido; si no se puede, recurre a SBC. */
    fun apply(context: Context, a2dp: BluetoothA2dp, device: BluetoothDevice): Outcome {
        if (!isLinked(context, device)) return Outcome.NOT_LINKED
        val target = Settings.codecFor(context, device.address)
        val ldac = Settings.ldacFor(context, device.address)
        val outcome = when {
            switchTo(a2dp, device, target, ldac) -> Outcome.APPLIED
            target != BluetoothCodecConfig.SOURCE_CODEC_TYPE_SBC &&
                switchTo(a2dp, device, BluetoothCodecConfig.SOURCE_CODEC_TYPE_SBC, ldac) ->
                Outcome.FELL_BACK
            else -> Outcome.FAILED
        }
        // Tras el intento la lista de códecs ya está completa: se recuerda para configurarlo sin conexión.
        status(a2dp, device)?.codecsSelectableCapabilities?.map { it.codecType }?.toSet()
            ?.takeIf { it.isNotEmpty() }
            ?.let { Settings.setDeviceCodecs(context, device.address, it) }
        return outcome
    }

    /** Aplica el códec a todos los auriculares conectados, en segundo plano. */
    fun applyToConnected(context: Context, done: () -> Unit = {}) {
        val app = context.applicationContext
        worker.execute {
            try {
                withA2dp(app) { a2dp ->
                    for (device in a2dp.connectedDevices) {
                        val outcome = apply(app, a2dp, device)
                        Log.i(TAG, "Aplicado a ${device.name}: $outcome")
                        if (outcome != Outcome.NOT_LINKED) Notifier.report(app, device, outcome)
                    }
                }
            } catch (e: RuntimeException) {
                Log.e(TAG, "Error al cambiar el códec", e)
            }
            done()
        }
    }

    fun currentCodec(a2dp: BluetoothA2dp, device: BluetoothDevice): Int? =
        status(a2dp, device)?.codecConfig?.codecType

    /**
     * Qué admite el móvil y qué admiten los auriculares conectados y vinculados.
     * [headphones] es null si no hay ninguno; [ldac] es la capacidad LDAC de los auriculares.
     */
    data class Support(
        val phone: Set<Int>?,
        val headphones: Set<Int>?,
        val ldac: BluetoothCodecConfig?,
    )

    /** Bloquea: llámalo desde [worker]. */
    fun support(context: Context, a2dp: BluetoothA2dp): Support {
        val linked = a2dp.connectedDevices.filter { isLinked(context, it) }
        val statuses = linked.mapNotNull { device ->
            status(a2dp, device)?.also { status ->
                // Se recuerda qué ofrece cada dispositivo, para configurarlo aunque no esté conectado.
                val offered = status.codecsSelectableCapabilities.map { it.codecType }.toSet()
                if (offered.isNotEmpty()) Settings.setDeviceCodecs(context, device.address, offered)
            }
        }
        val local = statuses.flatMap { s -> s.codecsLocalCapabilities.map { it.codecType } }.toSet()
        if (local.isNotEmpty()) Settings.setPhoneCodecs(context, local)
        val phone = local.ifEmpty { null } ?: Settings.phoneCodecs(context) ?: supportedByPhone(a2dp)
        val headphones = if (statuses.isEmpty()) null else {
            statuses.flatMap { s -> s.codecsSelectableCapabilities.map { it.codecType } }.toSet()
        }
        val ldac = statuses.firstNotNullOfOrNull {
            it.capability(BluetoothCodecConfig.SOURCE_CODEC_TYPE_LDAC)
        }
        return Support(phone, headphones, ldac)
    }

    /** API pública desde Android 15: códecs del móvil sin necesidad de auriculares. */
    @Suppress("DEPRECATION")
    @SuppressLint("InlinedApi")
    private fun supportedByPhone(a2dp: BluetoothA2dp): Set<Int>? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return null
        return supportedByPhone35(a2dp)
    }

    @TargetApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    @Suppress("DEPRECATION")
    @SuppressLint("InlinedApi")
    private fun supportedByPhone35(a2dp: BluetoothA2dp): Set<Int>? = try {
        val ids = mapOf(
            BluetoothCodecType.CODEC_ID_SBC to BluetoothCodecConfig.SOURCE_CODEC_TYPE_SBC,
            BluetoothCodecType.CODEC_ID_AAC to BluetoothCodecConfig.SOURCE_CODEC_TYPE_AAC,
            BluetoothCodecType.CODEC_ID_APTX to BluetoothCodecConfig.SOURCE_CODEC_TYPE_APTX,
            BluetoothCodecType.CODEC_ID_APTX_HD to BluetoothCodecConfig.SOURCE_CODEC_TYPE_APTX_HD,
            BluetoothCodecType.CODEC_ID_LDAC to BluetoothCodecConfig.SOURCE_CODEC_TYPE_LDAC,
            BluetoothCodecType.CODEC_ID_OPUS to BluetoothCodecConfig.SOURCE_CODEC_TYPE_OPUS,
        )
        a2dp.supportedCodecTypes.mapNotNull { ids[it.codecId] }.toSet().ifEmpty { null }
    } catch (e: RuntimeException) {
        Log.i(TAG, "El móvil no da su lista de códecs: $e")
        null
    }

    private fun switchTo(
        a2dp: BluetoothA2dp,
        device: BluetoothDevice,
        type: Int,
        ldac: LdacConfig,
    ): Boolean {
        // Recién conectados, la lista de códecs puede tardar: está completa cuando incluye SBC.
        val status = poll(2_000) {
            status(a2dp, device)?.takeIf {
                it.capability(BluetoothCodecConfig.SOURCE_CODEC_TYPE_SBC) != null
            }
        } ?: return false
        val capability = status.capability(type)
        if (capability == null) {
            Log.i(TAG, "${codecName(type)} no está entre los códecs disponibles")
            return false
        }
        val wanted = desiredConfig(type, capability, ldac)
        if (!status.codecConfig.matches(wanted)) {
            if (!request(a2dp, device, wanted)) return false
        }
        // Dos lecturas seguidas iguales: así no damos por bueno un cambio que se revierte al momento.
        var matches = 0
        return poll(2_500) {
            matches = if (currentCodec(a2dp, device) == type) matches + 1 else 0
            true.takeIf { matches >= 2 }
        } ?: false
    }

    /**
     * Android solo acepta un valor por parámetro, o 0 para que decida él.
     * LDAC sigue los ajustes del usuario; el resto de códecs, el máximo que admitan los auriculares.
     */
    // Los valores de LDAC vienen de los ajustes y son siempre constantes válidas o 0 (automático).
    @SuppressLint("WrongConstant")
    private fun desiredConfig(
        type: Int,
        capability: BluetoothCodecConfig,
        ldac: LdacConfig,
    ): BluetoothCodecConfig {
        val builder = BluetoothCodecConfig.Builder()
            .setCodecType(type)
            .setCodecPriority(BluetoothCodecConfig.CODEC_PRIORITY_HIGHEST)
            .setChannelMode(capability.channelMode.takeHighestOneBit())
        if (type == BluetoothCodecConfig.SOURCE_CODEC_TYPE_LDAC) {
            // Un valor que estos auriculares no admiten pasa a automático en lugar de fallar.
            builder.setSampleRate(ldac.sampleRate.takeIf { it and capability.sampleRate != 0 } ?: 0)
                .setBitsPerSample(ldac.bitsPerSample.takeIf { it and capability.bitsPerSample != 0 } ?: 0)
                .setCodecSpecific1(ldac.quality.toLong())
        } else {
            builder.setSampleRate(capability.sampleRate.takeHighestOneBit())
                .setBitsPerSample(capability.bitsPerSample.takeHighestOneBit())
        }
        return builder.build()
    }

    /** ¿Ya está activo [wanted]? Los parámetros a 0 (automático) valen con cualquier valor. */
    private fun BluetoothCodecConfig?.matches(wanted: BluetoothCodecConfig): Boolean {
        if (this == null || codecType != wanted.codecType) return false
        if (wanted.codecType != BluetoothCodecConfig.SOURCE_CODEC_TYPE_LDAC) return true
        return (wanted.sampleRate == 0 || sampleRate == wanted.sampleRate) &&
            (wanted.bitsPerSample == 0 || bitsPerSample == wanted.bitsPerSample) &&
            (wanted.codecSpecific1 == 0L || codecSpecific1 == wanted.codecSpecific1)
    }

    private fun request(
        a2dp: BluetoothA2dp,
        device: BluetoothDevice,
        config: BluetoothCodecConfig,
    ): Boolean {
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

@Suppress("DEPRECATION")
fun codecName(type: Int): String = when (type) {
    BluetoothCodecConfig.SOURCE_CODEC_TYPE_SBC -> "SBC"
    BluetoothCodecConfig.SOURCE_CODEC_TYPE_AAC -> "AAC"
    BluetoothCodecConfig.SOURCE_CODEC_TYPE_APTX -> "aptX"
    BluetoothCodecConfig.SOURCE_CODEC_TYPE_APTX_HD -> "aptX HD"
    BluetoothCodecConfig.SOURCE_CODEC_TYPE_LDAC -> "LDAC"
    BluetoothCodecConfig.SOURCE_CODEC_TYPE_LC3 -> "LC3"
    BluetoothCodecConfig.SOURCE_CODEC_TYPE_OPUS -> "Opus"
    8 -> "Samsung SSC" // Samsung Seamless Codec, fuera de la API pública.
    else -> "Codec $type"
}
