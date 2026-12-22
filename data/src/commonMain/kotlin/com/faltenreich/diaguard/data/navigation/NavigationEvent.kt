package com.faltenreich.diaguard.data.navigation

sealed interface NavigationEvent {

    data class NavigateTo(
        val target: NavigationTarget,
        val clearHistory: Boolean,
    ) : NavigationEvent

    data object NavigateBack : NavigationEvent
}