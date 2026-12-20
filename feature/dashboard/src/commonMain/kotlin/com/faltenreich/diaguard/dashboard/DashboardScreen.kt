package com.faltenreich.diaguard.dashboard

import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.app_name
import com.faltenreich.diaguard.resource.entry_new_description
import com.faltenreich.diaguard.resource.ic_add
import com.faltenreich.diaguard.resource.ic_search
import com.faltenreich.diaguard.resource.search_open
import com.faltenreich.diaguard.view.bar.BottomAppBar
import com.faltenreich.diaguard.view.bar.BottomAppBarItem
import com.faltenreich.diaguard.view.bar.BottomAppBarStyle
import com.faltenreich.diaguard.view.bar.TopAppBar
import com.faltenreich.diaguard.view.bar.TopAppBarStyle
import com.faltenreich.diaguard.view.button.TooltipFloatingActionButton
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = viewModel<DashboardViewModel>(),
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                style = TopAppBarStyle.CenterAligned {
                    Text(stringResource(Res.string.app_name))
                },
                navigationIcon = {},
            )
        },
        bottomBar = {
            BottomAppBar(
                style = BottomAppBarStyle.Visible(
                    actions = {
                        BottomAppBarItem(
                            painter = painterResource(Res.drawable.ic_search),
                            contentDescription = stringResource(Res.string.search_open),
                            onClick = { viewModel.dispatchIntent(DashboardIntent.SearchEntries) },
                        )
                    },
                    floatingActionButton = {
                        TooltipFloatingActionButton(
                            painter = painterResource(Res.drawable.ic_add),
                            contentDescription = stringResource(Res.string.entry_new_description),
                            onClick = { viewModel.dispatchIntent(DashboardIntent.CreateEntry) },
                        )
                    },
                ),
                onMenuClick = {
                    TODO()
                },
            )
        },
    ) {
        Dashboard(
            state = viewModel.collectState(),
            onIntent = viewModel::dispatchIntent,
        )
    }
}