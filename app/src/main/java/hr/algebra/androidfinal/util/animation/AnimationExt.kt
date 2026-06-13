package hr.algebra.androidfinal.util.animation

import android.view.View

fun View.fadeIn(duration: Long = Animations.DURATION_MEDIUM) {
    alpha = 0f
    visibility = View.VISIBLE
    Animations.fadeIn(this, duration).start()
}

fun View.fadeOut(duration: Long = Animations.DURATION_SHORT, onEnd: (() -> Unit)? = null) {
    val anim = Animations.fadeOut(this, duration)
    if (onEnd != null) {
        anim.addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                onEnd()
            }
        })
    }
    anim.start()
}

fun View.popIn(duration: Long = Animations.DURATION_MEDIUM) {
    scaleX = 0.5f
    scaleY = 0.5f
    alpha = 0f
    visibility = View.VISIBLE
    Animations.popIn(this, duration).start()
}

fun View.slideUp(fromY: Float = 80f, duration: Long = Animations.DURATION_MEDIUM) {
    translationY = fromY
    alpha = 0f
    visibility = View.VISIBLE
    Animations.slideUp(this, fromY, duration).start()
}
