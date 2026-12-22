package com.faltenreich.diaguard.view.bar

import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.view.theme.AppTheme

@Composable
fun TopAppBar(
    title: @Composable () -> Unit,
    navigationIcon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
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