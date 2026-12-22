package com.faltenreich.diaguard.navigation.bar

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.view.bar.TopAppBar

@Composable
context(navigation: Navigation)
fun ScreenTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
) {
    ScreenTopAppBar(
        title = { Text(title) },
        modifier = modifier,
    )
}

@Composable
context(navigation: Navigation)
fun ScreenTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        title = title,
        navigationIcon = {
            // TODO
        },
        modifier = modifier,
    )
}