package com.faltenreich.diaguard.tag.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.paging.compose.collectAsLazyPagingItems
import com.faltenreich.diaguard.data.navigation.Navigation
import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.injection.viewModel
import com.faltenreich.diaguard.navigation.bar.ScreenTopAppBar
import com.faltenreich.diaguard.navigation.scaffold.ScreenScaffold
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.ic_check
import com.faltenreich.diaguard.resource.ic_delete
import com.faltenreich.diaguard.resource.save
import com.faltenreich.diaguard.resource.tag
import com.faltenreich.diaguard.resource.tag_delete
import com.faltenreich.diaguard.view.bar.BottomAppBarItem
import com.faltenreich.diaguard.view.button.TooltipFloatingActionButton
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.core.parameter.parametersOf

@Composable
context(navigation: Navigation)
fun TagDetailScreen(
    key: NavigationTarget.TagDetail,
    modifier: Modifier = Modifier,
) {
    val viewModel = viewModel<TagDetailViewModel> { parametersOf(key.tagId) }
    val state = viewModel.collectState()

    ScreenScaffold(
        modifier = modifier,
        topBar = { ScreenTopAppBar(title = stringResource(Res.string.tag)) },
        bottomAppBarActions = {
            BottomAppBarItem(
                painter = painterResource(Res.drawable.ic_delete),
                contentDescription = stringResource(Res.string.tag_delete),
                onClick = { viewModel.dispatchIntent(TagDetailIntent.DeleteTag) },
            )
        },
        floatingActionButton = {
            TooltipFloatingActionButton(
                painter = painterResource(Res.drawable.ic_check),
                contentDescription = stringResource(Res.string.save),
                onClick = { viewModel.dispatchIntent(TagDetailIntent.UpdateTag) },
            )
        }
    ) {
        TagDetail(
            state = state,
            entries = viewModel.pagingData.collectAsLazyPagingItems(),
            onIntent = viewModel::dispatchIntent,
        )
    }
}