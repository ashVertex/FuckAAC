package app.fuckaac

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ComposeShader
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.RectF
import android.graphics.Shader
import android.view.MotionEvent
import android.view.View

/**
 * Selector de color táctil: arriba, un cuadro de saturación (horizontal) y brillo (vertical);
 * debajo, una barra con todos los tonos. [onPick] avisa de cada cambio hecho con el dedo.
 */
class ColorPicker(context: Context) : View(context) {
    var onPick: (Int) -> Unit = {}

    private val hsv = floatArrayOf(0f, 1f, 1f)
    private val density = resources.displayMetrics.density
    private val radius = 16 * density
    private val gap = 16 * density
    private val hueHeight = 28 * density

    private val square = RectF()
    private val hueBar = RectF()
    private val squarePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val huePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val thumbFill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val thumbRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3 * density
        color = Color.WHITE
    }
    private val thumbShadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f * density
        color = 0x66000000
    }

    /** Qué se está arrastrando: el cuadro, la barra o nada. */
    private enum class Target { SQUARE, HUE }

    private var dragging: Target? = null

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO // El campo de texto hace lo mismo.
    }

    var color: Int
        get() = Color.HSVToColor(hsv)
        set(value) {
            Color.colorToHSV(value, hsv)
            updateSquareShader()
            invalidate()
        }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(width, (INSET * density * 2 + 180 * density + gap + hueHeight).toInt())
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        // Hueco alrededor para que las bolitas no se corten en los bordes; quien lo use puede
        // compensarlo con márgenes negativos de [INSET] dp para alinearlo con lo demás.
        val inset = INSET * density
        square.set(inset, inset, w - inset, h - inset - gap - hueHeight)
        hueBar.set(inset, h - inset - hueHeight, w - inset, h - inset)
        val hues = IntArray(7) { Color.HSVToColor(floatArrayOf(it * 60f, 1f, 1f)) }
        huePaint.shader = LinearGradient(hueBar.left, 0f, hueBar.right, 0f, hues, null, Shader.TileMode.CLAMP)
        updateSquareShader()
    }

    private fun updateSquareShader() {
        if (square.isEmpty) return
        val pure = Color.HSVToColor(floatArrayOf(hsv[0], 1f, 1f))
        val saturation = LinearGradient(
            square.left, 0f, square.right, 0f, Color.WHITE, pure, Shader.TileMode.CLAMP,
        )
        val value = LinearGradient(
            0f, square.top, 0f, square.bottom, Color.TRANSPARENT, Color.BLACK, Shader.TileMode.CLAMP,
        )
        squarePaint.shader = ComposeShader(saturation, value, PorterDuff.Mode.SRC_OVER)
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawRoundRect(square, radius, radius, squarePaint)
        canvas.drawRoundRect(hueBar, hueHeight / 2, hueHeight / 2, huePaint)

        thumbFill.color = color
        thumb(canvas, square.left + hsv[1] * square.width(), square.top + (1 - hsv[2]) * square.height(), 12f)
        thumbFill.color = Color.HSVToColor(floatArrayOf(hsv[0], 1f, 1f))
        thumb(canvas, hueBar.left + hsv[0] / 360f * hueBar.width(), hueBar.centerY(), 13f)
    }

    private fun thumb(canvas: Canvas, x: Float, y: Float, size: Float) {
        val r = size * density
        canvas.drawCircle(x, y, r, thumbFill)
        canvas.drawCircle(x, y, r + thumbShadow.strokeWidth, thumbShadow)
        canvas.drawCircle(x, y, r, thumbRing)
    }

    companion object {
        const val INSET = 16
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                dragging = when {
                    event.y <= square.bottom + gap / 2 -> Target.SQUARE
                    else -> Target.HUE
                }
                // Que la hoja no se cierre ni se desplace mientras se elige el color.
                parent?.requestDisallowInterceptTouchEvent(true)
                move(event.x, event.y)
            }
            MotionEvent.ACTION_MOVE -> move(event.x, event.y)
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> dragging = null
        }
        return true
    }

    private fun move(x: Float, y: Float) {
        when (dragging) {
            Target.SQUARE -> {
                hsv[1] = ((x - square.left) / square.width()).coerceIn(0f, 1f)
                hsv[2] = 1 - ((y - square.top) / square.height()).coerceIn(0f, 1f)
            }
            Target.HUE -> {
                hsv[0] = ((x - hueBar.left) / hueBar.width()).coerceIn(0f, 1f) * 360f
                if (hsv[0] >= 360f) hsv[0] = 359.9f
                updateSquareShader()
            }
            null -> return
        }
        invalidate()
        onPick(color)
    }
}
