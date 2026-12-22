package com.faltenreich.diaguard.preference.food

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.data.navigation.Screen
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.food
import com.faltenreich.diaguard.view.bar.TextTopAppBar
import com.faltenreich.diaguard.view.bar.TopAppBarStyle
import kotlinx.serialization.Serializable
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
        topBar = { TextTopAppBar(text = stringResource(Res.string.food)) },
    ) {
        FoodPreferenceList(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}

@Serializable
data object FoodPreferenceListScreen : Screen {

    @Composable
    override fun TopAppBar(): TopAppBarStyle {
        return TopAppBarStyle.CenterAligned {
            Text(stringResource(Res.string.food))
        }
    }

    @Composable
    override fun Content() {
        val viewModel = viewModel<FoodPreferenceListViewModel>()
        FoodPreferenceList(
            state = viewModel.collectState(),
            onIntent = viewModel::dispatchIntent,
        )
    }
}