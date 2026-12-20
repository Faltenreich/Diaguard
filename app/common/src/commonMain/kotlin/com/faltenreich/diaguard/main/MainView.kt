package com.faltenreich.diaguard.main

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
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
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.metadata
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.compose.serialization.serializers.SnapshotStateListSerializer
import com.faltenreich.diaguard.backup.read.ReadBackupFormScreen
import com.faltenreich.diaguard.backup.write.WriteBackupFormScreen
import com.faltenreich.diaguard.dashboard.DashboardScreen
import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.data.navigation.Screen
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
import com.faltenreich.diaguard.statistic.StatisticScreen
import com.faltenreich.diaguard.system.notification.Shortcut
import com.faltenreich.diaguard.tag.detail.TagDetailScreen
import com.faltenreich.diaguard.tag.list.TagListScreen
import com.faltenreich.diaguard.timeline.TimelineScreen
import com.faltenreich.diaguard.view.bar.BottomAppBarSceneDecoratorStrategy
import com.faltenreich.diaguard.view.bar.BottomAppBarStyleMetadataKey
import com.faltenreich.diaguard.view.bar.SnackbarDuration
import com.faltenreich.diaguard.view.bar.TopAppBarSceneDecoratorStrategy
import com.faltenreich.diaguard.view.bar.TopAppBarStyle
import com.faltenreich.diaguard.view.bar.TopAppBarStyleMetadataKey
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
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            // Support edge-to-edge content, e.g. in Log
            contentWindowInsets = WindowInsets(top = 0),
            content = { padding ->
                NavDisplay(
                    backStack = backStack,
                    modifier = Modifier.padding(padding),
                    sceneDecoratorStrategies = listOf(
                        TopAppBarSceneDecoratorStrategy(onBack = backStack::removeLastOrNull),
                        BottomAppBarSceneDecoratorStrategy(onShowMenu = { showMenu = true }),
                    ),
                    entryProvider = entryProvider {
                        screen<NavigationTarget.Dashboard>()
                        screen<NavigationTarget.Timeline>()
                        screen<NavigationTarget.Log>()

                        screen<NavigationTarget.EntryForm>()
                        screen<NavigationTarget.EntrySearch>()
                        screen<NavigationTarget.FoodForm>()
                        screen<NavigationTarget.FoodSearch>()
                        screen<NavigationTarget.FoodEatenList>()
                        screen<NavigationTarget.FoodPreferenceList>()

                        screen<NavigationTarget.Statistic>()
                        screen<NavigationTarget.ExportForm>()
                        screen<NavigationTarget.ExportHistory>()

                        screen<NavigationTarget.OverviewPreferenceList>()
                        screen<NavigationTarget.WriteBackupForm>()
                        screen<NavigationTarget.ReadBackupForm>()
                        screen<NavigationTarget.MeasurementCategoryList>()
                        screen<NavigationTarget.MeasurementCategoryForm>()
                        screen<NavigationTarget.MeasurementPropertyForm>()
                        screen<NavigationTarget.MeasurementUnitList>()
                        screen<NavigationTarget.TagList>()
                        screen<NavigationTarget.TagDetail>()
                        screen<NavigationTarget.LicenseList>()
                    },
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

@Composable
inline fun <reified K : NavigationTarget> EntryProviderScope<NavigationTarget>.screen(
    metadata: Map<String, Any> = emptyMap(),
) {
    entry<K>(
        metadata = metadata + metadata {
            // FIXME: Get from Screen
            put(TopAppBarStyleMetadataKey, DashboardScreen.TopAppBar())
            put(BottomAppBarStyleMetadataKey, DashboardScreen.BottomAppBar())
        }
    ) {
        it.toScreen().Content()
    }
}

fun NavigationTarget.toScreen(): Screen = when (this) {
    is NavigationTarget.Dashboard -> DashboardScreen
    is NavigationTarget.EntryForm ->
        EntryFormScreen(entryId = entryId, dateTimeIsoString = dateTime?.isoString, foodId = foodId)

    is NavigationTarget.EntrySearch -> EntrySearchScreen(query)
    is NavigationTarget.ExportForm -> ExportFormScreen
    is NavigationTarget.ExportHistory -> ExportHistoryScreen
    is NavigationTarget.FoodEatenList -> FoodEatenListScreen(foodId = foodId)
    is NavigationTarget.FoodForm -> FoodFormScreen(foodId = foodId)
    is NavigationTarget.FoodPreferenceList -> FoodPreferenceListScreen
    is NavigationTarget.FoodSearch -> FoodSearchScreen(mode = mode.toDomain())
    is NavigationTarget.LicenseList -> LicenseListScreen
    is NavigationTarget.Log -> LogScreen
    is NavigationTarget.MeasurementCategoryForm -> MeasurementCategoryFormScreen(categoryId = categoryId)
    is NavigationTarget.MeasurementCategoryList -> MeasurementCategoryListScreen
    is NavigationTarget.MeasurementPropertyForm ->
        MeasurementPropertyFormScreen(categoryId = categoryId, propertyId = propertyId)

    is NavigationTarget.MeasurementUnitList -> MeasurementUnitListScreen(mode = mode.toDomain())
    is NavigationTarget.OverviewPreferenceList -> OverviewPreferenceListScreen
    is NavigationTarget.ReadBackupForm -> ReadBackupFormScreen
    is NavigationTarget.Statistic -> StatisticScreen
    is NavigationTarget.TagDetail -> TagDetailScreen(tagId = tagId)
    is NavigationTarget.TagList -> TagListScreen
    is NavigationTarget.Timeline -> TimelineScreen
    is NavigationTarget.WriteBackupForm -> WriteBackupFormScreen
}

private fun NavigationTarget.FoodSearch.Mode.toDomain(): FoodSearchMode = when (this) {
    NavigationTarget.FoodSearch.Mode.STROLL -> FoodSearchMode.STROLL
    NavigationTarget.FoodSearch.Mode.FIND -> FoodSearchMode.FIND
}

private fun NavigationTarget.MeasurementUnitList.Mode.toDomain(): MeasurementUnitListMode =
    when (this) {
        NavigationTarget.MeasurementUnitList.Mode.STROLL -> MeasurementUnitListMode.STROLL
        NavigationTarget.MeasurementUnitList.Mode.FIND -> MeasurementUnitListMode.FIND
    }

@Preview
@Composable
private fun Preview() {
    MainView(shortcut = null)
}