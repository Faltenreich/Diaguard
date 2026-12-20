package com.faltenreich.diaguard.view.bar

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.get
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneDecoratorStrategy
import androidx.navigation3.scene.SceneDecoratorStrategyScope

class BottomAppBarSceneDecoratorStrategy<T : Any>(
    private val onShowMenu: () -> Unit,
) : SceneDecoratorStrategy<T> {

    override fun SceneDecoratorStrategyScope<T>.decorateScene(scene: Scene<T>): Scene<T> {
        val bottomAppBarStyle = scene.metadata[BottomAppBarStyleMetadataKey]
            ?: BottomAppBarStyle.Hidden
        return object : Scene<T> by scene {
            override val content: @Composable (() -> Unit) = {
                Scaffold(
                    bottomBar = {
                        BottomAppBar(
                            style = bottomAppBarStyle,
                            onMenuClick = onShowMenu,
                        )
                    },
                ) {
                    scene.content()
                }
            }
        }
    }
}