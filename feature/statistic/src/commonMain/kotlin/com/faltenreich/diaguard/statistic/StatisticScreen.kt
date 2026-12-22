package com.faltenreich.diaguard.statistic

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.statistic
import com.faltenreich.diaguard.view.bar.TextTopAppBar
import org.jetbrains.compose.resources.stringResource

@Composable
context(navigation: Navigation)
fun StatisticScreen(
    modifier: Modifier = Modifier,
    viewModel: StatisticViewModel = viewModel<StatisticViewModel>(),
) {
    val state = viewModel.collectState()

    ScreenScaffold(
        modifier = modifier,
        topBar = { TextTopAppBar(text = stringResource(Res.string.statistic)) },
    ) {
        Statistic(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}