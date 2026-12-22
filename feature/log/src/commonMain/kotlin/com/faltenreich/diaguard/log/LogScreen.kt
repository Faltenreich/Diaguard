package com.faltenreich.diaguard.log

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.date_picker_open
import com.faltenreich.diaguard.resource.entry_new_description
import com.faltenreich.diaguard.resource.ic_add
import com.faltenreich.diaguard.resource.ic_date
import com.faltenreich.diaguard.resource.ic_search
import com.faltenreich.diaguard.resource.search_open
import com.faltenreich.diaguard.view.bar.BottomAppBarItem
import com.faltenreich.diaguard.view.button.TooltipFloatingActionButton
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
context(navigation: Navigation)
fun LogScreen(
    modifier: Modifier = Modifier,
    viewModel: LogViewModel = viewModel<LogViewModel>(),
) {
    val state = viewModel.collectState()

    ScreenScaffold(
        modifier = modifier,
        topBar = { ScreenTopAppBar(title = state?.monthLocalized ?: "") },
        bottomAppBarActions = {
            BottomAppBarItem(
                painter = painterResource(Res.drawable.ic_search),
                contentDescription = stringResource(Res.string.search_open),
                onClick = { viewModel.dispatchIntent(LogIntent.OpenEntrySearch()) },
            )
            BottomAppBarItem(
                painter = painterResource(Res.drawable.ic_date),
                contentDescription = stringResource(Res.string.date_picker_open),
                onClick = { viewModel.dispatchIntent(LogIntent.OpenDatePickerDialog) },
            )
        },
        floatingActionButton = {
            TooltipFloatingActionButton(
                painter = painterResource(Res.drawable.ic_add),
                contentDescription = stringResource(Res.string.entry_new_description),
                onClick = { viewModel.dispatchIntent(LogIntent.CreateEntry()) },
            )
        },
    ) {
        Log(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}