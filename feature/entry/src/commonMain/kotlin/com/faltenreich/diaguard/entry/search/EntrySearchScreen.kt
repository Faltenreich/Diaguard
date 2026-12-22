package com.faltenreich.diaguard.entry.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.entry_search
import org.jetbrains.compose.resources.stringResource
import org.koin.core.parameter.parametersOf

@Composable
context(navigation: Navigation)
fun EntrySearchScreen(
    key: NavigationTarget.EntrySearch,
    modifier: Modifier = Modifier,
    viewModel: EntrySearchViewModel = viewModel<EntrySearchViewModel>(
        parameters = { parametersOf(key.query) },
    ),
) {
    val state = viewModel.collectState()
    var query by remember(state) { mutableStateOf(state?.query ?: key.query) }

    ScreenScaffold(
        modifier = modifier,
        topBar = { ScreenTopAppBar(title = stringResource(Res.string.entry_search)) },
        bottomAppBarActions = {
            EntrySearchField(
                query = query,
                onQueryChange = { input ->
                    query = input
                    viewModel.dispatchIntent(EntrySearchIntent.SetQuery(input))
                },
            )
        },
    ) {
        EntrySearch(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}