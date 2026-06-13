package hr.algebra.androidfinal.ui.common

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import hr.algebra.androidfinal.R

/**
 * Circular progress ring showing consumed vs. target kcal.
 *
 * Design choices defensible at the oral exam:
 *  - Paint objects allocated once in init, never in onDraw (avoids GC pressure per frame).
 *  - onMeasure respects MeasureSpec so the view works in both wrap_content and fixed-size contexts.
 *  - Padding is honoured by insetting the arc oval.
 *  - Animation reuses the integer resource anim_duration_long so durations stay in sync
 *    with the rest of the animation system (Animations.kt).
 */
class CalorieRingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // -------------------------------------------------------------------------
    // Paint objects — allocated once
    // -------------------------------------------------------------------------

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style      = Paint.Style.STROKE
        strokeCap  = Paint.Cap.ROUND
    }
    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style      = Paint.Style.STROKE
        strokeCap  = Paint.Cap.ROUND
    }
    private val statPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign  = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign  = Paint.Align.CENTER
    }

    // -------------------------------------------------------------------------
    // State
    // -------------------------------------------------------------------------

    private val arcOval      = RectF()
    private var sweepAngle   = 0f       // current animated value
    private var consumed     = 0
    private var target       = 0
    private var animator: ValueAnimator? = null

    // -------------------------------------------------------------------------
    // Initialise from XML attrs
    // -------------------------------------------------------------------------

    init {
        val defTrack    = ContextCompat.getColor(context, R.color.calorie_ring_track)
        val defProgress = ContextCompat.getColor(context, R.color.brand_primary)
        val defStroke   = resources.getDimension(R.dimen.ring_stroke_width)

        if (attrs != null) {
            context.theme.obtainStyledAttributes(
                attrs, R.styleable.CalorieRingView, defStyleAttr, 0
            ).apply {
                try {
                    trackPaint.color    = getColor(R.styleable.CalorieRingView_trackColor,  defTrack)
                    progressPaint.color = getColor(R.styleable.CalorieRingView_ringColor,   defProgress)
                    val sw = getDimension(R.styleable.CalorieRingView_strokeWidth, defStroke)
                    trackPaint.strokeWidth    = sw
                    progressPaint.strokeWidth = sw
                } finally {
                    recycle()
                }
            }
        } else {
            trackPaint.color          = defTrack
            progressPaint.color       = defProgress
            trackPaint.strokeWidth    = defStroke
            progressPaint.strokeWidth = defStroke
        }
    }

    // -------------------------------------------------------------------------
    // Measure & layout
    // -------------------------------------------------------------------------

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desired = resources.getDimensionPixelSize(R.dimen.ring_size)
        val w = resolveSize(desired, widthMeasureSpec)
        val h = resolveSize(desired, heightMeasureSpec)
        setMeasuredDimension(w, h)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val inset = trackPaint.strokeWidth / 2f
        arcOval.set(
            paddingLeft   + inset,
            paddingTop    + inset,
            w - paddingRight  - inset,
            h - paddingBottom - inset
        )
        val statSize  = (arcOval.height() * 0.22f).coerceAtLeast(resources.getDimension(R.dimen.text_size_stat))
        val labelSize = (arcOval.height() * 0.10f).coerceAtLeast(resources.getDimension(R.dimen.text_size_caption))
        statPaint.textSize  = statSize
        labelPaint.textSize = labelSize

        val typedArray = context.theme.obtainStyledAttributes(intArrayOf(com.google.android.material.R.attr.colorOnSurfaceVariant))
        labelPaint.color = typedArray.getColor(0, ContextCompat.getColor(context, R.color.color_on_surface_variant))
        typedArray.recycle()
        statPaint.color  = progressPaint.color
    }

    // -------------------------------------------------------------------------
    // Draw
    // -------------------------------------------------------------------------

    override fun onDraw(canvas: Canvas) {
        // Track (full circle)
        canvas.drawArc(arcOval, -90f, 360f, false, trackPaint)

        // Progress arc
        if (sweepAngle > 0f) {
            canvas.drawArc(arcOval, -90f, sweepAngle, false, progressPaint)
        }

        // Centre text
        val cx = arcOval.centerX()
        val cy = arcOval.centerY()

        val statMetrics = statPaint.fontMetrics
        val statHeight  = statMetrics.descent - statMetrics.ascent
        val labelMetrics = labelPaint.fontMetrics
        val labelHeight  = labelMetrics.descent - labelMetrics.ascent
        val gap = labelHeight * 0.2f

        val totalH = statHeight + gap + labelHeight
        val statY  = cy - totalH / 2f - statMetrics.ascent
        val labelY = statY + statMetrics.descent + gap - labelMetrics.ascent

        canvas.drawText(consumed.toString(), cx, statY,  statPaint)
        canvas.drawText("/ $target kcal",   cx, labelY, labelPaint)
    }

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    fun setProgress(consumed: Int, target: Int) {
        this.consumed = consumed
        this.target   = target

        val targetSweep = if (target > 0) {
            (consumed.toFloat() / target.toFloat() * 360f).coerceIn(0f, 360f)
        } else 0f

        animator?.cancel()
        animator = ValueAnimator.ofFloat(sweepAngle, targetSweep).apply {
            duration     = resources.getInteger(R.integer.anim_duration_long).toLong()
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                sweepAngle = it.animatedValue as Float
                invalidate()
            }
        }
        animator!!.start()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        animator?.cancel()
    }
}