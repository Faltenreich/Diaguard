package com.faltenreich.diaguard.view.bar

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.ic_menu
import com.faltenreich.diaguard.resource.menu_open
import com.faltenreich.diaguard.view.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.material3.BottomAppBar as Material3BottomBar

@Composable
fun BottomAppBar(
    actions: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    floatingActionButton: @Composable (() -> Unit)? = null,
) {
    var showMenu by rememberSaveable { mutableStateOf(false) }

    Material3BottomBar(
        actions = {
            BottomAppBarItem(
                painter = painterResource(Res.drawable.ic_menu),
                contentDescription = stringResource(Res.string.menu_open),
                onClick = { showMenu = true },
            )
            actions()
        },
        modifier = modifier,
        floatingActionButton = { if (floatingActionButton != null) floatingActionButton() else Unit },
        containerColor = AppTheme.colors.scheme.primary,
        contentColor = AppTheme.colors.scheme.onPrimary,
    )

    if (showMenu) {
        // TODO
    }
}

@Preview
@Composable
private fun Preview() {
    BottomAppBar(
        actions = {},
        floatingActionButton = {},
    )
}