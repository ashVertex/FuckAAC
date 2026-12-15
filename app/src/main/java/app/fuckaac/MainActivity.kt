package app.fuckaac

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.companion.AssociationInfo
import android.companion.AssociationRequest
import android.companion.BluetoothDeviceFilter
import android.companion.CompanionDeviceManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.IntentSender
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

@SuppressLint("MissingPermission", "UseSwitchCompatOrMaterialCode")
class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var codec: Switch

    private val bluetoothChanges = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main)
        status = findViewById(R.id.status)
        codec = findViewById(R.id.codec)
        codec.isChecked = Settings.useLdac(this)
        showChoice()
        codec.setOnCheckedChangeListener { _, ldac ->
            Settings.setUseLdac(this, ldac)
            showChoice()
            applyToConnected()
        }
        findViewById<TextView>(R.id.sbc).setOnClickListener { codec.isChecked = false }
        findViewById<TextView>(R.id.ldac).setOnClickListener { codec.isChecked = true }
        findViewById<Button>(R.id.add).setOnClickListener { chooseHeadphones() }

        if (savedInstanceState == null) {
            requestPermissions(
                arrayOf(
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.POST_NOTIFICATIONS,
                ),
                0,
            )
        }
    }

    override fun onStart() {
        super.onStart()
        registerReceiver(
            bluetoothChanges,
            IntentFilter(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED),
            RECEIVER_EXPORTED,
        )
    }

    // También se ejecuta al cerrar el diálogo de permisos.
    override fun onResume() {
        super.onResume()
        refresh()
    }

    override fun onStop() {
        unregisterReceiver(bluetoothChanges)
        super.onStop()
    }

    private fun showChoice() {
        val ldac = codec.isChecked
        findViewById<TextView>(R.id.sbc).alpha = if (ldac) 0.6f else 1f
        findViewById<TextView>(R.id.ldac).alpha = if (ldac) 1f else 0.6f
        codec.stateDescription = getString(if (ldac) R.string.ldac else R.string.sbc)
    }

    private fun hasPermission() =
        checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) ==
            PackageManager.PERMISSION_GRANTED

    private fun refresh() = withConnected { _, _ -> }

    private fun applyToConnected() {
        if (hasPermission()) status.setText(R.string.applying)
        withConnected { a2dp, device ->
            val outcome = CodecSwitcher.apply(applicationContext, a2dp, device)
            Log.i(TAG, "Desde la app: $outcome")
            Notifier.report(applicationContext, device, outcome)
        }
    }

    /** Ejecuta [action] con cada dispositivo conectado y después muestra el códec real. */
    private fun withConnected(action: (BluetoothA2dp, BluetoothDevice) -> Unit) {
        if (!CodecSwitcher.isSupported) {
            status.setText(R.string.unsupported)
            return
        }
        if (!hasPermission()) {
            status.setText(R.string.need_permission)
            return
        }
        val app = applicationContext
        CodecSwitcher.worker.execute {
            val text = try {
                CodecSwitcher.withA2dp(app) { a2dp ->
                    a2dp.connectedDevices.joinToString("\n\n") { device ->
                        action(a2dp, device)
                        "${device.name ?: device.address}\n${describe(a2dp, device)}"
                    }
                }
            } catch (e: RuntimeException) {
                Log.e(TAG, "Error al consultar Bluetooth", e)
                null
            }
            runOnUiThread {
                status.text = text.orEmpty().ifEmpty { getString(R.string.none_connected) }
            }
        }
    }

    private fun describe(a2dp: BluetoothA2dp, device: BluetoothDevice): String {
        if (!CodecSwitcher.isLinked(applicationContext, device)) {
            return getString(R.string.not_linked)
        }
        val type = CodecSwitcher.currentCodec(a2dp, device)
            ?: return getString(R.string.codec_unknown)
        return getString(R.string.in_use, codecName(type))
    }

    private fun chooseHeadphones() {
        if (!hasPermission()) {
            status.setText(R.string.need_permission)
            return
        }
        val candidates = getSystemService(BluetoothManager::class.java).adapter
            ?.bondedDevices.orEmpty()
            .filter {
                it.bluetoothClass?.majorDeviceClass == BluetoothClass.Device.Major.AUDIO_VIDEO &&
                    !CodecSwitcher.isLinked(this, it)
            }
            .sortedBy { it.name }
        if (candidates.isEmpty()) {
            toast(getString(R.string.nothing_to_add))
            return
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.add)
            .setItems(candidates.map { it.name ?: it.address }.toTypedArray()) { _, i ->
                link(candidates[i])
            }
            .show()
    }

    /** Pide a Android que vincule [device] con la app, lo que autoriza a cambiar su códec. */
    private fun link(device: BluetoothDevice) {
        val request = AssociationRequest.Builder()
            .addDeviceFilter(BluetoothDeviceFilter.Builder().setAddress(device.address).build())
            .setSingleDevice(true)
            .build()
        getSystemService(CompanionDeviceManager::class.java).associate(
            request,
            mainExecutor,
            object : CompanionDeviceManager.Callback() {
                override fun onAssociationPending(intentSender: IntentSender) {
                    startIntentSenderForResult(intentSender, 0, null, 0, 0, 0)
                }

                override fun onAssociationCreated(associationInfo: AssociationInfo) {
                    applyToConnected()
                }

                override fun onFailure(error: CharSequence?) {
                    Log.w(TAG, "Vinculación fallida: $error")
                    toast(getString(R.string.link_failed, error ?: "?"))
                }
            },
        )
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_LONG).show()
}
