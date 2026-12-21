package com.faltenreich.diaguard.data.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.savedstate.compose.serialization.serializers.SnapshotStateListSerializer

class Navigation(
    private val backStack: SnapshotStateList<NavigationTarget>,
) : MutableList<NavigationTarget> by backStack {

    fun add(element: NavigationTarget, clearHistory: Boolean = false): Boolean {
        if (clearHistory) {
            clear()
        }
        return add(element)
    }
}

@Composable
fun rememberNavigation(
    start: NavigationTarget,
): Navigation {
    val backStack = rememberSerializable(
        serializer = SnapshotStateListSerializer(),
        init = { mutableStateListOf(start) },
    )
    return remember { Navigation(backStack) }
}