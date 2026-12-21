package com.faltenreich.diaguard.view.bar

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.faltenreich.diaguard.view.theme.AppTheme
import androidx.compose.material3.BottomAppBar as Material3BottomBar

@Composable
fun BottomAppBar(
    actions: @Composable RowScope.() -> Unit,
    floatingActionButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Material3BottomBar(
        actions = actions,
        modifier = modifier,
        floatingActionButton = floatingActionButton,
        containerColor = AppTheme.colors.scheme.primary,
        contentColor = AppTheme.colors.scheme.onPrimary,
    )
}

@Preview
@Composable
private fun Preview() {
    BottomAppBar(
        actions = {},
        floatingActionButton = {},
    )
}