package com.faltenreich.diaguard.main

import androidx.compose.material3.ModalBottomSheet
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
import com.faltenreich.diaguard.dashboard.DashboardScreen
import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.data.preference.color.isDark
import com.faltenreich.diaguard.injection.LocalSharedViewModelStoreOwner
import com.faltenreich.diaguard.injection.rememberViewModelStoreOwner
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.main.menu.MainMenu
import com.faltenreich.diaguard.system.notification.Shortcut
import com.faltenreich.diaguard.timeline.TimelineScreen
import com.faltenreich.diaguard.view.bar.ScaffoldSceneDecoratorStrategy
import com.faltenreich.diaguard.view.bar.SnackbarDuration
import com.faltenreich.diaguard.view.bar.TopAppBarStyle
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
        NavDisplay(
            backStack = backStack,
            sceneDecoratorStrategies = listOf(
                ScaffoldSceneDecoratorStrategy(
                    snackbarHostState = snackbarHostState,
                    onShowMenu = { showMenu = true },
                ),
            ),
            entryProvider = entryProvider {
                entry<NavigationTarget.Dashboard> { DashboardScreen() }
                entry<NavigationTarget.Timeline> { TimelineScreen() }
                /*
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
                */
            }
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