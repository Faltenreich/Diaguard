package com.faltenreich.diaguard.navigation.menu

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavKey
import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.data.preview.PreviewScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.dashboard
import com.faltenreich.diaguard.resource.export
import com.faltenreich.diaguard.resource.food
import com.faltenreich.diaguard.resource.ic_dashboard
import com.faltenreich.diaguard.resource.ic_log
import com.faltenreich.diaguard.resource.ic_timeline
import com.faltenreich.diaguard.resource.log
import com.faltenreich.diaguard.resource.preferences
import com.faltenreich.diaguard.resource.statistic
import com.faltenreich.diaguard.resource.timeline
import com.faltenreich.diaguard.view.divider.Divider
import com.faltenreich.diaguard.view.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun MainMenu(
    currentDestination: NavKey?,
    onItemClick: (target: NavigationTarget, clearHistory: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
    ) {
        MainMenuItem(
            label = stringResource(Res.string.dashboard),
            icon = painterResource(Res.drawable.ic_dashboard),
            isSelected = currentDestination is NavigationTarget.Dashboard,
            onClick = { onItemClick(NavigationTarget.Dashboard, true) },
        )
        MainMenuItem(
            label = stringResource(Res.string.timeline),
            icon = painterResource(Res.drawable.ic_timeline),
            isSelected = currentDestination is NavigationTarget.Timeline,
            onClick = { onItemClick(NavigationTarget.Timeline, true) },
        )
        MainMenuItem(
            label = stringResource(Res.string.log),
            icon = painterResource(Res.drawable.ic_log),
            isSelected = currentDestination is NavigationTarget.Log,
            onClick = { onItemClick(NavigationTarget.Log, true) },
        )

        Divider(modifier = Modifier.padding(vertical = AppTheme.dimensions.padding.P_2))

        MainMenuItem(
            label = stringResource(Res.string.food),
            icon = null,
            isSelected = currentDestination is NavigationTarget.FoodSearch,
            onClick = {
                onItemClick(
                    NavigationTarget.FoodSearch(
                        mode = NavigationTarget.FoodSearch.Mode.STROLL
                    ), false
                )
            },
        )
        MainMenuItem(
            label = stringResource(Res.string.statistic),
            icon = null,
            isSelected = currentDestination is NavigationTarget.Statistic,
            onClick = { onItemClick(NavigationTarget.Statistic, false) },
        )
        MainMenuItem(
            label = stringResource(Res.string.export),
            icon = null,
            isSelected = currentDestination is NavigationTarget.ExportForm,
            onClick = { onItemClick(NavigationTarget.ExportForm, false) },
        )
        MainMenuItem(
            label = stringResource(Res.string.preferences),
            icon = null,
            isSelected = currentDestination is NavigationTarget.OverviewPreferenceList,
            onClick = { onItemClick(NavigationTarget.OverviewPreferenceList, false) },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun Preview() = PreviewScaffold {
    MainMenu(
        currentDestination = null,
        onItemClick = { _, _ -> },
    )
}