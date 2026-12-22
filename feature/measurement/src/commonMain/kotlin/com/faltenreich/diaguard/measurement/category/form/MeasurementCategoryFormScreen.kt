package com.faltenreich.diaguard.measurement.category.form

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.localization.Localization
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.error_unknown
import com.faltenreich.diaguard.resource.ic_check
import com.faltenreich.diaguard.resource.ic_delete
import com.faltenreich.diaguard.resource.measurement_category
import com.faltenreich.diaguard.resource.measurement_category_delete
import com.faltenreich.diaguard.resource.save
import com.faltenreich.diaguard.view.bar.BottomAppBarItem
import com.faltenreich.diaguard.view.button.TooltipFloatingActionButton
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.core.parameter.parametersOf

@Composable
context(navigation: Navigation)
fun MeasurementCategoryFormScreen(
    key: NavigationTarget.MeasurementCategoryForm,
    modifier: Modifier = Modifier,
    viewModel: MeasurementCategoryFormViewModel = viewModel<MeasurementCategoryFormViewModel> {
        parametersOf(key.categoryId)
    }
) {
    val state = viewModel.collectState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val localization = Localization.current

    LaunchedEffect(Unit) {
        viewModel.collectEvents { event ->
            when (event) {
                is MeasurementCategoryFormEvent.ShowError -> scope.launch {
                    snackbarHostState.showSnackbar(localization.getString(Res.string.error_unknown))
                }
            }
        }
    }

    ScreenScaffold(
        modifier = modifier,
        topBar = { ScreenTopAppBar(title = stringResource(Res.string.measurement_category)) },
        bottomAppBarActions = {
            BottomAppBarItem(
                painter = painterResource(Res.drawable.ic_delete),
                contentDescription = stringResource(Res.string.measurement_category_delete),
                onClick = {
                    viewModel.dispatchIntent(
                        MeasurementCategoryFormIntent.Delete(
                            needsConfirmation = true
                        )
                    )
                },
            )
        },
        floatingActionButton = {
            TooltipFloatingActionButton(
                painter = painterResource(Res.drawable.ic_check),
                contentDescription = stringResource(Res.string.save),
                onClick = { viewModel.dispatchIntent(MeasurementCategoryFormIntent.Store) },
            )
        },
        snackbarHostState = snackbarHostState,
    ) {
        MeasurementCategoryForm(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}