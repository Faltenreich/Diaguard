package com.faltenreich.diaguard.entry.form

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.food.search.FoodSelectionEvent
import com.faltenreich.diaguard.food.search.FoodSelectionViewModel
import com.faltenreich.diaguard.injection.sharedViewModel
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.entry
import com.faltenreich.diaguard.resource.entry_delete
import com.faltenreich.diaguard.resource.ic_check
import com.faltenreich.diaguard.resource.ic_clear
import com.faltenreich.diaguard.resource.ic_delete
import com.faltenreich.diaguard.resource.save
import com.faltenreich.diaguard.view.bar.BottomAppBarItem
import com.faltenreich.diaguard.view.button.TooltipFloatingActionButton
import com.faltenreich.diaguard.view.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.core.parameter.parametersOf

@Composable
context(navigation: Navigation)
fun EntryFormScreen(
    key: NavigationTarget.EntryForm,
    modifier: Modifier = Modifier,
    viewModel: EntryFormViewModel = viewModel<EntryFormViewModel>(
        parameters = {
            parametersOf(
                key.entryId.takeIf { it >= 0 },
                key.dateTime?.isoString,
                key.foodId.takeIf { it >= 0 })
        },
    ),
    foodSelectionViewModel: FoodSelectionViewModel = sharedViewModel<FoodSelectionViewModel>(),
) {
    val state = viewModel.collectState()
    val hasError = viewModel.collectState()?.hasError == true

    LaunchedEffect(Unit) {
        foodSelectionViewModel.collectEvents { event ->
            when (event) {
                is FoodSelectionEvent.Select ->
                    viewModel.dispatchIntent(EntryFormIntent.AddFood(event.food))
            }
        }
    }

    ScreenScaffold(
        modifier = modifier,
        topBar = { ScreenTopAppBar(title = stringResource(Res.string.entry)) },
        bottomAppBarActions = {
            BottomAppBarItem(
                painter = painterResource(Res.drawable.ic_delete),
                contentDescription = stringResource(Res.string.entry_delete),
                onClick = { viewModel.dispatchIntent(EntryFormIntent.Delete(needsConfirmation = true)) },
            )
        },
        floatingActionButton = {
            TooltipFloatingActionButton(
                painter = painterResource(
                    if (hasError) Res.drawable.ic_clear
                    else Res.drawable.ic_check
                ),
                contentDescription = stringResource(Res.string.save),
                onClick = { viewModel.dispatchIntent(EntryFormIntent.Submit) },
                containerColor =
                    if (hasError) AppTheme.colors.scheme.errorContainer
                    else AppTheme.colors.scheme.onPrimary,
                contentColor =
                    if (hasError) AppTheme.colors.scheme.onErrorContainer
                    else AppTheme.colors.scheme.primary,
            )
        },
    ) {
        EntryForm(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}