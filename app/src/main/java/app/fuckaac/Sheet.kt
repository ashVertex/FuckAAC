package app.fuckaac

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.abs

/**
 * Ventana que sube desde abajo, con una rayita arriba, y se cierra arrastrándola hacia abajo.
 * El contenido va dentro de un ScrollView limitado al 75 % de la pantalla.
 */
class Sheet(private val activity: Activity, title: String? = null) {
    private val dialog = Dialog(activity)
    private val panel = DragPanel()
    private val scroll = MaxHeightScrollView()

    /** Zona de la pantalla que se ve ahora: sin barras del sistema ni teclado. */
    private val visible = android.graphics.Rect()

    /** Avisa al abrirse (true) y cerrarse (false) el teclado. */
    var onKeyboard: (Boolean) -> Unit = {}
    private var keyboardOpen = false

    /** Aquí se añade el contenido de la hoja. */
    val body = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }

    init {
        panel.orientation = LinearLayout.VERTICAL
        panel.background = activity.getDrawable(R.drawable.sheet)
        panel.addView(
            View(activity).apply {
                background = activity.getDrawable(R.drawable.sheet_handle)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            },
            LinearLayout.LayoutParams(dp(40), dp(4)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = dp(12)
                bottomMargin = dp(8)
            },
        )
        if (title != null) {
            panel.addView(
                TextView(activity).apply {
                    text = title
                    isAccessibilityHeading = true
                    setTextColor(activity.getColor(R.color.text))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
                    setTypeface(typeface, Typeface.BOLD)
                    setPadding(dp(24), dp(12), dp(24), dp(8))
                }
            )
        }
        scroll.addView(body)
        panel.addView(scroll)
        // La barra de navegación no debe tapar el final de la hoja.
        panel.setOnApplyWindowInsetsListener { v, insets ->
            // Con el teclado abierto, la hoja sube por encima de él.
            val bottom = insets.getInsets(WindowInsets.Type.navigationBars() or WindowInsets.Type.ime()).bottom
            v.setPadding(0, 0, 0, bottom + dp(16))
            insets
        }

        // Al abrir o cerrar el teclado cambia lo que se ve: se recalcula la altura máxima.
        panel.viewTreeObserver.addOnGlobalLayoutListener {
            val bottom = android.graphics.Rect().also { panel.getWindowVisibleDisplayFrame(it) }.bottom
            if (bottom != visible.bottom) {
                scroll.requestLayout()
                revealFocus()
            }
            val open = panel.rootWindowInsets?.isVisible(WindowInsets.Type.ime()) == true
            if (open != keyboardOpen) {
                keyboardOpen = open
                onKeyboard(open)
            }
        }
        // Al pasar de un campo a otro, el nuevo se desplaza hasta verse.
        panel.viewTreeObserver.addOnGlobalFocusChangeListener { _, _ -> revealFocus() }

        dialog.setContentView(panel)
        dialog.setCanceledOnTouchOutside(true)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(0))
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setGravity(Gravity.BOTTOM)
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            setDimAmount(0.6f)
            setDecorFitsSystemWindows(false)
            setWindowAnimations(0)
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }
    }

    fun show(): Sheet {
        dialog.show()
        panel.post {
            panel.translationY = panel.height.toFloat()
            panel.animate().translationY(0f).setDuration(260)
                .setInterpolator(DecelerateInterpolator(1.5f)).start()
        }
        return this
    }

    /** Desplaza el contenido hasta que el campo con el cursor se vea entero, sobre el teclado. */
    private fun revealFocus() {
        scroll.post {
            val field = panel.findFocus() ?: return@post
            if (field !is android.widget.EditText) return@post
            val rect = android.graphics.Rect()
            field.getDrawingRect(rect)
            body.offsetDescendantRectToMyCoords(field, rect)
            rect.inset(0, -dp(32))
            scroll.requestChildRectangleOnScreen(body, rect, false)
        }
    }

    /** Pone el cursor en [field] y abre el teclado en cuanto la hoja está en pantalla. */
    fun showKeyboard(field: View) {
        field.post {
            field.requestFocus()
            field.windowInsetsController?.show(WindowInsets.Type.ime())
        }
    }

    fun dismiss() {
        if (!dialog.isShowing) return
        panel.animate().translationY(panel.height.toFloat()).setDuration(200)
            .withEndAction { if (!activity.isDestroyed) dialog.dismiss() }
            .start()
    }

    /** Fila tocable de una lista. [selected] la pinta en rojo. */
    fun addItem(
        text: CharSequence,
        selected: Boolean = false,
        onClick: () -> Unit,
    ): TextView = TextView(activity).apply {
        this.text = text
        minHeight = dp(56)
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(24), dp(8), dp(24), dp(8))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
        setTextColor(if (selected) Accent.color(activity) else activity.getColor(R.color.text))
        if (selected) setTypeface(typeface, Typeface.BOLD)
        background = activity.getDrawable(TypedValue().also {
            activity.theme.resolveAttribute(android.R.attr.selectableItemBackground, it, true)
        }.resourceId)
        setOnClickListener {
            onClick()
            dismiss()
        }
        body.addView(this)
    }

    private fun dp(value: Int) = (value * activity.resources.displayMetrics.density).toInt()

    private companion object {
        /** Alto aproximado de la rayita de arriba y el título, que no se desplazan. */
        const val CHROME = 100
    }

    /** Limita la altura para que la hoja nunca tape toda la pantalla. */
    private inner class MaxHeightScrollView : ScrollView(activity) {
        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            val screen = resources.displayMetrics.heightPixels
            // Con el teclado abierto, el contenido se limita a lo que cabe entre la barra de estado
            // y el teclado (menos la rayita y el título), y se desplaza dentro.
            getWindowVisibleDisplayFrame(visible)
            val free = visible.height() - dp(16) - dp(CHROME)
            val max = minOf((screen * 0.75f).toInt(), free).coerceAtLeast(dp(120))
            super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(max, MeasureSpec.AT_MOST))
        }
    }

    /** Arrastrar hacia abajo mueve la hoja; si se suelta lejos o rápido, se cierra. */
    private inner class DragPanel : LinearLayout(activity) {
        private val slop = ViewConfiguration.get(activity).scaledTouchSlop
        private var startY = 0f
        private var dragging = false
        private var velocity: VelocityTracker? = null

        override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startY = ev.rawY
                    dragging = false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dy = ev.rawY - startY
                    // Solo si la lista interior ya está arriba del todo; si no, la lista se desplaza.
                    if (dy > slop && abs(dy) > slop && !scroll.canScrollVertically(-1)) {
                        dragging = true
                        startY = ev.rawY
                        return true
                    }
                }
            }
            return false
        }

        @SuppressLint("ClickableViewAccessibility")
        override fun onTouchEvent(ev: MotionEvent): Boolean {
            if (velocity == null) velocity = VelocityTracker.obtain()
            velocity?.addMovement(ev)
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> startY = ev.rawY
                MotionEvent.ACTION_MOVE -> translationY = (ev.rawY - startY).coerceAtLeast(0f)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    velocity?.computeCurrentVelocity(1000)
                    val fling = (velocity?.yVelocity ?: 0f) > 1200 * resources.displayMetrics.density
                    velocity?.recycle()
                    velocity = null
                    dragging = false
                    if (translationY > height * 0.3f || fling) {
                        dismiss()
                    } else {
                        animate().translationY(0f).setDuration(180).start()
                    }
                }
            }
            return true
        }
    }
}

/** Contenedor sin márgenes para el contenido propio de una hoja. */
fun Sheet.padded(view: View): View = FrameLayout(view.context).apply {
    val p = (24 * resources.displayMetrics.density).toInt()
    setPadding(p, 0, p, 0)
    addView(view)
    body.addView(this)
}
