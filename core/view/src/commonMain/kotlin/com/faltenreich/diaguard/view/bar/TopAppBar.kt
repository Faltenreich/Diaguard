package com.faltenreich.diaguard.view.bar

import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.view.theme.AppTheme

@Composable
fun TopAppBar(
    text: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
) {
    TopAppBar(
        title = { Text(text) },
        modifier = modifier,
        navigationIcon = navigationIcon,
    )
}

@Composable
fun TopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
) {
    CenterAlignedTopAppBar(
        title = title,
        modifier = modifier,
        navigationIcon = navigationIcon,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = AppTheme.colors.scheme.primary,
            navigationIconContentColor = AppTheme.colors.scheme.onPrimary,
            titleContentColor = AppTheme.colors.scheme.onPrimary,
            actionIconContentColor = AppTheme.colors.scheme.onPrimary,
        ),
    )
}