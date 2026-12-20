package com.faltenreich.diaguard.dashboard

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.metadata
import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.view.bar.BottomAppBarStyleMetadataKey
import com.faltenreich.diaguard.view.bar.TopAppBarStyleMetadataKey

@Composable
fun EntryProviderScope<NavigationTarget>.dashboard() {
    entry<NavigationTarget.Dashboard>(
        metadata = metadata {
            put(TopAppBarStyleMetadataKey, DashboardScreen.TopAppBar())
            put(BottomAppBarStyleMetadataKey, DashboardScreen.BottomAppBar())
        }
    ) {
        DashboardScreen.Content()
    }
}