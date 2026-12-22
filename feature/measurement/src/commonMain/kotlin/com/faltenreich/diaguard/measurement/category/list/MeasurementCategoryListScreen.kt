package com.faltenreich.diaguard.measurement.category.list

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.ic_add
import com.faltenreich.diaguard.resource.measurement_categories
import com.faltenreich.diaguard.resource.measurement_category_new
import com.faltenreich.diaguard.view.button.TooltipFloatingActionButton
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
context(navigation: Navigation)
fun MeasurementCategoryListScreen(
    modifier: Modifier = Modifier,
) {
    val viewModel = viewModel<MeasurementCategoryListViewModel>()
    val state = viewModel.collectState()

    ScreenScaffold(
        modifier = modifier,
        topBar = { ScreenTopAppBar(title = stringResource(Res.string.measurement_categories)) },
        floatingActionButton = {
            TooltipFloatingActionButton(
                painter = painterResource(Res.drawable.ic_add),
                contentDescription = stringResource(Res.string.measurement_category_new),
                onClick = { viewModel.dispatchIntent(MeasurementCategoryListIntent.OpenFormDialog) },
            )
        },
    ) {
        MeasurementCategoryList(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}