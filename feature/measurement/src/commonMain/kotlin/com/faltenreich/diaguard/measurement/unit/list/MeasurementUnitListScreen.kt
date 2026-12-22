package com.faltenreich.diaguard.measurement.unit.list

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.injection.sharedViewModel
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.ic_add
import com.faltenreich.diaguard.resource.measurement_unit_new
import com.faltenreich.diaguard.resource.measurement_units
import com.faltenreich.diaguard.view.button.TooltipFloatingActionButton
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.core.parameter.parametersOf

@Composable
context(navigation: Navigation)
fun MeasurementUnitListScreen(
    key: NavigationTarget.MeasurementUnitList,
    modifier: Modifier = Modifier,
) {
    val viewModel = viewModel<MeasurementUnitListViewModel>(
        parameters = {
            parametersOf(MeasurementUnitListMode.entries.first { it.ordinal == key.mode.ordinal })
        },
    )
    val selectionViewModel = sharedViewModel<MeasurementUnitSelectionViewModel>()
    val state = viewModel.collectState()

    ScreenScaffold(
        modifier = modifier,
        topBar = { ScreenTopAppBar(title = stringResource(Res.string.measurement_units)) },
        floatingActionButton = {
            TooltipFloatingActionButton(
                painter = painterResource(Res.drawable.ic_add),
                contentDescription = stringResource(Res.string.measurement_unit_new),
                onClick = { viewModel.dispatchIntent(MeasurementUnitListIntent.OpenFormDialog()) },
            )
        },
    ) {
        MeasurementUnitList(
            state = state,
            onIntent = viewModel::dispatchIntent,
            onSelect = { unit ->
                when (viewModel.mode) {
                    MeasurementUnitListMode.STROLL -> {
                        viewModel.dispatchIntent(MeasurementUnitListIntent.OpenFormDialog(unit))
                    }

                    MeasurementUnitListMode.FIND -> {
                        selectionViewModel.postEvent(MeasurementUnitSelectionEvent.Select(unit))
                        viewModel.dispatchIntent(MeasurementUnitListIntent.Close)
                    }
                }
            }
        )
    }
}