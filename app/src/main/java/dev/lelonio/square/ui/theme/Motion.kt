package dev.lelonio.square.ui.theme

import android.animation.ValueAnimator

/**
 * Use the system animator scale for the app's own transitions too. Android 8+
 * is the app's minimum version, so this is available on every supported device.
 */
fun spotterMotionEnabled(): Boolean = ValueAnimator.areAnimatorsEnabled()

fun spotterMotionDuration(requestedMillis: Int): Int =
    if (spotterMotionEnabled()) requestedMillis else 0

