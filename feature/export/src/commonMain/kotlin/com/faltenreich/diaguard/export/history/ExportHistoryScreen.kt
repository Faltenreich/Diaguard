package com.faltenreich.diaguard.export.history

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.export_history
import com.faltenreich.diaguard.view.bar.TextTopAppBar
import org.jetbrains.compose.resources.stringResource

@Composable
context(navigation: Navigation)
fun ExportHistoryScreen(
    modifier: Modifier = Modifier,
) {
    val viewModel = viewModel<ExportHistoryViewModel>()
    val state = viewModel.collectState()

    ScreenScaffold(
        modifier = modifier,
        topBar = { TextTopAppBar(text = stringResource(Res.string.export_history)) },
    ) {
        ExportHistory(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}