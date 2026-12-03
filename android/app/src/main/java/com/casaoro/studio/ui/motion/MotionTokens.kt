package com.casaoro.studio.ui.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.IntSize

object MotionDuration {
    const val MICRO = 100
    const val SHORT = 200
    const val MEDIUM = 350
    const val LONG = 500
}

object MotionEasing {
    val Standard = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val Decelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val Accelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
}

object MotionSpring {
    fun <T> snappy() = spring<T>(
        dampingRatio = 0.85f,
        stiffness = Spring.StiffnessMedium,
    )

    fun <T> gentle() = spring<T>(
        dampingRatio = 0.78f,
        stiffness = Spring.StiffnessLow,
    )

    fun sizeTween(reducedMotion: Boolean) = tween<IntSize>(
        durationMillis = if (reducedMotion) 0 else MotionDuration.MEDIUM,
        easing = MotionEasing.Standard,
    )
}

val LocalReducedMotion = staticCompositionLocalOf { false }
