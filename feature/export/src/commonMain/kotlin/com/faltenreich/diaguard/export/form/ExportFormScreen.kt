package com.faltenreich.diaguard.export.form

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.export
import com.faltenreich.diaguard.resource.export_history_open
import com.faltenreich.diaguard.resource.ic_check
import com.faltenreich.diaguard.resource.ic_history
import com.faltenreich.diaguard.view.bar.BottomAppBarItem
import com.faltenreich.diaguard.view.button.TooltipFloatingActionButton
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
context(navigation: Navigation)
fun ExportFormScreen(
    modifier: Modifier = Modifier,
) {
    val viewModel = viewModel<ExportFormViewModel>()
    val state = viewModel.collectState()

    ScreenScaffold(
        modifier = modifier,
        topBar = { ScreenTopAppBar(title = stringResource(Res.string.export)) },
        bottomAppBarActions = {
            BottomAppBarItem(
                painter = painterResource(Res.drawable.ic_history),
                contentDescription = stringResource(Res.string.export_history_open),
                onClick = { viewModel.dispatchIntent(ExportFormIntent.OpenHistory) },
            )
        },
        floatingActionButton = {
            TooltipFloatingActionButton(
                painter = painterResource(Res.drawable.ic_check),
                contentDescription = stringResource(Res.string.export),
                onClick = { viewModel.submit() },
            )
        },
    ) {
        ExportForm(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}