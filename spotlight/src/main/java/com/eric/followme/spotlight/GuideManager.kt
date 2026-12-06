package com.eric.followme.spotlight

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import kotlin.math.max
import android.graphics.Rect
import android.view.MotionEvent

/** Adds and controls a spotlight sequence over an Activity's content. */
interface GuideListener {
    fun onStepChanged(index: Int, step: GuideStep) {}
    fun onSkipped(index: Int) {}
    fun onFinished() {}
}

class GuideManager(private val activity: AppCompatActivity) : androidx.lifecycle.DefaultLifecycleObserver {
    init { activity.lifecycle.addObserver(this) }
    override fun onDestroy(owner: androidx.lifecycle.LifecycleOwner) { dismiss(); activity.lifecycle.removeObserver(this) }
    var listener: GuideListener? = null
    var persistKey: String? = null
    var options: GuideOptions = GuideOptions()
    private var overlay: GuideOverlayView? = null
    private var steps: List<GuideStep> = emptyList()
    private var index = 0
    private var currentStep: GuideStep? = null
    private var onFinished: (() -> Unit)? = null

    @JvmOverloads
    fun start(steps: List<GuideStep>, onFinished: (() -> Unit)? = null) {
        if (steps.isEmpty()) return
        if (isCompleted()) return
        dismiss()
        this.steps = steps
        this.onFinished = onFinished
        index = 0
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        overlay?.let { root.removeView(it) }
        overlay = GuideOverlayView(activity).also { view ->
            root.addView(view, ViewGroup.LayoutParams(-1, -1))
            view.setOnAction { action ->
                when (action) {
                    GuideOverlayView.Action.NEXT -> if (index < this.steps.lastIndex) { index++; showStep() } else finish()
                    GuideOverlayView.Action.PREVIOUS -> if (index > 0) { index--; showStep() }
                    GuideOverlayView.Action.SKIP -> skip()
                }
            }
            view.alpha = 0f
            view.animate().alpha(1f).setDuration(220L).start()
            ViewCompat.postOnAnimation(view) { showStep() }
        }
    }

    fun next() { if (index < steps.lastIndex) { index++; showStep() } else finish() }
    fun previous() { if (index > 0) { index--; showStep() } }
    fun skip() { listener?.onSkipped(index); dismiss() }

    fun dismiss() {
        overlay?.let { it.animate().cancel(); (it.parent as? ViewGroup)?.removeView(it) }
        overlay = null
        steps = emptyList()
        onFinished = null
    }

    fun reset() { persistKey?.let { preferences.edit().remove("spotlight_done_$it").apply() } }
    fun isCompleted(): Boolean = persistKey?.let { preferences.getBoolean("spotlight_done_$it", false) } ?: false
    private val preferences get() = activity.getSharedPreferences("SpotlightGuide", android.content.Context.MODE_PRIVATE)

    private fun showStep() {
        val view = overlay ?: return
        val step = steps.getOrNull(index) ?: return
        currentStep = step
        step.target.requestRectangleOnScreen(Rect(0, 0, step.target.width, step.target.height), true)
        step.target.post {
            if (overlay === view && step.target.isAttachedToWindow) {
                view.show(step, options, index, steps.size)
                listener?.onStepChanged(index, step)
            }
        }
    }

    private fun finish() {
        val current = overlay ?: return
        overlay = null
        val completedKey = persistKey
        val completedCallback = onFinished
        val completedListener = listener
        onFinished = null
        steps = emptyList()
        current.animate().alpha(0f).setDuration(180L).withEndAction {
            (current.parent as? ViewGroup)?.removeView(current)
            completedKey?.let { preferences.edit().putBoolean("spotlight_done_$it", true).apply() }
            completedCallback?.invoke()
            completedListener?.onFinished()
        }.start()
    }
}

private class GuideOverlayView(context: Context) : FrameLayout(context) {
    enum class Action { PREVIOUS, NEXT, SKIP }
    private val density = resources.displayMetrics.density
    private val shadePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR)
    }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFB9F36A.toInt(); style = Paint.Style.STROKE; strokeWidth = 2f * density
    }
    private val rect = RectF()
    private var step: GuideStep? = null
    private var hole = RectF()
    private var radius = 0f
    private var transition: ValueAnimator? = null
    private var targetPressed = false
    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
    private val arrowPath = Path()
    private var destinationBounds = RectF()
    private var bubbleBelow = true
    private var displayedIndex = 0
    private var displayedTotal = 0
    private var options = GuideOptions()
    private val layoutObserver = android.view.ViewTreeObserver.OnPreDrawListener {
        val target = step?.target
        if (target != null && target.isAttachedToWindow && transition?.isRunning != true) {
            val a = IntArray(2); val b = IntArray(2)
            target.getLocationInWindow(a); getLocationInWindow(b)
            val pad = ((step?.paddingDp ?: options.paddingDp)) * density
            val updated = RectF(a[0]-b[0]-pad, a[1]-b[1]-pad, a[0]-b[0]+target.width+pad, a[1]-b[1]+target.height+pad)
            if (updated != destinationBounds) show(step!!, options, displayedIndex, displayedTotal, false)
        }
        true
    }
    private var onAction: ((Action) -> Unit)? = null
    private val bubble = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(18), dp(20), dp(16))
        background = rounded(0xFFFFFFFF.toInt(), 20f)
        elevation = dp(12).toFloat()
    }
    private val eyebrow = TextView(context).apply {
        textSize = 11f; letterSpacing = .08f; setTextColor(0xFF718071.toInt())
    }
    private val title = TextView(context).apply {
        textSize = 20f; setTextColor(0xFF17221C.toInt()); setTypeface(typeface, android.graphics.Typeface.BOLD)
    }
    private val description = TextView(context).apply {
        textSize = 14f; setTextColor(0xFF59655B.toInt()); setLineSpacing(dp(3).toFloat(), 1f)
    }
    private val buttons = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
    private val skip = actionText("跳过", Action.SKIP)
    private val previous = actionText("上一步", Action.PREVIOUS)
    private val next = TextView(context).apply {
        textSize = 14f; setTextColor(0xFF15200F.toInt()); gravity = Gravity.CENTER
        setPadding(dp(16), dp(10), dp(16), dp(10)); background = rounded(0xFFB9F36A.toInt(), 24f)
        setOnClickListener { onAction?.invoke(Action.NEXT) }
    }

    init {
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        setWillNotDraw(false)
        isClickable = true
        bubble.addView(eyebrow)
        bubble.addView(title, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(9) })
        bubble.addView(description, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(7) })
        buttons.addView(skip)
        buttons.addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
        buttons.addView(previous)
        buttons.addView(next, LinearLayout.LayoutParams(-2, -2).apply { leftMargin = dp(8) })
        bubble.addView(buttons, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })
        addView(bubble, LayoutParams(-1, -2))
        setOnClickListener { }
    }

    private fun actionText(label: String, action: Action) = TextView(context).apply {
        text = label; textSize = 14f; setTextColor(0xFF667266.toInt()); gravity = Gravity.CENTER
        setPadding(dp(12), dp(10), dp(12), dp(10)); setOnClickListener { onAction?.invoke(action) }
    }

    override fun onAttachedToWindow() { super.onAttachedToWindow(); viewTreeObserver.addOnPreDrawListener(layoutObserver) }
    override fun onDetachedFromWindow() {
        if (viewTreeObserver.isAlive) viewTreeObserver.removeOnPreDrawListener(layoutObserver)
        transition?.cancel(); bubble.animate().cancel(); super.onDetachedFromWindow()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val item = step
        if (item != null && (item.allowTargetClick ?: options.allowTargetClick)) {
            val inside = if ((item.shape ?: options.shape) == GuideStep.Shape.CIRCLE) {
                val dx = event.x-hole.centerX(); val dy = event.y-hole.centerY()
                dx*dx+dy*dy <= radius*radius
            } else hole.contains(event.x, event.y)
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> targetPressed = inside
                MotionEvent.ACTION_MOVE -> if (!inside) targetPressed = false
                MotionEvent.ACTION_CANCEL -> targetPressed = false
                MotionEvent.ACTION_UP -> {
                    if (targetPressed && inside) {
                        item.target.performClick()
                        if (item.advanceOnTargetClick ?: options.advanceOnTargetClick) onAction?.invoke(Action.NEXT)
                    }
                    targetPressed = false
                }
            }
            return true
        }
        return super.onTouchEvent(event)
    }

    fun setOnAction(listener: (Action) -> Unit) { onAction = listener }

    fun show(item: GuideStep, options: GuideOptions, index: Int, total: Int, animate: Boolean = true) {
        displayedIndex = index; displayedTotal = total; this.options = options
        step = item
        val shape = item.shape ?: options.shape
        val paddingDp = item.paddingDp ?: options.paddingDp
        val cornerRadiusDp = item.cornerRadiusDp ?: options.cornerRadiusDp
        val allowTargetClick = item.allowTargetClick ?: options.allowTargetClick
        val overlayColor = item.overlayColor ?: options.overlayColor
        val nextText = item.nextText ?: options.nextText
        val previousText = item.previousText ?: options.previousText
        val skipText = item.skipText ?: options.skipText
        val finishText = item.finishText ?: options.finishText
        val showArrow = item.showArrow ?: options.showArrow
        val advanceOnTargetClick = item.advanceOnTargetClick ?: options.advanceOnTargetClick
        val animationDurationMillis = item.animationDurationMillis ?: options.animationDurationMillis
        shadePaint.color = overlayColor
        val target = IntArray(2)
        item.target.getLocationInWindow(target)
        val overlayLocation = IntArray(2)
        getLocationInWindow(overlayLocation)
        val pad = paddingDp * density
        transition?.cancel()
        val oldHole = RectF(hole)
        val destination = RectF(
            target[0] - overlayLocation[0] - pad,
            target[1] - overlayLocation[1] - pad,
            target[0] - overlayLocation[0] + item.target.width + pad,
            target[1] - overlayLocation[1] + item.target.height + pad
        )
        destinationBounds.set(destination)
        hole = RectF(destination)
        if (animate && !oldHole.isEmpty) {
            transition = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = animationDurationMillis.coerceAtLeast(0L)
                addUpdateListener {
                    val f = it.animatedValue as Float
                    hole.set(oldHole.left + (destination.left-oldHole.left)*f, oldHole.top + (destination.top-oldHole.top)*f, oldHole.right + (destination.right-oldHole.right)*f, oldHole.bottom + (destination.bottom-oldHole.bottom)*f)
                    radius = if (shape == GuideStep.Shape.CIRCLE) max(hole.width(), hole.height()) / 2f else cornerRadiusDp * density
                    invalidate()
                }
                start()
            }
        }
        radius = if (shape == GuideStep.Shape.CIRCLE) max(hole.width(), hole.height()) / 2f else cornerRadiusDp * density
        eyebrow.text = "SPOTLIGHT   /   ${index + 1} OF $total"
        title.text = item.title
        description.text = item.description
        previous.visibility = if (index == 0) GONE else VISIBLE
        next.text = if (index == total - 1) finishText else nextText
        previous.text = previousText
        skip.text = skipText
        post { positionBubble() }
        invalidate()
        if (animate) ValueAnimator.ofFloat(0.96f, 1f).apply {
            duration = 220L; interpolator = DecelerateInterpolator()
            addUpdateListener { bubble.scaleX = it.animatedValue as Float; bubble.scaleY = bubble.scaleX }
            start()
        }
    }

    private fun positionBubble() {
        val lp = bubble.layoutParams as LayoutParams
        val margin = dp(20)
        lp.width = width - margin * 2
        bubble.measure(MeasureSpec.makeMeasureSpec(lp.width.coerceAtLeast(1), MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec((height - dp(40)).coerceAtLeast(1), MeasureSpec.AT_MOST))
        val measured = bubble.measuredHeight
        val below = height - hole.bottom
        lp.gravity = Gravity.TOP or Gravity.START
        lp.leftMargin = margin
        bubbleBelow = when (step?.bubblePosition ?: options.bubblePosition) {
            BubblePosition.AUTO -> below >= measured + dp(24) || below >= hole.top
            BubblePosition.ABOVE -> false
            BubblePosition.BELOW -> true
        }
        val desiredTop = if (bubbleBelow) hole.bottom.toInt() + dp(18) else hole.top.toInt() - measured - dp(18)
        lp.topMargin = desiredTop.coerceIn(dp(12), maxOf(dp(12), height-measured-dp(12)))
        bubble.layoutParams = lp
        bubble.alpha = 1f
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val save = canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), null)
        canvas.drawColor(shadePaint.color)
        val item = step
        if (item == null) { canvas.restoreToCount(save); return }
        if ((item.shape ?: options.shape) == GuideStep.Shape.CIRCLE) {
            canvas.drawCircle(hole.centerX(), hole.centerY(), radius, holePaint)
            canvas.drawCircle(hole.centerX(), hole.centerY(), radius + dp(2), ringPaint)
        } else {
            rect.set(hole)
            canvas.drawRoundRect(rect, radius, radius, holePaint)
            rect.inset(-dp(2).toFloat(), -dp(2).toFloat())
            canvas.drawRoundRect(rect, radius + dp(2), radius + dp(2), ringPaint)
        }
        canvas.restoreToCount(save)
        if (item.showArrow ?: options.showArrow) {
            val lp = bubble.layoutParams as LayoutParams
            val x = hole.centerX().coerceIn(dp(40).toFloat(), maxOf(dp(40).toFloat(), width-dp(40).toFloat()))
            val y = if (bubbleBelow) lp.topMargin.toFloat() else (lp.topMargin+bubble.measuredHeight).toFloat()
            arrowPath.reset(); arrowPath.moveTo(x-dp(8), y); arrowPath.lineTo(x+dp(8), y)
            arrowPath.lineTo(x, y + if (bubbleBelow) -dp(9).toFloat() else dp(9).toFloat()); arrowPath.close()
            canvas.drawPath(arrowPath, arrowPaint)
        }
    }

    private fun dp(value: Int) = (value * density + .5f).toInt()
    private fun rounded(color: Int, radiusDp: Float) = android.graphics.drawable.GradientDrawable().apply {
        setColor(color); cornerRadius = radiusDp * density
    }
}
