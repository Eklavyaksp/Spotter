package dev.yashksp.riff.ui.theme

import android.animation.ValueAnimator

/**
 * Use the system animator scale for the app's own transitions too. Android 8+
 * is the app's minimum version, so this is available on every supported device.
 */
fun riffMotionEnabled(): Boolean = ValueAnimator.areAnimatorsEnabled()

fun riffMotionDuration(requestedMillis: Int): Int =
    if (riffMotionEnabled()) requestedMillis else 0
