package com.faltenreich.diaguard.export

import app.cash.turbine.test
import com.faltenreich.diaguard.data.export.ExportSettings
import com.faltenreich.diaguard.data.export.ExportType
import com.faltenreich.diaguard.data.export.PdfLayout
import com.faltenreich.diaguard.data.measurement.category.MeasurementCategoryRepository
import com.faltenreich.diaguard.data.measurement.property.MeasurementPropertyRepository
import com.faltenreich.diaguard.datetime.DateUnit
import com.faltenreich.diaguard.datetime.factory.DateTimeFactory
import com.faltenreich.diaguard.export.form.ExportFormIntent
import com.faltenreich.diaguard.export.form.ExportFormViewModel
import com.faltenreich.diaguard.persistence.persistenceModule
import com.faltenreich.diaguard.startup.seed.ImportSeedUseCase
import com.faltenreich.diaguard.startup.startupModule
import com.faltenreich.diaguard.test.TestSuite
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.koin.dsl.module
import org.koin.test.inject
import kotlin.test.BeforeTest
import kotlin.test.Ignore
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExportFormDialogDialogViewModelTest : TestSuite(
    exportModule() +
        startupModule() +
        module { includes(persistenceModule(inMemory = true)) },
) {

    private val importSeed: ImportSeedUseCase by inject()
    private val dateTimeFactory: DateTimeFactory by inject()
    private val categoryRepository: MeasurementCategoryRepository by inject()
    private val propertyRepository: MeasurementPropertyRepository by inject()

    private val viewModel: ExportFormViewModel by inject()

    @BeforeTest
    override fun beforeTest() {
        super.beforeTest()
        importSeed()
    }

    @Test
    fun `launch with export type of pdf`() = runTest {
        viewModel.state.test {
            assertEquals(
                expected = ExportType.PDF,
                actual = awaitItem().settings.exportType,
            )
        }
    }

    @Test
    fun `launch with date range of one week`() = runTest {
        viewModel.state.test {
            val today = dateTimeFactory.today()
            val weekStart = dateTimeFactory.dateAtStartOf(today, DateUnit.WEEK)
            assertEquals(
                expected = weekStart..today,
                actual = awaitItem().dateRange,
            )
        }
    }

    @Test
    fun `launch with pdf layout of table`() = runTest {
        viewModel.state.test {
            assertEquals(
                expected = PdfLayout.TABLE,
                actual = awaitItem().settings.pdfLayout,
            )
        }
    }

    @Test
    fun `launch with including calendar week`() = runTest {
        viewModel.state.test {
            assertEquals(
                expected = true,
                actual = awaitItem().settings.includeCalendarWeek,
            )
        }
    }

    @Test
    fun `launch with including date of export`() = runTest {
        viewModel.state.test {
            assertEquals(
                expected = true,
                actual = awaitItem().settings.includeDateOfExport,
            )
        }
    }

    @Test
    fun `launch with including page number`() = runTest {
        viewModel.state.test {
            assertEquals(
                expected = true,
                actual = awaitItem().settings.includePageNumber,
            )
        }
    }

    @Test
    fun `launch with including notes`() = runTest {
        viewModel.state.test {
            assertEquals(
                expected = true,
                actual = awaitItem().settings.includeNotes,
            )
        }
    }

    @Test
    fun `launch with including tags`() = runTest {
        viewModel.state.test {
            assertEquals(
                expected = true,
                actual = awaitItem().settings.includeTags,
            )
        }
    }

    @Test
    fun `launch with including days without entries`() = runTest {
        viewModel.state.test {
            assertEquals(
                expected = true,
                actual = awaitItem().settings.includeDaysWithoutEntries,
            )
        }
    }

    @Test
    fun `launch with all categories enabled`() = runTest {
        val categories = categoryRepository.observeAll().first()
        val properties = propertyRepository.observeAll().first()
        val exportCategories = categories.map { category ->
            ExportSettings.Category(
                category = category,
                isExported = true,
                properties = properties.filter { it.category == category }.map { property ->
                    ExportSettings.Category.Property(
                        property = property,
                        isExported = true,
                    )
                },
            )
        }
        viewModel.state.test {
            assertContentEquals(
                expected = exportCategories,
                actual = awaitItem().settings.categories,
            )
        }
    }

    @Test
    fun `update state when intending to select type`() = runTest {
        val type = ExportType.CSV
        val settings = viewModel.state.first().settings
        viewModel.handleIntent(ExportFormIntent.SetSettings(settings.copy(exportType = type)))

        viewModel.state.test {
            assertEquals(
                expected = type,
                actual = awaitItem().settings.exportType,
            )
        }
    }

    @Test
    fun `update state when intending to select layout`() = runTest {
        val layout = PdfLayout.LOG
        val settings = viewModel.state.first().settings
        viewModel.handleIntent(ExportFormIntent.SetSettings(settings.copy(pdfLayout = layout)))

        viewModel.state.test {
            assertEquals(
                expected = layout,
                actual = awaitItem().settings.pdfLayout,
            )
        }
    }

    @Test
    fun `update state when intending to set includeCalendarWeek`() = runTest {
        val includeCalendarWeek = false
        val settings = viewModel.state.first().settings
        viewModel.handleIntent(ExportFormIntent.SetSettings(settings.copy(includeCalendarWeek = includeCalendarWeek)))

        viewModel.state.test {
            assertEquals(
                expected = includeCalendarWeek,
                actual = awaitItem().settings.includeCalendarWeek,
            )
        }
    }

    @Test
    fun `update state when intending to set includeDateOfExport`() = runTest {
        val includeDateOfExport = false
        val settings = viewModel.state.first().settings
        viewModel.handleIntent(ExportFormIntent.SetSettings(settings.copy(includeDateOfExport = includeDateOfExport)))

        viewModel.state.test {
            assertEquals(
                expected = includeDateOfExport,
                actual = awaitItem().settings.includeDateOfExport,
            )
        }
    }

    @Test
    fun `update state when intending to set includePageNumber`() = runTest {
        val includePageNumber = false
        val settings = viewModel.state.first().settings
        viewModel.handleIntent(ExportFormIntent.SetSettings(settings.copy(includePageNumber = includePageNumber)))

        viewModel.state.test {
            assertEquals(
                expected = includePageNumber,
                actual = awaitItem().settings.includePageNumber,
            )
        }
    }

    @Test
    fun `update state when intending to set includeNotes`() = runTest {
        val includeNotes = false
        val settings = viewModel.state.first().settings
        viewModel.handleIntent(ExportFormIntent.SetSettings(settings.copy(includeNotes = includeNotes)))

        viewModel.state.test {
            assertEquals(
                expected = includeNotes,
                actual = awaitItem().settings.includeNotes,
            )
        }
    }

    @Test
    fun `update state when intending to set includeTags`() = runTest {
        val includeTags = false
        val settings = viewModel.state.first().settings
        viewModel.handleIntent(ExportFormIntent.SetSettings(settings.copy(includeTags = includeTags)))

        viewModel.state.test {
            assertEquals(
                expected = includeTags,
                actual = awaitItem().settings.includeTags,
            )
        }
    }

    @Test
    fun `update state when intending to set includeDaysWithoutEntries`() = runTest {
        val includeDaysWithoutEntries = false
        val settings = viewModel.state.first().settings
        viewModel.handleIntent(ExportFormIntent.SetSettings(settings.copy(includeDaysWithoutEntries = includeDaysWithoutEntries)))

        viewModel.state.test {
            assertEquals(
                expected = includeDaysWithoutEntries,
                actual = awaitItem().settings.includeDaysWithoutEntries,
            )
        }
    }

    @Test
    @Ignore
    fun `update state when intending to set category exported`() = runTest {
        viewModel.state.test {
            val before = awaitItem().settings.categories
            val change = before.first().copy(isExported = false)

            viewModel.dispatchIntent(ExportFormIntent.SetCategory(change))

            val after = awaitItem().settings.categories
            assertTrue(before != after)

            val update = before.map { if (it.category == change.category) change else it }

            assertEquals(
                expected = update,
                actual = after,
            )
        }
    }
}