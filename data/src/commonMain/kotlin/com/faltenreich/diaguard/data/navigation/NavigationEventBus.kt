package com.faltenreich.diaguard.data.navigation

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class NavigationEventBus internal constructor() {

    private val _events = MutableSharedFlow<NavigationEvent>()
    val events = _events.asSharedFlow()

    suspend fun postEvent(event: NavigationEvent) {
        _events.emit(event)
    }
}