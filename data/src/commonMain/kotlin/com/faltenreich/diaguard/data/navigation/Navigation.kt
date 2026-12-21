package com.faltenreich.diaguard.data.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList

class Navigation(
    private val backStack: SnapshotStateList<NavigationTarget>,
) : MutableList<NavigationTarget> by backStack

@Composable
fun rememberNavigation(
    backStack: SnapshotStateList<NavigationTarget>,
): Navigation {
    return remember { Navigation(backStack) }
}