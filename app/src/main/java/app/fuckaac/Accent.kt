package app.fuckaac

import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.view.View
import android.widget.EditText

/**
 * Color de acento de la app: uno de los predefinidos o uno personalizado.
 * Las vistas se pintan desde el código con [color]; el tema solo cubre lo que pinta Android
 * por su cuenta, y con un color personalizado usa el predefinido más parecido.
 */
object Accent {
    const val CUSTOM = "custom"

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

    /** El personalizado solo cuenta si existe; si no, se vuelve al predefinido. */
    fun isCustom(context: Context): Boolean =
        Settings.accent(context) == CUSTOM && Settings.customAccent(context) != null

    /** El predefinido elegido, o null si se usa el personalizado. */
    fun preset(context: Context): Option? = if (isCustom(context)) null
    else OPTIONS.firstOrNull { it.key == Settings.accent(context) } ?: OPTIONS.first()

    fun color(context: Context): Int =
        preset(context)?.let { context.getColor(it.color) } ?: Settings.customAccent(context)!!

    /** El mismo color, casi transparente: el halo del botón. */
    fun glow(context: Context): Int = color(context) and 0x00FFFFFF or 0x33000000

    /** Nombre del color; el personalizado sin nombre se muestra con su código, que es corto. */
    fun name(context: Context): String = preset(context)?.let { context.getString(it.name) }
        ?: Settings.customAccentName(context) ?: hex(color(context))

    /** Cambia si cambia el color, también dentro del personalizado. */
    fun signature(context: Context): String = preset(context)?.key ?: "$CUSTOM:${color(context)}"

    /** Llamar en onCreate, antes de setContentView. Devuelve la [signature] aplicada. */
    fun apply(activity: Activity): String {
        val style = preset(activity)?.style ?: nearest(activity, color(activity)).style
        activity.theme.applyStyle(style, true)
        return signature(activity)
    }

    fun tint(context: Context): ColorStateList = ColorStateList.valueOf(color(context))

    /** El color en estado marcado y [off] en el resto (botones de opción, interruptores). */
    fun checked(context: Context, on: Int, off: Int): ColorStateList = ColorStateList(
        arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
        intArrayOf(on, off),
    )

    /** Rellena de [color] el fondo de [view]: una forma, o la primera capa de un ripple. */
    fun fill(view: View, color: Int = color(view.context)) {
        shape(view.background)?.setColor(color)
    }

    /** Pinta del color de acento el borde del fondo de [view], de [width] píxeles. */
    fun stroke(view: View, width: Int) {
        shape(view.background)?.setStroke(width, color(view.context))
    }

    private fun shape(drawable: Drawable?): GradientDrawable? {
        val mutable = drawable?.mutate() ?: return null
        return ((mutable as? LayerDrawable)?.getDrawable(0) ?: mutable) as? GradientDrawable
    }

    /** Cursor, tiradores y selección del color de acento. */
    fun field(field: EditText) {
        val color = color(field.context)
        field.textCursorDrawable?.setTint(color)
        field.textSelectHandle?.setTint(color)
        field.textSelectHandleLeft?.setTint(color)
        field.textSelectHandleRight?.setTint(color)
        field.highlightColor = color and 0x00FFFFFF or 0x55000000
    }

    private fun nearest(context: Context, color: Int): Option = OPTIONS.minBy { option ->
        val other = context.getColor(option.color)
        val dr = Color.red(color) - Color.red(other)
        val dg = Color.green(color) - Color.green(other)
        val db = Color.blue(color) - Color.blue(other)
        dr * dr + dg * dg + db * db
    }

    /**
     * Lee un color escrito a mano: HEX («#FF4A3D», «FF4A3D», «F43») o RGB («255, 74, 61»,
     * «255 74 61», «rgb(255, 74, 61)»). Devuelve null si no es un color válido.
     */
    fun parse(text: String): Int? {
        val value = text.trim()
        val hex = value.removePrefix("#")
        if (HEX6.matches(hex)) return Color.rgb(
            hex.substring(0, 2).toInt(16), hex.substring(2, 4).toInt(16), hex.substring(4, 6).toInt(16),
        )
        if (HEX3.matches(hex)) return Color.rgb(
            hex[0].digitToInt(16) * 17, hex[1].digitToInt(16) * 17, hex[2].digitToInt(16) * 17,
        )
        val parts = RGB.matchEntire(value)?.groupValues?.drop(1)?.map { it.toInt() } ?: return null
        if (parts.any { it > 255 }) return null
        return Color.rgb(parts[0], parts[1], parts[2])
    }

    /** Blanco sobre colores oscuros y casi negro sobre claros, para que el texto se lea. */
    fun onColor(color: Int): Int = if (Color.luminance(color) > 0.6f) 0xFF0E0E10.toInt() else Color.WHITE

    fun hex(color: Int): String = "#%06X".format(color and 0xFFFFFF)

    private val HEX6 = Regex("[0-9a-fA-F]{6}")
    private val HEX3 = Regex("[0-9a-fA-F]{3}")
    private val RGB = Regex(
        """(?i)(?:rgb\s*)?\(?\s*(\d{1,3})\s*[,\s]\s*(\d{1,3})\s*[,\s]\s*(\d{1,3})\s*\)?"""
    )
}
