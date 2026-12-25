package com.faltenreich.diaguard.export.pdf.timeline

import com.faltenreich.diaguard.data.DatabaseKey
import com.faltenreich.diaguard.data.entry.Entry
import com.faltenreich.diaguard.data.export.ExportSettings
import com.faltenreich.diaguard.data.measurement.value.MeasurementValueMapper
import com.faltenreich.diaguard.datetime.Date
import com.faltenreich.diaguard.export.pdf.PdfCell
import com.faltenreich.diaguard.export.pdf.PdfLine
import com.faltenreich.diaguard.export.pdf.PdfPoint
import com.faltenreich.diaguard.export.pdf.PdfSpacing
import com.faltenreich.diaguard.export.pdf.PdfText
import com.faltenreich.diaguard.export.pdf.datetime.PdfDateFactory
import com.faltenreich.diaguard.export.pdf.note.PdfNoteListFactory
import com.faltenreich.diaguard.export.pdf.table.PdfTableFactory
import com.faltenreich.diaguard.persistence.pdf.PdfDrawable
import com.faltenreich.diaguard.persistence.pdf.PdfPaint
import com.faltenreich.diaguard.persistence.pdf.PdfPosition
import com.faltenreich.diaguard.view.theme.color.Colors
import kotlin.math.max
import kotlin.math.round

internal class PdfTimelineFactory(
    private val noteFactory: PdfNoteListFactory,
    private val dateFactory: PdfDateFactory,
    private val tableFactory: PdfTableFactory,
    private val valueMapper: MeasurementValueMapper,
) {

    fun create(
        date: Date,
        width: Float,
        entries: List<Entry.Local>,
        categories: List<ExportSettings.Category>,
        decimalPlaces: Int,
    ): PdfDrawable {
        val bloodSugar = entries.flatMap { entry ->
            entry.values.filter { value -> value.property.category.isBloodSugar }
        }
        val bloodSugarProperty = categories.firstOrNull { it.category.isBloodSugar }
            ?.properties?.firstOrNull { it.property.key == DatabaseKey.MeasurementProperty.BLOOD_SUGAR }
            ?.property

        val minValue = Y_AXIS_VALUE_MINIMUM
        val maxValue = max(
            bloodSugar.maxOfOrNull { it.value.toFloat() + Y_AXIS_VALUE_MAXIMUM_OFFSET }
                ?: 0f,
            Y_AXIS_VALUE_MAXIMUM_DEFAULT,
        )
        val step = ((maxValue - minValue) / Y_AXIS_LABEL_COUNT).let { round((it + 10f) / 10) * 10 }
        val padding = PdfSpacing.P_16.points
        var value = step
        val yAxisItems = mutableListOf<PdfTimelineChart.Chart.YAxis.Item>()
        if (bloodSugarProperty != null) {
            while (value <= maxValue) {
                val valueLocalized = valueMapper(
                    value = value.toDouble(),
                    property = bloodSugarProperty,
                    decimalPlaces = decimalPlaces,
                ).value
                val label = PdfCell(PdfText(valueLocalized, PdfPaint.label))
                val labelSize = label.getSize()
                val line =
                    PdfLine(vector = PdfPosition(x = width - labelSize.width - padding, y = 0f))
                val item = PdfTimelineChart.Chart.YAxis.Item(value, label, line)
                yAxisItems.add(item)
                value += step
            }
        }

        val height = HEIGHT
        val labelCount = X_AXIS_LABEL_COUNT
        val xAxisLine = PdfLine(vector = PdfPosition(x = 0f, y = height))
        val xAxisItems = (0..labelCount).map {
            PdfTimelineChart.Chart.XAxis.Item(line = xAxisLine)
        }

        return PdfTimeline(
            date = dateFactory.create(date, width, withHours = true),
            chart = PdfTimelineChart(
                width = width,
                height = height,
                chart = PdfTimelineChart.Chart(
                    minValue = minValue,
                    maxValue = maxValue,
                    yAxis = PdfTimelineChart.Chart.YAxis(
                        width = Y_AXIS_WIDTH,
                        padding = padding,
                        items = yAxisItems,
                    ),
                    xAxis = PdfTimelineChart.Chart.XAxis(items = xAxisItems),
                    values = bloodSugar.map { value ->
                        PdfTimelineChart.Chart.Value(
                            value = value.value.toFloat(),
                            dateTime = value.entry.dateTime,
                            drawable = PdfPoint(Colors.Green, POINT_RADIUS)
                        )
                    },
                ),
            ),
            table = tableFactory.create(
                date = null,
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

    private companion object {

        const val HEIGHT = 200f

        const val Y_AXIS_WIDTH = 100f
        const val Y_AXIS_LABEL_COUNT = 6
        const val Y_AXIS_VALUE_MINIMUM = 0f
        const val Y_AXIS_VALUE_MAXIMUM_OFFSET = 50f
        const val Y_AXIS_VALUE_MAXIMUM_DEFAULT = 210f

        const val X_AXIS_LABEL_COUNT = 12

        private const val POINT_RADIUS = 5f
    }
}