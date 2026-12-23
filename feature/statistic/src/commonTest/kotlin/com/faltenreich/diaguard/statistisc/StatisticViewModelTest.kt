package com.faltenreich.diaguard.statistisc

import app.cash.turbine.test
import com.faltenreich.diaguard.startup.seed.ImportSeedUseCase
import com.faltenreich.diaguard.startup.startupModule
import com.faltenreich.diaguard.statistic.StatisticIntent
import com.faltenreich.diaguard.statistic.StatisticViewModel
import com.faltenreich.diaguard.statistic.statisticModule
import com.faltenreich.diaguard.test.TestSuite
import kotlinx.coroutines.test.runTest
import org.koin.test.inject
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class StatisticViewModelTest : TestSuite(statisticModule() + startupModule()) {

    private val importSeed: ImportSeedUseCase by inject()
    private val viewModel: StatisticViewModel by inject()

    @BeforeTest
    override fun beforeTest() {
        super.beforeTest()
        importSeed()
    }

    @Test
    fun `launch with first category selected`() = runTest {
        viewModel.state.test {
            val state = awaitItem()
            assertEquals(
                expected = state.category?.categories?.first(),
                actual = state.category?.selection,
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `return average for zero values`() = runTest {
        viewModel.state.test {
            assertEquals(
                expected = "0",
                actual = awaitItem().average?.countPerDay,
            )
        }
    }

    @Test
    fun `update selected category when intending to select category`() = runTest {
        viewModel.state.test {
            val category = awaitItem().category?.categories?.last()!!

            viewModel.handleIntent(StatisticIntent.SetCategory(category))

            assertEquals(
                expected = category,
                actual = awaitItem().category?.selection,
            )
        }
    }
}