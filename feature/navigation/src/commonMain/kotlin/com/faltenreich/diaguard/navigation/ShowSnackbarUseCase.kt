package com.faltenreich.diaguard.navigation

import com.faltenreich.diaguard.data.navigation.NavigationEvent
import com.faltenreich.diaguard.data.navigation.NavigationEventBus
import com.faltenreich.diaguard.view.bar.SnackbarDuration

class ShowSnackbarUseCase(private val navigationEventBus: NavigationEventBus) {

    suspend operator fun invoke(
        message: String,
        actionLabel: String? = null,
        withDismissAction: Boolean = false,
        duration: SnackbarDuration =
            if (actionLabel != null) SnackbarDuration.INDEFINITE
            else SnackbarDuration.SHORT,
    ) {
        navigationEventBus.postEvent(
            NavigationEvent.ShowSnackbar(
                message = message,
                actionLabel = actionLabel,
                withDismissAction = withDismissAction,
                duration = duration,
            )
        )
    }
}