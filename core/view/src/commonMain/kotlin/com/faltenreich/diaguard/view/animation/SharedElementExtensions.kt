package com.faltenreich.diaguard.view.animation

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun Modifier.sharedElement(key: String?): Modifier {
    val scope = LocalSharedTransitionScope.current
    return if (key != null) {
        with(scope) {
            sharedBounds(
                sharedContentState = rememberSharedContentState(key = key),
                animatedVisibilityScope = LocalAnimatedVisibilityScope.current,
                resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
            )
        }
    } else {
        this@sharedElement
    }
}