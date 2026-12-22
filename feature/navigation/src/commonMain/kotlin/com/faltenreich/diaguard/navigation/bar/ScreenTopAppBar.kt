package com.faltenreich.diaguard.navigation.bar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.ic_arrow_back
import com.faltenreich.diaguard.resource.navigate_back
import com.faltenreich.diaguard.view.bar.TopAppBar
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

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
            AnimatedVisibility(visible = navigation.size > 1) {
                IconButton(onClick = navigation::removeLastOrNull) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_arrow_back),
                        contentDescription = stringResource(Res.string.navigate_back),
                    )
                }
            }
        },
        modifier = modifier,
    )
}