package com.faltenreich.diaguard.main

import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.view.bar.SnackbarDuration

sealed interface MainEvent {

    data class NavigateTo(
        val screen: NavigationTarget,
        val clearHistory: Boolean,
    ) : MainEvent

    data object NavigateBack : MainEvent

    data class ShowSnackbar(
        val message: String,
        val actionLabel: String?,
        val withDismissAction: Boolean,
        val duration: SnackbarDuration,
    ) : MainEvent
}