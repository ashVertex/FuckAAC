package app.fuckaac

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.content.Intent

@SuppressLint("MissingPermission")
object Notifier {
    private const val CHANNEL = "codec"
    private const val ID = 1

    /** Avisa si el códec elegido no se ha aplicado; si todo va bien, retira el aviso. */
    fun report(context: Context, device: BluetoothDevice, outcome: Outcome) {
        val codec = codecName(Settings.codecFor(context, device.address))
        val text = when (outcome) {
            Outcome.APPLIED -> return cancel(context, device)
            Outcome.FELL_BACK -> context.getString(R.string.fell_back, codec)
            Outcome.FAILED -> context.getString(R.string.failed, codec)
            Outcome.NOT_LINKED -> context.getString(R.string.tap_to_link)
        }
        // Al tocar el aviso de vinculación se abre la app directamente en el diálogo de Android.
        val open = Intent(context, SettingsActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (outcome == Outcome.NOT_LINKED) open.putExtra(SettingsActivity.EXTRA_LINK, device.address)
        post(context, device, text, open)
    }

    fun cancel(context: Context, device: BluetoothDevice) =
        context.getSystemService(NotificationManager::class.java).cancel(device.address, ID)

    private fun post(context: Context, device: BluetoothDevice, text: String, open: Intent) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL,
                context.getString(R.string.channel),
                NotificationManager.IMPORTANCE_DEFAULT,
            )
        )
        val pending = PendingIntent.getActivity(
            context,
            device.address.hashCode(),
            open,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        manager.notify(
            device.address,
            ID,
            Notification.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_power)
                .setContentTitle(device.name ?: context.getString(R.string.app_name))
                .setContentText(text)
                .setStyle(Notification.BigTextStyle().bigText(text))
                .setContentIntent(pending)
                .setAutoCancel(true)
                .build(),
        )
    }
}
