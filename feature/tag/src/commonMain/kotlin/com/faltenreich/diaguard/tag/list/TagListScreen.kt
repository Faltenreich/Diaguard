package com.faltenreich.diaguard.tag.list

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.ic_add
import com.faltenreich.diaguard.resource.tag_new
import com.faltenreich.diaguard.resource.tags
import com.faltenreich.diaguard.view.button.TooltipFloatingActionButton
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
context(navigation: Navigation)
fun TagListScreen(
    modifier: Modifier = Modifier,
) {
    val viewModel = viewModel<TagListViewModel>()
    val state = viewModel.collectState()

    ScreenScaffold(
        modifier = modifier,
        topBar = { ScreenTopAppBar(title = stringResource(Res.string.tags)) },
        floatingActionButton = {
            TooltipFloatingActionButton(
                painter = painterResource(Res.drawable.ic_add),
                contentDescription = stringResource(Res.string.tag_new),
                onClick = { viewModel.dispatchIntent(TagListIntent.OpenFormDialog) },
            )
        },
    ) {
        TagList(
            state = state,
            onIntent = viewModel::dispatchIntent,
        )
    }
}