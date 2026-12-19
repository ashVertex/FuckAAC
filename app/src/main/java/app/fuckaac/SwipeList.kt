package app.fuckaac

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction
import android.widget.LinearLayout
import kotlin.math.abs

/**
 * Lista vertical cuyas filas se borran deslizándolas hacia la derecha y, si [onMove] no es null,
 * se reordenan manteniéndolas pulsadas y arrastrándolas. Con TalkBack, las mismas acciones
 * aparecen en el menú de acciones de cada fila.
 */
@SuppressLint("ViewConstructor")
class SwipeList(
    context: Context,
    private val labels: Labels,
    private val onDelete: (index: Int) -> Unit,
    private val onMove: ((from: Int, to: Int) -> Unit)? = null,
) : LinearLayout(context) {

    /** Nombres de las acciones para TalkBack. */
    data class Labels(val delete: String, val moveUp: String, val moveDown: String)

    private enum class Mode { NONE, SWIPE, DRAG }

    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private val minFling = ViewConfiguration.get(context).scaledMinimumFlingVelocity * 4
    private var mode = Mode.NONE
    private var target: View? = null
    private var downX = 0f
    private var downY = 0f
    private var velocity: VelocityTracker? = null
    private val startDrag = Runnable {
        val row = target ?: return@Runnable
        mode = Mode.DRAG
        parent?.requestDisallowInterceptTouchEvent(true)
        row.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        row.isPressed = false
        row.animate().scaleX(1.03f).scaleY(1.03f).translationZ(dp(8f)).setDuration(120).start()
    }

    init {
        orientation = VERTICAL
    }

    override fun onViewAdded(child: View) {
        super.onViewAdded(child)
        child.accessibilityDelegate = object : View.AccessibilityDelegate() {
            override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfo) {
                super.onInitializeAccessibilityNodeInfo(host, info)
                val index = indexOfChild(host)
                info.addAction(AccessibilityAction(R.id.action_delete, labels.delete))
                if (onMove != null && index > 0) {
                    info.addAction(AccessibilityAction(R.id.action_move_up, labels.moveUp))
                }
                if (onMove != null && index < childCount - 1) {
                    info.addAction(AccessibilityAction(R.id.action_move_down, labels.moveDown))
                }
            }

            override fun performAccessibilityAction(host: View, action: Int, args: Bundle?): Boolean {
                val index = indexOfChild(host)
                when (action) {
                    R.id.action_delete -> onDelete(index)
                    R.id.action_move_up -> onMove?.invoke(index, index - 1)
                    R.id.action_move_down -> onMove?.invoke(index, index + 1)
                    else -> return super.performAccessibilityAction(host, action, args)
                }
                return true
            }
        }
    }

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                mode = Mode.NONE
                downX = event.x
                downY = event.y
                target = rowAt(event.y)
                velocity?.recycle()
                velocity = VelocityTracker.obtain().apply { addMovement(event) }
                if (target != null && onMove != null && childCount > 1) {
                    postDelayed(startDrag, ViewConfiguration.getLongPressTimeout().toLong())
                }
            }
            MotionEvent.ACTION_MOVE -> {
                velocity?.addMovement(event)
                if (mode == Mode.DRAG) return true
                val dx = event.x - downX
                val dy = event.y - downY
                if (abs(dx) > slop || abs(dy) > slop) removeCallbacks(startDrag)
                if (target != null && dx > slop && dx > abs(dy) * 1.5f) {
                    mode = Mode.SWIPE
                    parent?.requestDisallowInterceptTouchEvent(true)
                    return true
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                removeCallbacks(startDrag)
                if (mode == Mode.DRAG) {
                    // Pulsación larga soltada sin mover: se deja la fila como estaba.
                    target?.let { finishDrag(it, cancelled = true) }
                    mode = Mode.NONE
                    target = null
                    return true
                }
            }
        }
        return mode != Mode.NONE
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        // Filas que no son tocables: los gestos llegan aquí directamente, sin pasar por la intercepción.
        if (mode == Mode.NONE) {
            onInterceptTouchEvent(event)
            if (event.actionMasked == MotionEvent.ACTION_DOWN) return target != null
        }
        val row = target ?: return false
        if (event.actionMasked != MotionEvent.ACTION_DOWN) velocity?.addMovement(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_MOVE -> when (mode) {
                Mode.SWIPE -> {
                    val dx = (event.x - downX).coerceAtLeast(0f)
                    row.translationX = dx
                    row.alpha = 1f - (dx / width).coerceIn(0f, 1f) * 0.7f
                }
                Mode.DRAG -> {
                    row.translationY = event.y - downY
                    shiftOthers(row)
                }
                Mode.NONE -> Unit
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val cancelled = event.actionMasked == MotionEvent.ACTION_CANCEL
                when (mode) {
                    Mode.SWIPE -> finishSwipe(row, cancelled)
                    Mode.DRAG -> finishDrag(row, cancelled)
                    Mode.NONE -> Unit
                }
                mode = Mode.NONE
                target = null
                velocity?.recycle()
                velocity = null
            }
        }
        return true
    }

    private fun finishSwipe(row: View, cancelled: Boolean) {
        val speed = velocity?.run { computeCurrentVelocity(1000); xVelocity } ?: 0f
        val gone = !cancelled && (row.translationX > width * 0.4f || speed > minFling)
        if (gone) {
            val index = indexOfChild(row)
            row.animate().translationX(width.toFloat()).alpha(0f).setDuration(180)
                .withEndAction { onDelete(index) }.start()
        } else {
            row.animate().translationX(0f).alpha(1f).setDuration(180).start()
        }
    }

    private fun finishDrag(row: View, cancelled: Boolean) {
        val from = indexOfChild(row)
        val to = if (cancelled) from else targetIndex(row)
        for (i in 0 until childCount) getChildAt(i).animate().cancel()
        for (i in 0 until childCount) getChildAt(i).apply {
            translationY = 0f
            scaleX = 1f
            scaleY = 1f
            translationZ = 0f
        }
        if (to != from) {
            // Se mueve la vista ya, para que no haya un salto antes de que se reconstruya la lista.
            removeViewAt(from)
            addView(row, to)
            onMove?.invoke(from, to)
        }
    }

    /** Posición a la que iría [row] si se soltara ahora: según dónde está su centro. */
    private fun targetIndex(row: View): Int {
        val center = row.top + row.translationY + row.height / 2f
        var index = 0
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child !== row && center > child.top + child.height / 2f) index++
        }
        return index
    }

    /** Aparta las demás filas para dejar hueco donde caería la que se arrastra. */
    private fun shiftOthers(row: View) {
        val from = indexOfChild(row)
        val to = targetIndex(row)
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child === row) continue
            val shift = when {
                i in (from + 1)..to -> -row.height.toFloat()
                i in to until from -> row.height.toFloat()
                else -> 0f
            }
            if (child.translationY != shift) {
                child.animate().translationY(shift).setDuration(150).start()
            }
        }
    }

    private fun rowAt(y: Float): View? =
        (0 until childCount).map(::getChildAt).firstOrNull { y >= it.top && y < it.bottom }

    private fun dp(value: Float) = value * resources.displayMetrics.density
}
