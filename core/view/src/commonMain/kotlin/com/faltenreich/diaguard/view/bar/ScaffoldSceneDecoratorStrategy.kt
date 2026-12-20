package com.faltenreich.diaguard.view.bar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.get
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneDecoratorStrategy
import androidx.navigation3.scene.SceneDecoratorStrategyScope
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.ic_arrow_back
import com.faltenreich.diaguard.resource.navigate_back
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

class ScaffoldSceneDecoratorStrategy<T : Any>(
    private val snackbarHostState: SnackbarHostState,
    private val onShowMenu: () -> Unit,
) : SceneDecoratorStrategy<T> {

    override fun SceneDecoratorStrategyScope<T>.decorateScene(scene: Scene<T>): Scene<T> {
        val topAppBarStyle = scene.metadata[TopAppBarStyleMetadataKey]
            ?: TopAppBarStyle.Hidden
        val bottomAppBarStyle = scene.metadata[BottomAppBarStyleMetadataKey]
            ?: BottomAppBarStyle.Hidden
        return object : Scene<T> by scene {
            override val content: @Composable (() -> Unit) = {
                Scaffold(
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    // Support edge-to-edge content, e.g. in Log
                    contentWindowInsets = WindowInsets(top = 0),
                    topBar = {
                        TopAppBar(
                            style = topAppBarStyle,
                            navigationIcon = {
                                if (scene.previousEntries.isNotEmpty()) {
                                    IconButton(onClick = onBack) {
                                        Icon(
                                            painter = painterResource(
                                                Res.drawable.ic_arrow_back,
                                            ),
                                            contentDescription = stringResource(Res.string.navigate_back),
                                        )
                                    }
                                }
                            },
                        )
                    },
                    bottomBar = {
                        BottomAppBar(
                            style = bottomAppBarStyle,
                            onMenuClick = onShowMenu,
                        )
                    },
                ) { padding ->
                    Box(modifier = Modifier.padding(padding)) {
                        scene.content()
                    }
                }
            }
        }
    }
}