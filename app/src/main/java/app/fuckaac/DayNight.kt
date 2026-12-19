package app.fuckaac

import android.app.Activity
import android.app.UiModeManager
import android.content.Context

/**
 * Tema claro u oscuro de la app, independiente del del sistema. Android guarda la elección
 * para la app y elige solo los colores de values (oscuro) o values-notnight (claro).
 */
object DayNight {
    /** Se comprueba una vez por proceso, por si Android perdió la elección (tras restaurar, por ejemplo). */
    private var checked = false

    /** Llamar en onCreate, antes de super.onCreate. */
    fun apply(activity: Activity) {
        if (checked) return
        checked = true
        if (activity.resources.configuration.isNightModeActive == Settings.lightTheme(activity)) {
            set(activity, Settings.lightTheme(activity))
        }
    }

    /** Cambia el tema; Android vuelve a crear las pantallas abiertas con los nuevos colores. */
    fun set(context: Context, light: Boolean) {
        Settings.setLightTheme(context, light)
        context.getSystemService(UiModeManager::class.java).setApplicationNightMode(
            if (light) UiModeManager.MODE_NIGHT_NO else UiModeManager.MODE_NIGHT_YES
        )
    }
}
