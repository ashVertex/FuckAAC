package app.fuckaac

import android.Manifest
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log

/** Android despierta la app con este aviso cada vez que se conectan unos auriculares. */
class HeadphonesReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED) return
        val state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, -1)
        if (state != BluetoothProfile.STATE_CONNECTED) return
        val device =
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                ?: return
        if (context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) !=
            PackageManager.PERMISSION_GRANTED
        ) return
        if (!Settings.isEnabled(context)) return

        val app = context.applicationContext
        val pending = goAsync()
        CodecSwitcher.worker.execute {
            try {
                val outcome = CodecSwitcher.withA2dp(app) { CodecSwitcher.apply(app, it, device) }
                    ?: Outcome.FAILED
                Log.i(TAG, "Al conectar: $outcome")
                // El aviso de dispositivo nuevo se puede desactivar en Ajustes > Aplicación.
                if (outcome != Outcome.NOT_LINKED || Settings.notifyNew(app)) {
                    Notifier.report(app, device, outcome)
                }
            } catch (e: RuntimeException) {
                Log.e(TAG, "Error al cambiar el códec", e)
            } finally {
                pending.finish()
            }
        }
    }
}
