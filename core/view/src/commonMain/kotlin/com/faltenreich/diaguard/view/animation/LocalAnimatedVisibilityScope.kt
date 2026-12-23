package com.faltenreich.diaguard.view.animation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.runtime.compositionLocalOf

val LocalAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope> {
    throw IllegalStateException("Missing AnimatedVisibilityScope")
}