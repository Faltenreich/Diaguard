package com.faltenreich.diaguard.view.bar

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.get
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneDecoratorStrategy
import androidx.navigation3.scene.SceneDecoratorStrategyScope
import com.faltenreich.diaguard.resource.Res
import com.faltenreich.diaguard.resource.ic_arrow_back
import com.faltenreich.diaguard.resource.navigate_back
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

class TopAppBarSceneDecoratorStrategy<T : Any>(
    private val onBack: () -> Unit,
) : SceneDecoratorStrategy<T> {

    override fun SceneDecoratorStrategyScope<T>.decorateScene(scene: Scene<T>): Scene<T> {
        val topAppBarStyle = scene.metadata[TopAppBarStyleMetadataKey]
            ?: TopAppBarStyle.Hidden
        return object : Scene<T> by scene {
            override val content: @Composable (() -> Unit) = {
                Scaffold(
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
                    }
                ) {
                    scene.content()
                }
            }
        }
    }
}