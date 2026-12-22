package com.faltenreich.diaguard.food.form

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.food
import com.faltenreich.diaguard.resource.food_delete
import com.faltenreich.diaguard.resource.food_eaten
import com.faltenreich.diaguard.resource.ic_check
import com.faltenreich.diaguard.resource.ic_delete
import com.faltenreich.diaguard.resource.ic_history
import com.faltenreich.diaguard.resource.save
import com.faltenreich.diaguard.view.bar.BottomAppBarItem
import com.faltenreich.diaguard.view.button.TooltipFloatingActionButton
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.core.parameter.parametersOf

@Composable
context(navigation: Navigation)
fun FoodFormScreen(
    key: NavigationTarget.FoodForm,
    modifier: Modifier = Modifier,
    viewModel: FoodFormViewModel = viewModel<FoodFormViewModel> {
        parametersOf(key.foodId.takeIf { it >= 0 })
    },
) {
    val state = viewModel.collectState()

    ScreenScaffold(
        modifier = modifier,
        topBar = { ScreenTopAppBar(title = stringResource(Res.string.food)) },
        bottomAppBarActions = {
            BottomAppBarItem(
                painter = painterResource(Res.drawable.ic_delete),
                contentDescription = stringResource(Res.string.food_delete),
                onClick = { viewModel.dispatchIntent(FoodFormIntent.Delete(needsConfirmation = true)) },
            )
            val food = viewModel.collectState()?.food
            if (food != null) {
                BottomAppBarItem(
                    painter = painterResource(Res.drawable.ic_history),
                    contentDescription = stringResource(Res.string.food_eaten),
                    onClick = { viewModel.dispatchIntent(FoodFormIntent.OpenFoodEaten(food)) },
                )
            }
        },
        floatingActionButton = {
            TooltipFloatingActionButton(
                painter = painterResource(Res.drawable.ic_check),
                contentDescription = stringResource(Res.string.save),
                onClick = { viewModel.dispatchIntent(FoodFormIntent.Submit) },
            )
        },
    ) {
        FoodForm(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}