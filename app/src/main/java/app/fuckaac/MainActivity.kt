package app.fuckaac

import android.Manifest
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ImageButton
import android.widget.TextView

/** Pantalla principal: solo el botón de encendido y el códec que se fuerza. */
class MainActivity : Activity() {
    private lateinit var power: ImageButton
    private lateinit var glow: View
    private lateinit var wave: View
    private lateinit var headline: TextView
    private lateinit var subtitle: TextView
    private var breathing: ObjectAnimator? = null
    private var accent: String? = null

    /** Por qué no se puede encender ahora mismo, o null si se puede. */
    private enum class Blocker { PERMISSION, NO_DEVICE }

    private var blocker: Blocker? = null

    /** Perfil A2DP abierto mientras la pantalla está visible: dice qué hay conectado ahora mismo. */
    private var a2dp: BluetoothA2dp? = null

    private val profileListener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            a2dp = proxy as BluetoothA2dp
            updateBlocker()
        }

        override fun onServiceDisconnected(profile: Int) {
            a2dp = null
        }
    }

    private val delayedCheck = Runnable { updateBlocker() }

    // Al conectar o desconectar unos auriculares, o al apagar Bluetooth, cambia si se puede encender.
    private val bluetoothChanges = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            updateBlocker()
            // Por si Bluetooth aún no ha terminado de anotar el cambio, se vuelve a mirar en un momento.
            power.removeCallbacks(delayedCheck)
            power.postDelayed(delayedCheck, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        DayNight.apply(this)
        accent = Accent.apply(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main)
        power = findViewById(R.id.power)
        glow = findViewById(R.id.glow)
        wave = findViewById(R.id.wave)
        headline = findViewById(R.id.headline)
        subtitle = findViewById(R.id.subtitle)

        power.setOnClickListener { toggle() }
        subtitle.setOnClickListener { if (blocker == Blocker.PERMISSION) askPermission() }
        Accent.fill(glow, Accent.glow(this))
        Accent.stroke(wave, (3 * resources.displayMetrics.density).toInt())
        findViewById<ImageButton>(R.id.settings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        if (savedInstanceState == null) {
            requestPermissions(
                arrayOf(
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.POST_NOTIFICATIONS,
                ),
                REQUEST_START,
            )
        }
    }

    override fun onStart() {
        super.onStart()
        registerReceiver(
            bluetoothChanges,
            IntentFilter().apply {
                addAction(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED)
                addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            },
            RECEIVER_EXPORTED,
        )
        openProfile()
    }

    override fun onStop() {
        unregisterReceiver(bluetoothChanges)
        power.removeCallbacks(delayedCheck)
        closeProfile()
        super.onStop()
    }

    private fun openProfile() {
        if (a2dp != null || !hasPermission()) return
        getSystemService(BluetoothManager::class.java).adapter
            ?.getProfileProxy(this, profileListener, BluetoothProfile.A2DP)
    }

    private fun closeProfile() {
        val proxy = a2dp ?: return
        a2dp = null
        getSystemService(BluetoothManager::class.java).adapter
            ?.closeProfileProxy(BluetoothProfile.A2DP, proxy)
    }

    private fun askPermission() =
        requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_CONNECT), REQUEST_PILL)

    override fun onRequestPermissionsResult(code: Int, permissions: Array<String>, results: IntArray) {
        super.onRequestPermissionsResult(code, permissions, results)
        // Denegado para siempre: Android ya no pregunta, así que se abren los ajustes de la app.
        if (code == REQUEST_PILL && !hasPermission() &&
            !shouldShowRequestPermissionRationale(Manifest.permission.BLUETOOTH_CONNECT)
        ) {
            startActivity(
                Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(Uri.parse("package:$packageName"))
            )
        }
        openProfile()
        updateBlocker()
    }

    private fun hasPermission() =
        checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED

    /** Sin permiso o sin nada conectado no hay a qué aplicar el códec: el botón no se enciende. */
    @SuppressLint("MissingPermission")
    private fun currentBlocker(): Blocker? {
        if (!hasPermission()) return Blocker.PERMISSION
        val adapter = getSystemService(BluetoothManager::class.java).adapter
        if (adapter?.isEnabled != true) return Blocker.NO_DEVICE
        // El perfil A2DP sabe al momento qué hay conectado; el estado del adaptador puede ir con retraso.
        val connected = a2dp?.connectedDevices?.isNotEmpty()
            ?: (adapter.getProfileConnectionState(BluetoothProfile.A2DP) == BluetoothAdapter.STATE_CONNECTED)
        return if (connected) null else Blocker.NO_DEVICE
    }

    private fun updateBlocker() {
        blocker = currentBlocker()
        if (!Settings.isEnabled(this)) showState(false)
    }

    // Al volver de los ajustes puede haber cambiado el códec elegido.
    override fun onResume() {
        super.onResume()
        // Si se ha cambiado el color de acento en los ajustes, se vuelve a pintar todo.
        if (accent != Accent.signature(this)) return recreate()
        blocker = currentBlocker()
        showState(Settings.isEnabled(this))
        glow.alpha = if (Settings.isEnabled(this)) 1f else 0f
        updateBreathing()
    }

    override fun onPause() {
        breathing?.cancel()
        breathing = null
        super.onPause()
    }

    private fun toggle() {
        val enabled = !Settings.isEnabled(this)
        // Apagar siempre se puede; encender, solo con algo a lo que aplicarlo.
        if (enabled && blocker != null) return
        Settings.setEnabled(this, enabled)
        Haptics.play(this, turningOn = enabled)
        animateToggle(enabled)
        if (enabled) {
            askBatteryExemption(this)
            CodecSwitcher.applyToConnected(this)
        }
    }

    /** Hundir y rebotar el botón, lanzar una onda al encender y cambiar el texto con un fundido. */
    private fun animateToggle(enabled: Boolean) {
        if (!ValueAnimator.areAnimatorsEnabled()) {
            showState(enabled)
            glow.alpha = if (enabled) 1f else 0f
            return
        }
        power.animate().cancel()
        power.animate()
            .scaleX(0.86f).scaleY(0.86f)
            .setDuration(90)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction {
                showButton(enabled)
                power.animate()
                    .scaleX(1f).scaleY(1f)
                    .setDuration(420)
                    .setInterpolator(OvershootInterpolator(3f))
                    .start()
            }
            .start()

        if (enabled) {
            wave.apply {
                animate().cancel()
                scaleX = 1f; scaleY = 1f; alpha = 0.9f
                animate().scaleX(1.55f).scaleY(1.55f).alpha(0f)
                    .setDuration(700).setInterpolator(DecelerateInterpolator(1.6f)).start()
            }
        }
        glow.animate().alpha(if (enabled) 1f else 0f).setDuration(320).start()

        val shift = 10 * resources.displayMetrics.density
        headline.animate().cancel()
        headline.animate().alpha(0f).translationY(-shift).setDuration(120)
            .withEndAction {
                showText(enabled)
                headline.translationY = shift
                headline.animate().alpha(1f).translationY(0f).setDuration(260)
                    .setInterpolator(DecelerateInterpolator()).start()
            }
            .start()
        updateBreathing()
    }

    /** Mientras está encendido, el halo «respira» despacio. */
    private fun updateBreathing() {
        breathing?.cancel()
        breathing = null
        glow.scaleX = 1f
        glow.scaleY = 1f
        if (!Settings.isEnabled(this) || !ValueAnimator.areAnimatorsEnabled()) return
        breathing = ObjectAnimator.ofPropertyValuesHolder(
            glow,
            PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.07f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.07f),
        ).apply {
            duration = 1800
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            start()
        }
    }

    private fun showState(enabled: Boolean) {
        showButton(enabled)
        showText(enabled)
    }

    private fun showButton(enabled: Boolean) {
        power.setBackgroundResource(if (enabled) R.drawable.power_on else R.drawable.power_off)
        if (enabled) Accent.fill(power)
        power.imageTintList = if (enabled) ColorStateList.valueOf(Accent.onColor(Accent.color(this)))
        else getColorStateList(R.color.text_muted)
        power.contentDescription = getString(if (enabled) R.string.power_on else R.string.power_off)
        val blocked = !enabled && blocker != null
        power.isEnabled = !blocked
        power.alpha = if (blocked) 0.4f else 1f
    }

    private fun showText(enabled: Boolean) {
        headline.setText(if (enabled) R.string.killed else R.string.alive)
        headline.setTextColor(if (enabled) Accent.color(this) else getColor(R.color.text_muted))
        val blocked = if (enabled) null else blocker
        subtitle.text = when (blocked) {
            Blocker.PERMISSION -> getString(R.string.main_no_permission)
            Blocker.NO_DEVICE -> getString(R.string.main_no_device)
            null -> getString(R.string.forcing, codecName(Settings.codec(this)))
        }
        // La píldora del permiso se toca para concederlo.
        subtitle.isClickable = blocked == Blocker.PERMISSION
        // Oculto pero ocupando su sitio, para que el botón no salte al encender y apagar.
        subtitle.visibility = if (enabled || blocked != null) View.VISIBLE else View.INVISIBLE
    }

    private companion object {
        const val REQUEST_START = 0
        const val REQUEST_PILL = 1
    }
}

/** Pide que Android no duerma la app, para que reciba siempre el aviso de conexión. */
fun askBatteryExemption(activity: Activity, always: Boolean = false) {
    if (isBatteryUnrestricted(activity)) return
    if (!always && !Settings.firstBatteryAsk(activity)) return
    @SuppressLint("BatteryLife")
    val intent = Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
        .setData(Uri.parse("package:${activity.packageName}"))
    activity.startActivity(intent)
}

fun isBatteryUnrestricted(activity: Activity): Boolean =
    activity.getSystemService(PowerManager::class.java)
        .isIgnoringBatteryOptimizations(activity.packageName)
