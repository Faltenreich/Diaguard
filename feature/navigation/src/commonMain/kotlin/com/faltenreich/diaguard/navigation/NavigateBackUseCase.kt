package com.faltenreich.diaguard.navigation

import com.faltenreich.diaguard.data.navigation.NavigationEvent
import com.faltenreich.diaguard.data.navigation.NavigationEventBus

class NavigateBackUseCase internal constructor(private val navigationEventBus: NavigationEventBus) {

    suspend operator fun invoke() {
        navigationEventBus.postEvent(NavigationEvent.NavigateBack)
    }
}