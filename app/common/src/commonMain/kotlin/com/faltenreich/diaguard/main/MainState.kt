package com.faltenreich.diaguard.main

import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.data.preference.color.ColorScheme
import com.faltenreich.diaguard.view.bar.BottomAppBarStyle
import com.faltenreich.diaguard.view.bar.TopAppBarStyle

data class MainState(
    val startScreen: NavigationTarget,
    val colorScheme: ColorScheme,
    val topAppBarStyle: TopAppBarStyle,
    val bottomAppBarStyle: BottomAppBarStyle,
)