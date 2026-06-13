package hr.algebra.androidfinal.util.animation

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator

object Animations {

    const val DURATION_SHORT = 200L
    const val DURATION_MEDIUM = 400L
    const val DURATION_LONG = 600L

    private val decelerate = DecelerateInterpolator()
    private val overshoot = OvershootInterpolator(1.5f)

    fun fadeIn(view: View, duration: Long = DURATION_MEDIUM): ObjectAnimator =
        ObjectAnimator.ofFloat(view, View.ALPHA, 0f, 1f).apply {
            this.duration = duration
            interpolator = decelerate
        }

    fun fadeOut(view: View, duration: Long = DURATION_SHORT): ObjectAnimator =
        ObjectAnimator.ofFloat(view, View.ALPHA, 1f, 0f).apply {
            this.duration = duration
            interpolator = decelerate
        }

    fun popIn(view: View, duration: Long = DURATION_MEDIUM): AnimatorSet {
        val scaleX = ObjectAnimator.ofFloat(view, View.SCALE_X, 0.5f, 1f)
        val scaleY = ObjectAnimator.ofFloat(view, View.SCALE_Y, 0.5f, 1f)
        val alpha  = ObjectAnimator.ofFloat(view, View.ALPHA, 0f, 1f)
        return AnimatorSet().apply {
            playTogether(scaleX, scaleY, alpha)
            this.duration = duration
            interpolator = overshoot
        }
    }

    fun slideUp(view: View, fromY: Float = 80f, duration: Long = DURATION_MEDIUM): AnimatorSet {
        val translateY = ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, fromY, 0f)
        val alpha      = ObjectAnimator.ofFloat(view, View.ALPHA, 0f, 1f)
        return AnimatorSet().apply {
            playTogether(translateY, alpha)
            this.duration = duration
            interpolator = decelerate
        }
    }
}
