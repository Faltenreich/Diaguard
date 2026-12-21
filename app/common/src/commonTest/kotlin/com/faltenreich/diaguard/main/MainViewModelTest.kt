package com.faltenreich.diaguard.main

import app.cash.turbine.test
import com.faltenreich.diaguard.appModule
import com.faltenreich.diaguard.dashboard.DashboardScreen
import com.faltenreich.diaguard.data.navigation.NavigationEvent
import com.faltenreich.diaguard.data.navigation.NavigationEventBus
import com.faltenreich.diaguard.data.preference.startscreen.StartScreen
import com.faltenreich.diaguard.data.preference.startscreen.StartScreenPreference
import com.faltenreich.diaguard.data.preference.version.VersionCodePreference
import com.faltenreich.diaguard.log.LogScreen
import com.faltenreich.diaguard.preference.SetPreferenceUseCase
import com.faltenreich.diaguard.startup.seed.ImportSeedUseCase
import com.faltenreich.diaguard.test.TestSuite
import com.faltenreich.diaguard.testModule
import com.faltenreich.diaguard.timeline.TimelineScreen
import kotlinx.coroutines.test.runTest
import org.koin.test.inject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MainViewModelTest : TestSuite(appModule() + testModule()) {

    private val importSeed: ImportSeedUseCase by inject()
    private val setPreference: SetPreferenceUseCase by inject()
    private val navigationEventBus: NavigationEventBus by inject()
    private val viewModel: MainViewModel by inject()

    @Test
    fun `shows dashboard as start screen by default`() = runTest {
        setPreference(VersionCodePreference, 1)
        importSeed()

        viewModel.state.test {
            val state = awaitItem()
            assertEquals(DashboardScreen, state.startScreen)
            ensureAllEventsConsumed()
        }
    }

    @Test
    fun `shows timeline as start screen if selected`() = runTest {
        setPreference(VersionCodePreference, 1)
        importSeed()
        setPreference(StartScreenPreference, StartScreen.TIMELINE)

        viewModel.state.test {
            val state = awaitItem()
            assertEquals(TimelineScreen, state.startScreen)
            ensureAllEventsConsumed()
        }
    }

    @Test
    fun `shows log as start screen if selected`() = runTest {
        setPreference(VersionCodePreference, 1)
        importSeed()
        setPreference(StartScreenPreference, StartScreen.LOG)

        viewModel.state.test {
            val state = awaitItem()
            assertEquals(LogScreen, state.startScreen)
            ensureAllEventsConsumed()
        }
    }

    @Test
    fun `closes screen`() = runTest {
        navigationEventBus.events.test {
            viewModel.handleIntent(MainIntent.NavigateBack)
            assertTrue(awaitItem() is NavigationEvent.NavigateBack)
        }
    }
}