package com.faltenreich.diaguard.navigation

import com.faltenreich.diaguard.data.navigation.NavigationEvent
import com.faltenreich.diaguard.data.navigation.NavigationEventBus
import com.faltenreich.diaguard.data.navigation.NavigationTarget

class NavigateToUseCase internal constructor(private val navigationEventBus: NavigationEventBus) {

    suspend operator fun invoke(target: NavigationTarget, popHistory: Boolean = false) {
        navigationEventBus.postEvent(NavigationEvent.NavigateTo(target, popHistory))
    }
}