package com.faltenreich.diaguard.export.pdf.timeline

import com.faltenreich.diaguard.data.entry.Entry
import com.faltenreich.diaguard.data.export.ExportSettings
import com.faltenreich.diaguard.datetime.Date
import com.faltenreich.diaguard.export.pdf.datetime.PdfDateFactory
import com.faltenreich.diaguard.export.pdf.note.PdfNoteListFactory
import com.faltenreich.diaguard.export.pdf.table.PdfTableFactory
import com.faltenreich.diaguard.persistence.pdf.PdfDrawable

internal class PdfTimelineFactory(
    private val noteFactory: PdfNoteListFactory,
    private val dateFactory: PdfDateFactory,
    private val tableFactory: PdfTableFactory,
) {

    fun create(
        date: Date,
        width: Float,
        entries: List<Entry.Local>,
        categories: List<ExportSettings.Category>,
        decimalPlaces: Int,
    ): PdfDrawable {
        return PdfTimeline(
            date = dateFactory.create(date, width, withHours = true),
            chart = PdfTimelineChart(
                width = width,
                values = entries.flatMap { entry ->
                    entry.values.filter { value -> value.property.category.isBloodSugar }
                }.takeIf { categories.any { it.category.isBloodSugar } }
            ),
            table = tableFactory.create(
                date = date, // TODO: Hide redundant date
                width = width,
                entries = entries,
                categories = categories.filterNot { it.category.isBloodSugar },
                decimalPlaces = decimalPlaces,
            ),
            notes = noteFactory.create(
                entries = entries,
                decimalPlaces = decimalPlaces,
                width = width,
            ),
        )
    }
}