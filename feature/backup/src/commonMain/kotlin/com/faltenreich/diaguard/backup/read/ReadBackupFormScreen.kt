package com.faltenreich.diaguard.backup.read

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.backup_read
import org.jetbrains.compose.resources.stringResource

@Composable
context(navigation: Navigation)
fun ReadBackupFormScreen(
    modifier: Modifier = Modifier,
) {
    val viewModel = viewModel<ReadBackupFormViewModel>()
    val state = viewModel.collectState()

    ScreenScaffold(
        modifier = modifier,
        topBar = { ScreenTopAppBar(title = stringResource(Res.string.backup_read)) },
    ) {
        ReadBackupForm(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}