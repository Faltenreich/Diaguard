package com.faltenreich.diaguard.preference.food

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.food
import org.jetbrains.compose.resources.stringResource

@Composable
context(navigation: Navigation)
fun FoodPreferenceListScreen(
    modifier: Modifier = Modifier,
    viewModel: FoodPreferenceListViewModel = viewModel<FoodPreferenceListViewModel>(),
) {
    val state = viewModel.collectState()

    ScreenScaffold(
        modifier = modifier,
        topBar = { ScreenTopAppBar(title = stringResource(Res.string.food)) },
    ) {
        FoodPreferenceList(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}