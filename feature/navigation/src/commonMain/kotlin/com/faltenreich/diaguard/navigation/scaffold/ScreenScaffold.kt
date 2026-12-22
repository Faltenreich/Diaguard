package com.faltenreich.diaguard.navigation.scaffold

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.menu.MainMenu
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.ic_menu
import com.faltenreich.diaguard.resource.menu_open
import com.faltenreich.diaguard.view.bar.BottomAppBar
import com.faltenreich.diaguard.view.bar.BottomAppBarItem
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
context(navigation: Navigation)
fun ScreenScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomAppBarActions: @Composable RowScope.() -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    contentWindowInsets: WindowInsets = ScaffoldDefaults.contentWindowInsets,
    content: @Composable () -> Unit,
) {
    // FIXME: Does not animate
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
                    isMenuVisible = false
                    navigation.add(target, clearHistory)
                },
            )
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = topBar,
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
            )
        },
        contentWindowInsets = contentWindowInsets,
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            content()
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
        )
    }
}