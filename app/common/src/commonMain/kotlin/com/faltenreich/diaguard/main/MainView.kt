package com.faltenreich.diaguard.main

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.compose.serialization.serializers.SnapshotStateListSerializer
import com.faltenreich.diaguard.backup.read.ReadBackupFormScreen
import com.faltenreich.diaguard.backup.write.WriteBackupFormScreen
import com.faltenreich.diaguard.dashboard.DashboardScreen
import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.data.preference.color.isDark
import com.faltenreich.diaguard.entry.form.EntryFormScreen
import com.faltenreich.diaguard.entry.search.EntrySearchScreen
import com.faltenreich.diaguard.export.form.ExportFormScreen
import com.faltenreich.diaguard.export.history.ExportHistoryScreen
import com.faltenreich.diaguard.food.eaten.list.FoodEatenListScreen
import com.faltenreich.diaguard.food.form.FoodFormScreen
import com.faltenreich.diaguard.food.search.FoodSearchMode
import com.faltenreich.diaguard.food.search.FoodSearchScreen
import com.faltenreich.diaguard.injection.LocalSharedViewModelStoreOwner
import com.faltenreich.diaguard.injection.rememberViewModelStoreOwner
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.log.LogScreen
import com.faltenreich.diaguard.main.menu.MainMenu
import com.faltenreich.diaguard.measurement.category.form.MeasurementCategoryFormScreen
import com.faltenreich.diaguard.measurement.category.list.MeasurementCategoryListScreen
import com.faltenreich.diaguard.measurement.property.form.MeasurementPropertyFormScreen
import com.faltenreich.diaguard.measurement.unit.list.MeasurementUnitListMode
import com.faltenreich.diaguard.measurement.unit.list.MeasurementUnitListScreen
import com.faltenreich.diaguard.preference.food.FoodPreferenceListScreen
import com.faltenreich.diaguard.preference.license.LicenseListScreen
import com.faltenreich.diaguard.preference.overview.OverviewPreferenceListScreen
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.ic_arrow_back
import com.faltenreich.diaguard.resource.navigate_back
import com.faltenreich.diaguard.statistic.StatisticScreen
import com.faltenreich.diaguard.system.notification.Shortcut
import com.faltenreich.diaguard.tag.detail.TagDetailScreen
import com.faltenreich.diaguard.tag.list.TagListScreen
import com.faltenreich.diaguard.timeline.TimelineScreen
import com.faltenreich.diaguard.view.bar.BottomAppBar
import com.faltenreich.diaguard.view.bar.SnackbarDuration
import com.faltenreich.diaguard.view.bar.TopAppBar
import com.faltenreich.diaguard.view.bar.TopAppBarSceneDecoratorStrategy
import com.faltenreich.diaguard.view.bar.TopAppBarStyle
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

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

    val backStack = rememberSerializable(serializer = SnapshotStateListSerializer()) {
        mutableStateListOf(startScreen)
    }
    val snackbarHostState = remember { SnackbarHostState() }
    var showMenu by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.collectEvents { event ->
            with(event) {
                when (this) {
                    is MainEvent.NavigateTo -> {
                        backStack.add(screen)
                        if (clearHistory) {
                            // TODO: popUpTo((navController.graph.id))
                        }
                    }

                    is MainEvent.NavigateBack -> backStack.removeLastOrNull()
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
    LaunchedEffect(state.topAppBarStyle) {
        val isAppearanceLightStatusBars =
            state.topAppBarStyle is TopAppBarStyle.Hidden && !isDarkMode
        viewModel.dispatchIntent(MainIntent.TintStatusBars(isAppearanceLightStatusBars))
    }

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
        Scaffold(
            modifier = modifier,
            topBar = {
                TopAppBar(
                    style = state.topAppBarStyle,
                    navigationIcon = {
                        if (backStack.size > 1) {
                            IconButton(onClick = { viewModel.dispatchIntent(MainIntent.NavigateBack) }) {
                                Icon(
                                    painter = painterResource(
                                        Res.drawable.ic_arrow_back,
                                    ),
                                    contentDescription = stringResource(Res.string.navigate_back),
                                )
                            }
                        }
                    },
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            // Support edge-to-edge content, e.g. in Log
            contentWindowInsets = WindowInsets(top = 0),
            content = { padding ->
                NavDisplay(
                    backStack = backStack,
                    modifier = Modifier.padding(padding),
                    sceneDecoratorStrategies = listOf(
                        TopAppBarSceneDecoratorStrategy(onBack = backStack::removeLastOrNull),
                    ),
                    entryProvider = entryProvider {
                        // TODO: Toggle top- and bottom bar via decorator scene strategy
                        // TODO: Remove Screen proxies
                        entry<NavigationTarget.Dashboard> { DashboardScreen.Content() }
                        entry<NavigationTarget.Timeline> { TimelineScreen.Content() }
                        entry<NavigationTarget.Log> { LogScreen.Content() }

                        entry<NavigationTarget.EntryForm> { EntryFormScreen(it).Content() }
                        entry<NavigationTarget.EntrySearch> { EntrySearchScreen(it.query).Content() }
                        entry<NavigationTarget.FoodForm> { FoodFormScreen(it.foodId).Content() }
                        entry<NavigationTarget.FoodSearch> {
                            FoodSearchScreen(
                                when (it.mode) {
                                    NavigationTarget.FoodSearch.Mode.STROLL -> FoodSearchMode.STROLL
                                    NavigationTarget.FoodSearch.Mode.FIND -> FoodSearchMode.FIND
                                }
                            ).Content()
                        }
                        entry<NavigationTarget.FoodEatenList> { FoodEatenListScreen(it.foodId).Content() }
                        entry<NavigationTarget.FoodPreferenceList> { FoodPreferenceListScreen.Content() }

                        entry<NavigationTarget.Statistic> { StatisticScreen.Content() }
                        entry<NavigationTarget.ExportForm> { ExportFormScreen.Content() }
                        entry<NavigationTarget.ExportHistory> { ExportHistoryScreen.Content() }

                        entry<NavigationTarget.OverviewPreferenceList> { OverviewPreferenceListScreen.Content() }
                        entry<NavigationTarget.WriteBackupForm> { WriteBackupFormScreen.Content() }
                        entry<NavigationTarget.ReadBackupForm> { ReadBackupFormScreen.Content() }
                        entry<NavigationTarget.MeasurementCategoryList> { MeasurementCategoryListScreen.Content() }
                        entry<NavigationTarget.MeasurementCategoryForm> {
                            MeasurementCategoryFormScreen(
                                it.categoryId
                            ).Content()
                        }
                        entry<NavigationTarget.MeasurementPropertyForm> {
                            MeasurementPropertyFormScreen(
                                it.categoryId,
                                it.propertyId
                            ).Content()
                        }
                        entry<NavigationTarget.MeasurementUnitList> {
                            MeasurementUnitListScreen(
                                when (it.mode) {
                                    NavigationTarget.MeasurementUnitList.Mode.STROLL -> MeasurementUnitListMode.STROLL
                                    NavigationTarget.MeasurementUnitList.Mode.FIND -> MeasurementUnitListMode.FIND
                                }
                            ).Content()
                        }
                        entry<NavigationTarget.TagList> { TagListScreen.Content() }
                        entry<NavigationTarget.TagDetail> { TagDetailScreen(it.tagId).Content() }
                        entry<NavigationTarget.LicenseList> { LicenseListScreen.Content() }
                    },
                )
            },
            bottomBar = {
                BottomAppBar(
                    style = state.bottomAppBarStyle,
                    onMenuClick = { showMenu = true },
                )
            },
        )
    }

    if (showMenu) {
        ModalBottomSheet(
            onDismissRequest = { showMenu = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            MainMenu(
                currentDestination = backStack.lastOrNull(),
                onItemClick = { target, popHistory ->
                    showMenu = false
                    viewModel.dispatchIntent(MainIntent.NavigateTo(target, popHistory))
                },
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    MainView(shortcut = null)
}