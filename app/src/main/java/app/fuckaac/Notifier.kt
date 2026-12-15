package app.fuckaac

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.content.Intent

object Notifier {
    private const val CHANNEL = "codec"

    /** Avisa solo si el códec elegido no se ha podido aplicar; si todo va bien, retira el aviso. */
    @SuppressLint("MissingPermission")
    fun report(context: Context, device: BluetoothDevice, outcome: Outcome) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val text = when (outcome) {
            Outcome.FELL_BACK -> context.getString(R.string.fell_back)
            Outcome.FAILED ->
                context.getString(R.string.failed, codecName(Settings.codec(context)))
            Outcome.APPLIED, Outcome.NOT_LINKED -> {
                manager.cancel(device.address, 1)
                return
            }
        }
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL,
                context.getString(R.string.channel),
                NotificationManager.IMPORTANCE_DEFAULT,
            )
        )
        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        manager.notify(
            device.address,
            1,
            Notification.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_wave)
                .setContentTitle(device.name ?: context.getString(R.string.app_name))
                .setContentText(text)
                .setContentIntent(open)
                .setAutoCancel(true)
                .build(),
        )
    }
}
