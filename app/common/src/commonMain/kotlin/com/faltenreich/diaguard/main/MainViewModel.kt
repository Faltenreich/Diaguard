package com.faltenreich.diaguard.main

import com.faltenreich.diaguard.architecture.viewmodel.ViewModel
import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.data.preference.color.ColorSchemePreference
import com.faltenreich.diaguard.data.preference.startscreen.StartScreen
import com.faltenreich.diaguard.data.preference.startscreen.StartScreenPreference
import com.faltenreich.diaguard.preference.GetPreferenceUseCase
import kotlinx.coroutines.flow.combine

class MainViewModel(
    getPreference: GetPreferenceUseCase,
) : ViewModel<MainState, Unit, Unit>() {

    override val state = combine(
        getPreference(StartScreenPreference),
        getPreference(ColorSchemePreference),
    ) { startScreen, colorScheme ->
        MainState(
            startScreen = when (startScreen) {
                StartScreen.DASHBOARD -> NavigationTarget.Dashboard
                StartScreen.TIMELINE -> NavigationTarget.Timeline
                StartScreen.LOG -> NavigationTarget.Log
            },
            colorScheme = colorScheme,
        )
    }
}