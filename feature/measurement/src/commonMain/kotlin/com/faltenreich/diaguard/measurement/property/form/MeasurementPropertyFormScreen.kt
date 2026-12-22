package com.faltenreich.diaguard.measurement.property.form

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.injection.sharedViewModel
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.measurement.unit.list.MeasurementUnitSelectionEvent
import com.faltenreich.diaguard.measurement.unit.list.MeasurementUnitSelectionViewModel
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.ic_check
import com.faltenreich.diaguard.resource.ic_delete
import com.faltenreich.diaguard.resource.measurement_property
import com.faltenreich.diaguard.resource.measurement_property_delete
import com.faltenreich.diaguard.resource.save
import com.faltenreich.diaguard.view.bar.BottomAppBarItem
import com.faltenreich.diaguard.view.button.TooltipFloatingActionButton
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.core.parameter.parametersOf

@Composable
context(navigation: Navigation)
fun MeasurementPropertyFormScreen(
    key: NavigationTarget.MeasurementPropertyForm,
    modifier: Modifier = Modifier,
) {
    val viewModel = viewModel<MeasurementPropertyFormViewModel> {
        parametersOf(key.categoryId, key.propertyId)
    }
    val unitSelectionViewModel = sharedViewModel<MeasurementUnitSelectionViewModel>()
    val state = viewModel.collectState()

    ScreenScaffold(
        modifier = modifier,
        topBar = { ScreenTopAppBar(title = stringResource(Res.string.measurement_property)) },
        bottomAppBarActions = {
            BottomAppBarItem(
                painter = painterResource(Res.drawable.ic_delete),
                contentDescription = stringResource(Res.string.measurement_property_delete),
                onClick = {
                    viewModel.dispatchIntent(
                        MeasurementPropertyFormIntent.Delete(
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
                onClick = { viewModel.dispatchIntent(MeasurementPropertyFormIntent.Submit) },
            )
        },
    ) {
        LaunchedEffect(Unit) {
            unitSelectionViewModel.collectEvents { event ->
                when (event) {
                    is MeasurementUnitSelectionEvent.Select ->
                        viewModel.dispatchIntent(MeasurementPropertyFormIntent.SelectUnit(event.unit))
                }
            }
        }
        MeasurementPropertyForm(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}