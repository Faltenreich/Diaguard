package com.faltenreich.diaguard.export.form

import com.faltenreich.diaguard.data.entry.EntryRepository
import com.faltenreich.diaguard.data.entry.tag.EntryTagRepository
import com.faltenreich.diaguard.data.export.ExportSettings
import com.faltenreich.diaguard.data.export.ExportType
import com.faltenreich.diaguard.data.food.eaten.FoodEatenRepository
import com.faltenreich.diaguard.data.measurement.value.MeasurementValueRepository
import com.faltenreich.diaguard.datetime.DateRange
import com.faltenreich.diaguard.export.pdf.ExportPdfUseCase
import com.faltenreich.diaguard.persistence.file.File

internal class ExportUseCase(
    private val entryRepository: EntryRepository,
    private val valueRepository: MeasurementValueRepository,
    private val entryTagRepository: EntryTagRepository,
    private val foodEatenRepository: FoodEatenRepository,
    private val exportPdf: ExportPdfUseCase,
) {

    suspend operator fun invoke(
        dateRange: DateRange,
        settings: ExportSettings,
    ): File? {
        val categoryIds = settings.categories
            .filter { it.isExported }
            .map { it.category.id }
            .toSet()
        val propertyIds = settings.categories
            .flatMap { it.properties }
            .filter { it.isExported }
            .map { it.property.id }
            .toSet()

        val entries = entryRepository.getByDateRange(
            startDateTime = dateRange.start.atStartOfDay(),
            endDateTime = dateRange.endInclusive.atEndOfDay(),
        ).map { entry ->
            entry.apply {
                values = valueRepository
                    .getByEntryId(id)
                    .filter { it.property.category.id in categoryIds && it.property.id in propertyIds }
                entryTags =
                    if (settings.includeTags) entryTagRepository.getByEntryId(id)
                    else emptyList()
                foodEaten =
                    if (settings.includeFoodEaten) foodEatenRepository.getByEntryId(id)
                    else emptyList()
            }
        }

        return when (settings.exportType) {
            ExportType.PDF -> exportPdf(dateRange, entries, settings)
            ExportType.CSV -> TODO()
        }
    }
}