package com.faltenreich.diaguard.main

import com.faltenreich.diaguard.data.navigation.NavigationTarget

sealed interface MainEvent {

    data class NavigateTo(
        val screen: NavigationTarget,
        val clearHistory: Boolean,
    ) : MainEvent

    data object NavigateBack : MainEvent
}