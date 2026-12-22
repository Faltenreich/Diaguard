package com.faltenreich.diaguard.backup.write

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.backup_write
import org.jetbrains.compose.resources.stringResource

@Composable
context(navigation: Navigation)
fun WriteBackupFormScreen(
    modifier: Modifier = Modifier,
) {
    val viewModel = viewModel<WriteBackupFormViewModel>()
    val state = viewModel.collectState()

    ScreenScaffold(
        modifier = modifier,
        topBar = { ScreenTopAppBar(title = stringResource(Res.string.backup_write)) },
    ) {
        WriteBackupForm(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}