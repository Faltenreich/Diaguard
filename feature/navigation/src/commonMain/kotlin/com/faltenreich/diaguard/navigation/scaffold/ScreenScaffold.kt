package com.faltenreich.diaguard.navigation.scaffold

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.data.preference.color.ColorTheme
import com.faltenreich.diaguard.data.preference.color.LocalColorTheme
import com.faltenreich.diaguard.injection.inject
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.menu.MainMenu
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.ic_menu
import com.faltenreich.diaguard.resource.menu_open
import com.faltenreich.diaguard.view.animation.LocalAnimatedVisibilityScope
import com.faltenreich.diaguard.view.animation.LocalSharedTransitionScope
import com.faltenreich.diaguard.view.animation.sharedElement
import com.faltenreich.diaguard.view.bar.BottomAppBar
import com.faltenreich.diaguard.view.bar.BottomAppBarItem
import com.faltenreich.diaguard.view.window.FakeWindowController
import com.faltenreich.diaguard.view.window.WindowController
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
context(navigation: Navigation)
fun ScreenScaffold(
    topBar: @Composable (() -> Unit)?,
    modifier: Modifier = Modifier,
    bottomAppBarActions: @Composable RowScope.() -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    windowController: WindowController = inject(),
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val isDarkMode = LocalColorTheme.current == ColorTheme.DARK
    LaunchedEffect(topBar) {
        val isAppearanceLightStatusBars = topBar == null && !isDarkMode
        windowController.setIsAppearanceLightStatusBars(isAppearanceLightStatusBars)
    }

    val menuState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    var isMenuVisible by rememberSaveable { mutableStateOf(false) }

    if (isMenuVisible) {
        ModalBottomSheet(
            onDismissRequest = { isMenuVisible = false },
            sheetState = menuState,
        ) {
            MainMenu(
                currentDestination = navigation.lastOrNull(),
                onItemClick = { target, clearHistory ->
                    scope.launch { menuState.hide() }.invokeOnCompletion {
                        if (!menuState.isVisible) {
                            isMenuVisible = false
                        }
                    }
                    navigation.add(target, clearHistory)
                },
            )
        }
    }

    with(LocalSharedTransitionScope.current) {
        CompositionLocalProvider(LocalAnimatedVisibilityScope provides LocalNavAnimatedContentScope.current) {
            Scaffold(
                modifier = modifier,
                topBar = {
                    if (topBar != null) {
                        Box(
                            modifier = Modifier
                                .sharedElement(key = "topBar")
                                .renderInSharedTransitionScopeOverlay(),
                        ) {
                            topBar()
                        }
                    }
                },
                bottomBar = {
                    BottomAppBar(
                        actions = {
                            BottomAppBarItem(
                                painter = painterResource(Res.drawable.ic_menu),
                                contentDescription = stringResource(Res.string.menu_open),
                                onClick = { isMenuVisible = true },
                            )
                            bottomAppBarActions()
                        },
                        floatingActionButton = floatingActionButton,
                        modifier = Modifier
                            .sharedElement(key = "bottomBar")
                            .renderInSharedTransitionScopeOverlay(),
                    )
                },
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                contentWindowInsets = if (topBar != null) ScaffoldDefaults.contentWindowInsets else WindowInsets(),
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    content()
                }
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    context(Navigation(SnapshotStateList())) {
        ScreenScaffold(
            topBar = { ScreenTopAppBar(title = "TopAppBar") },
            bottomAppBarActions = {},
            floatingActionButton = {},
            content = {},
            windowController = FakeWindowController(),
        )
    }
}