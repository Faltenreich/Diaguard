package com.faltenreich.diaguard.main

import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.data.preference.color.ColorScheme

data class MainState(
    val startScreen: NavigationTarget,
    val colorScheme: ColorScheme,
)