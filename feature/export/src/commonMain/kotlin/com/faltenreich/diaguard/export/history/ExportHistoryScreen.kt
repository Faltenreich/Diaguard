package com.faltenreich.diaguard.export.history

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.export_history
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
        topBar = { ScreenTopAppBar(title = stringResource(Res.string.export_history)) },
    ) {
        ExportHistory(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}