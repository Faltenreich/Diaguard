package com.faltenreich.diaguard.preference.license

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.licenses
import com.faltenreich.diaguard.view.bar.TextTopAppBar
import org.jetbrains.compose.resources.stringResource

@Composable
context(navigation: Navigation)
fun LicenseListScreen(
    modifier: Modifier = Modifier,
) {
    val viewModel = viewModel<LicenseListViewModel>()

    ScreenScaffold(
        modifier = modifier,
        topBar = { TextTopAppBar(text = stringResource(Res.string.licenses)) },
    ) {
        LicenseList(onIntent = viewModel::dispatchIntent)
    }
}