package com.faltenreich.diaguard.food.eaten.list

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.entry_new_description
import com.faltenreich.diaguard.resource.food_eaten
import com.faltenreich.diaguard.resource.ic_add
import com.faltenreich.diaguard.view.button.TooltipFloatingActionButton
import com.faltenreich.diaguard.view.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.core.parameter.parametersOf

@Composable
context(navigation: Navigation)
fun FoodEatenListScreen(
    key: NavigationTarget.FoodEatenList,
    modifier: Modifier = Modifier,
    viewModel: FoodEatenListViewModel = viewModel<FoodEatenListViewModel> { parametersOf(key.foodId) },
) {
    val state = viewModel.collectState()

    ScreenScaffold(
        modifier = modifier,
        topBar = {
            ScreenTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(Res.string.food_eaten))
                        Text(
                            text = viewModel.food.name,
                            style = AppTheme.typography.bodySmall,
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            TooltipFloatingActionButton(
                painter = painterResource(Res.drawable.ic_add),
                contentDescription = stringResource(Res.string.entry_new_description),
                onClick = { viewModel.dispatchIntent(FoodEatenListIntent.CreateEntry) },
            )
        },
    ) {
        FoodEatenList(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}