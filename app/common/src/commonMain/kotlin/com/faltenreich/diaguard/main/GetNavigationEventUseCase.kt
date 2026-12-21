package com.faltenreich.diaguard.main

import com.faltenreich.diaguard.data.navigation.NavigationEvent
import com.faltenreich.diaguard.data.navigation.NavigationEventBus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetNavigationEventUseCase(
    private val navigationEventBus: NavigationEventBus,
) {

    operator fun invoke(): Flow<MainEvent> {
        return navigationEventBus.events.map { event ->
            with(event) {
                when (this) {
                    is NavigationEvent.NavigateTo -> MainEvent.NavigateTo(
                        screen = target,
                        clearHistory = clearHistory,
                    )

                    is NavigationEvent.NavigateBack -> MainEvent.NavigateBack
                    is NavigationEvent.ShowSnackbar -> MainEvent.ShowSnackbar(
                        message = message,
                        actionLabel = actionLabel,
                        withDismissAction = withDismissAction,
                        duration = duration,
                    )
                }
            }
        }
    }
}