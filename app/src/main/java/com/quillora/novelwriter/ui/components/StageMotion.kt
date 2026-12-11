// File: app/src/main/java/com/quillora/novelwriter/ui/components/StageMotion.kt
// Shared Material 3 expressive motion: the emphasized easing curves every
// animation in the app rides on, plus the common transition specs.

package com.quillora.novelwriter.ui.components

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically

val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

/** Soft entrance: fade + rise on the emphasized decelerate curve. */
fun stageEnter(delayMillis: Int = 0): EnterTransition =
    fadeIn(tween(380, delayMillis, EmphasizedDecelerate)) +
        slideInVertically(
            animationSpec = tween(420, delayMillis, EmphasizedDecelerate),
            initialOffsetY = { it / 12 },
        )

/** Soft exit: fade + sink on the emphasized accelerate curve. */
fun stageExit(): ExitTransition =
    fadeOut(tween(200, 0, EmphasizedAccelerate)) +
        slideOutVertically(
            animationSpec = tween(220, 0, EmphasizedAccelerate),
            targetOffsetY = { it / 14 },
        )

/** Panel expansion (accordions, detail rows). */
fun panelEnter(): EnterTransition =
    expandVertically(
        animationSpec = tween(340, 0, EmphasizedDecelerate),
    ) + fadeIn(tween(280, 40, EmphasizedDecelerate))

fun panelExit(): ExitTransition =
    shrinkVertically(
        animationSpec = tween(240, 0, EmphasizedAccelerate),
    ) + fadeOut(tween(180, 0, EmphasizedAccelerate))
