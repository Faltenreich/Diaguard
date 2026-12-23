package com.faltenreich.diaguard

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.faltenreich.diaguard.data.preference.color.ColorTheme
import com.faltenreich.diaguard.data.preference.color.LocalColorTheme
import com.faltenreich.diaguard.data.preference.color.asTheme
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.main.MainView
import com.faltenreich.diaguard.startup.StartupView
import com.faltenreich.diaguard.system.notification.Shortcut
import com.faltenreich.diaguard.view.theme.AppTheme
import com.faltenreich.diaguard.view.window.keyboardPadding

@Composable
fun AppView(
    shortcut: Shortcut?,
    modifier: Modifier = Modifier,
    viewModel: AppViewModel = viewModel(),
) {
    val state = viewModel.collectState() ?: return
    val colorTheme = state.colorScheme.asTheme()

    // TODO: Move logic into MainView(Model)
    AppTheme(isDarkColorScheme = colorTheme == ColorTheme.DARK) {
        CompositionLocalProvider(LocalColorTheme provides colorTheme) {
            Surface(modifier = modifier.fillMaxSize().keyboardPadding()) {
                when (state) {
                    is AppState.FirstStart -> StartupView()
                    is AppState.SubsequentStart -> MainView(shortcut)
                }
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppView(shortcut = null)
}