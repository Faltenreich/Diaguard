package com.faltenreich.diaguard.navigation.scaffold

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.navigation.menu.MainMenu
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.app_name
import com.faltenreich.diaguard.view.bar.BottomAppBar
import com.faltenreich.diaguard.view.bar.TopAppBar
import com.faltenreich.diaguard.view.bar.TopAppBarStyle
import org.jetbrains.compose.resources.stringResource

@Composable
fun ScreenScaffold(
    modifier: Modifier = Modifier,
    bottomAppBarActions: @Composable RowScope.() -> Unit = {},
    floatingActionButton: @Composable (() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    // FIXME: Does not animate
    val menuState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    var isMenuVisible by rememberSaveable { mutableStateOf(false) }

    if (isMenuVisible) {
        ModalBottomSheet(
            onDismissRequest = { isMenuVisible = false },
            sheetState = menuState,
        ) {
            MainMenu(
                currentDestination = null, // TODO: Get from NavBackStack
                onItemClick = { target, popHistory ->
                    isMenuVisible = false
                    // TODO: Dispatch to NavBackStack
                },
            )
        }
    }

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
                onMenuItemClick = { isMenuVisible = true },
                actions = bottomAppBarActions,
                floatingActionButton = floatingActionButton,
            )
        },
        content = content,
    )
}