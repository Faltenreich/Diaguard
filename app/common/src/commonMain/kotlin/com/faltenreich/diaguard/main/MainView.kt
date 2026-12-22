package com.faltenreich.diaguard.main

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.faltenreich.diaguard.backup.read.ReadBackupFormScreen
import com.faltenreich.diaguard.backup.write.WriteBackupFormScreen
import com.faltenreich.diaguard.dashboard.DashboardScreen
import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.data.navigation.rememberNavigation
import com.faltenreich.diaguard.data.preference.color.isDark
import com.faltenreich.diaguard.entry.form.EntryFormScreen
import com.faltenreich.diaguard.entry.search.EntrySearchScreen
import com.faltenreich.diaguard.export.form.ExportFormScreen
import com.faltenreich.diaguard.export.history.ExportHistoryScreen
import com.faltenreich.diaguard.food.eaten.list.FoodEatenListScreen
import com.faltenreich.diaguard.food.form.FoodFormScreen
import com.faltenreich.diaguard.food.search.FoodSearchScreen
import com.faltenreich.diaguard.injection.LocalSharedViewModelStoreOwner
import com.faltenreich.diaguard.injection.rememberViewModelStoreOwner
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.log.LogScreen
import com.faltenreich.diaguard.measurement.category.form.MeasurementCategoryFormScreen
import com.faltenreich.diaguard.measurement.category.list.MeasurementCategoryListScreen
import com.faltenreich.diaguard.measurement.property.form.MeasurementPropertyFormScreen
import com.faltenreich.diaguard.measurement.unit.list.MeasurementUnitListScreen
import com.faltenreich.diaguard.preference.food.FoodPreferenceListScreen
import com.faltenreich.diaguard.preference.license.LicenseListScreen
import com.faltenreich.diaguard.preference.overview.OverviewPreferenceListScreen
import com.faltenreich.diaguard.statistic.StatisticScreen
import com.faltenreich.diaguard.system.notification.Shortcut
import com.faltenreich.diaguard.tag.detail.TagDetailScreen
import com.faltenreich.diaguard.tag.list.TagListScreen
import com.faltenreich.diaguard.timeline.TimelineScreen
import com.faltenreich.diaguard.view.bar.SnackbarDuration
import kotlinx.coroutines.launch

@Composable
fun MainView(
    shortcut: Shortcut?,
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel(),
) {
    val state = viewModel.collectState() ?: return
    val scope = rememberCoroutineScope()

    // Avoid recomposing Scaffold on changing preference
    val startScreen = remember { state.startScreen }
    val navigation = rememberNavigation(startScreen)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.collectEvents { event ->
            with(event) {
                when (this) {
                    is MainEvent.NavigateTo -> navigation.add(screen, clearHistory)
                    is MainEvent.NavigateBack -> navigation.removeLastOrNull()
                    is MainEvent.ShowSnackbar -> scope.launch {
                        snackbarHostState.showSnackbar(
                            message = message,
                            actionLabel = actionLabel,
                            withDismissAction = withDismissAction,
                            duration = when (duration) {
                                SnackbarDuration.SHORT -> androidx.compose.material3.SnackbarDuration.Short
                                SnackbarDuration.LONG -> androidx.compose.material3.SnackbarDuration.Long
                                SnackbarDuration.INDEFINITE -> androidx.compose.material3.SnackbarDuration.Indefinite
                            }
                        )
                    }
                }
            }
        }
    }

    val isDarkMode = state.colorScheme.isDark()
    /* TODO
    LaunchedEffect(state.topAppBarStyle) {
        val isAppearanceLightStatusBars =
            state.topAppBarStyle is TopAppBarStyle.Hidden && !isDarkMode
        viewModel.dispatchIntent(MainIntent.TintStatusBars(isAppearanceLightStatusBars))
    }
    */

    val viewModelStoreOwner = rememberViewModelStoreOwner()

    LaunchedEffect(shortcut) {
        when (shortcut) {
            Shortcut.CREATE_ENTRY -> viewModel.dispatchIntent(
                MainIntent.NavigateTo(
                    target = NavigationTarget.EntryForm(),
                    popHistory = true,
                ),
            )

            null -> Unit
        }
    }

    CompositionLocalProvider(LocalSharedViewModelStoreOwner provides viewModelStoreOwner) {
        with(navigation) {
            NavDisplay(
                backStack = navigation,
                modifier = modifier,
                entryProvider = entryProvider {
                    entry<NavigationTarget.Dashboard> { DashboardScreen() }
                    entry<NavigationTarget.Timeline> { TimelineScreen() }
                    entry<NavigationTarget.Log> { LogScreen() }

                    entry<NavigationTarget.EntryForm> { EntryFormScreen(it) }
                    entry<NavigationTarget.EntrySearch> { EntrySearchScreen(it) }
                    entry<NavigationTarget.FoodForm> { FoodFormScreen(it) }
                    entry<NavigationTarget.FoodSearch> { FoodSearchScreen(it) }
                    entry<NavigationTarget.FoodEatenList> { FoodEatenListScreen(it) }
                    entry<NavigationTarget.FoodPreferenceList> { FoodPreferenceListScreen() }
                    entry<NavigationTarget.Statistic> { StatisticScreen() }
                    entry<NavigationTarget.ExportForm> { ExportFormScreen() }
                    entry<NavigationTarget.ExportHistory> { ExportHistoryScreen() }

                    entry<NavigationTarget.OverviewPreferenceList> { OverviewPreferenceListScreen() }
                    entry<NavigationTarget.WriteBackupForm> { WriteBackupFormScreen() }
                    entry<NavigationTarget.ReadBackupForm> { ReadBackupFormScreen() }
                    entry<NavigationTarget.MeasurementCategoryList> { MeasurementCategoryListScreen() }
                    entry<NavigationTarget.MeasurementCategoryForm> {
                        MeasurementCategoryFormScreen(it)
                    }
                    entry<NavigationTarget.MeasurementPropertyForm> {
                        MeasurementPropertyFormScreen(it)
                    }
                    entry<NavigationTarget.MeasurementUnitList> {
                        MeasurementUnitListScreen(it)
                    }
                    entry<NavigationTarget.TagList> { TagListScreen() }
                    entry<NavigationTarget.TagDetail> { TagDetailScreen(it) }
                    entry<NavigationTarget.LicenseList> { LicenseListScreen() }
                }
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    MainView(shortcut = null)
}