package com.faltenreich.diaguard.preference.overview

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.preferences
import org.jetbrains.compose.resources.stringResource

@Composable
context(navigation: Navigation)
fun OverviewPreferenceListScreen(
    modifier: Modifier = Modifier,
) {
    val viewModel = viewModel<OverviewPreferenceListViewModel>()
    val state = viewModel.collectState()

    ScreenScaffold(
        modifier = modifier,
        topBar = { ScreenTopAppBar(title = stringResource(Res.string.preferences)) },
    ) {
        OverviewPreferenceList(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}