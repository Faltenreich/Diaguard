package com.faltenreich.diaguard.main

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.faltenreich.diaguard.backup.read.ReadBackupFormScreen
import com.faltenreich.diaguard.backup.write.WriteBackupFormScreen
import com.faltenreich.diaguard.dashboard.DashboardScreen
import com.faltenreich.diaguard.data.navigation.NavigationEvent
import com.faltenreich.diaguard.data.navigation.NavigationEventBus
import com.faltenreich.diaguard.data.navigation.NavigationTarget.Dashboard
import com.faltenreich.diaguard.data.navigation.NavigationTarget.EntryForm
import com.faltenreich.diaguard.data.navigation.NavigationTarget.EntrySearch
import com.faltenreich.diaguard.data.navigation.NavigationTarget.ExportForm
import com.faltenreich.diaguard.data.navigation.NavigationTarget.ExportHistory
import com.faltenreich.diaguard.data.navigation.NavigationTarget.FoodEatenList
import com.faltenreich.diaguard.data.navigation.NavigationTarget.FoodForm
import com.faltenreich.diaguard.data.navigation.NavigationTarget.FoodPreferenceList
import com.faltenreich.diaguard.data.navigation.NavigationTarget.FoodSearch
import com.faltenreich.diaguard.data.navigation.NavigationTarget.LicenseList
import com.faltenreich.diaguard.data.navigation.NavigationTarget.Log
import com.faltenreich.diaguard.data.navigation.NavigationTarget.MeasurementCategoryForm
import com.faltenreich.diaguard.data.navigation.NavigationTarget.MeasurementCategoryList
import com.faltenreich.diaguard.data.navigation.NavigationTarget.MeasurementPropertyForm
import com.faltenreich.diaguard.data.navigation.NavigationTarget.MeasurementUnitList
import com.faltenreich.diaguard.data.navigation.NavigationTarget.OverviewPreferenceList
import com.faltenreich.diaguard.data.navigation.NavigationTarget.ReadBackupForm
import com.faltenreich.diaguard.data.navigation.NavigationTarget.Statistic
import com.faltenreich.diaguard.data.navigation.NavigationTarget.TagDetail
import com.faltenreich.diaguard.data.navigation.NavigationTarget.TagList
import com.faltenreich.diaguard.data.navigation.NavigationTarget.Timeline
import com.faltenreich.diaguard.data.navigation.NavigationTarget.WriteBackupForm
import com.faltenreich.diaguard.data.navigation.rememberNavigation
import com.faltenreich.diaguard.entry.form.EntryFormScreen
import com.faltenreich.diaguard.entry.search.EntrySearchScreen
import com.faltenreich.diaguard.export.form.ExportFormScreen
import com.faltenreich.diaguard.export.history.ExportHistoryScreen
import com.faltenreich.diaguard.food.eaten.list.FoodEatenListScreen
import com.faltenreich.diaguard.food.form.FoodFormScreen
import com.faltenreich.diaguard.food.search.FoodSearchScreen
import com.faltenreich.diaguard.injection.LocalSharedViewModelStoreOwner
import com.faltenreich.diaguard.injection.inject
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
import com.faltenreich.diaguard.view.animation.LocalSharedTransitionScope

@Composable
fun MainView(
    shortcut: Shortcut?,
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel(),
    navigationEventBus: NavigationEventBus = inject(),
) {
    val state = viewModel.collectState() ?: return

    // Avoid recomposing Scaffold on changing preference
    val startScreen = remember { state.startScreen }
    val navigation = rememberNavigation(startScreen)

    LaunchedEffect(Unit) {
        navigationEventBus.events.collect { event ->
            with(event) {
                when (this) {
                    is NavigationEvent.NavigateTo -> navigation.add(target, clearHistory)
                    is NavigationEvent.NavigateBack -> navigation.removeLastOrNull()
                }
            }
        }
    }

    LaunchedEffect(shortcut) {
        when (shortcut) {
            Shortcut.CREATE_ENTRY -> navigation.add(EntryForm(), clearHistory = true)
            null -> Unit
        }
    }

    SharedTransitionLayout {
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
            CompositionLocalProvider(LocalSharedViewModelStoreOwner provides rememberViewModelStoreOwner()) {
                with(navigation) {
                    // TODO: Tone down transition, e.g. bars of same color fade into each other
                    NavDisplay(
                        backStack = navigation,
                        modifier = modifier,
                        entryDecorators = listOf(
                            rememberSaveableStateHolderNavEntryDecorator(),
                            rememberViewModelStoreNavEntryDecorator(),
                        ),
                        entryProvider = entryProvider {
                            entry<Dashboard> { DashboardScreen() }
                            entry<Timeline> { TimelineScreen() }
                            entry<Log> { LogScreen() }

                            entry<EntryForm> { EntryFormScreen(it) }
                            entry<EntrySearch> { EntrySearchScreen(it) }

                            entry<FoodForm> { FoodFormScreen(it) }
                            entry<FoodSearch> { FoodSearchScreen(it) }
                            entry<FoodEatenList> { FoodEatenListScreen(it) }
                            entry<FoodPreferenceList> { FoodPreferenceListScreen() }

                            entry<Statistic> { StatisticScreen() }

                            entry<ExportForm> { ExportFormScreen() }
                            entry<ExportHistory> { ExportHistoryScreen() }

                            entry<OverviewPreferenceList> { OverviewPreferenceListScreen() }
                            entry<WriteBackupForm> { WriteBackupFormScreen() }
                            entry<ReadBackupForm> { ReadBackupFormScreen() }
                            entry<MeasurementCategoryList> { MeasurementCategoryListScreen() }
                            entry<MeasurementCategoryForm> { MeasurementCategoryFormScreen(it) }
                            entry<MeasurementPropertyForm> { MeasurementPropertyFormScreen(it) }
                            entry<MeasurementUnitList> { MeasurementUnitListScreen(it) }
                            entry<TagList> { TagListScreen() }
                            entry<TagDetail> { TagDetailScreen(it) }
                            entry<LicenseList> { LicenseListScreen() }
                        }
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    MainView(shortcut = null)
}