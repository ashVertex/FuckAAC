package app.fuckaac

import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.util.TypedValue

/** Color de acento de la app: cada opción es un tema que se aplica encima de AppTheme. */
object Accent {
    data class Option(val key: String, val style: Int, val name: Int, val color: Int)

    val OPTIONS = listOf(
        Option("red", R.style.Accent_Red, R.string.accent_red, R.color.accent_red),
        Option("orange", R.style.Accent_Orange, R.string.accent_orange, R.color.accent_orange),
        Option("green", R.style.Accent_Green, R.string.accent_green, R.color.accent_green),
        Option("cyan", R.style.Accent_Cyan, R.string.accent_cyan, R.color.accent_cyan),
        Option("blue", R.style.Accent_Blue, R.string.accent_blue, R.color.accent_blue),
        Option("violet", R.style.Accent_Violet, R.string.accent_violet, R.color.accent_violet),
        Option("pink", R.style.Accent_Pink, R.string.accent_pink, R.color.accent_pink),
    )

    fun current(context: Context): Option =
        OPTIONS.firstOrNull { it.key == Settings.accent(context) } ?: OPTIONS.first()

    /** Llamar en onCreate, antes de setContentView. Devuelve la clave aplicada. */
    fun apply(activity: Activity): String {
        val option = current(activity)
        activity.theme.applyStyle(option.style, true)
        return option.key
    }

    /** Color de acento del tema de [context] (una actividad con el tema ya aplicado). */
    fun color(context: Context): Int {
        val value = TypedValue()
        context.theme.resolveAttribute(R.attr.accent, value, true)
        return value.data
    }

    fun tint(context: Context): ColorStateList = ColorStateList.valueOf(color(context))
}
