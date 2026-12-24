package com.faltenreich.diaguard.export.pdf.timeline

import com.faltenreich.diaguard.data.measurement.value.MeasurementValue
import com.faltenreich.diaguard.datetime.DateTime
import com.faltenreich.diaguard.datetime.DateTimeConstants
import com.faltenreich.diaguard.datetime.Time
import com.faltenreich.diaguard.export.pdf.PdfCell
import com.faltenreich.diaguard.export.pdf.PdfLine
import com.faltenreich.diaguard.export.pdf.PdfPoint
import com.faltenreich.diaguard.export.pdf.PdfSpacing
import com.faltenreich.diaguard.export.pdf.PdfText
import com.faltenreich.diaguard.persistence.pdf.PdfDrawable
import com.faltenreich.diaguard.persistence.pdf.PdfPage
import com.faltenreich.diaguard.persistence.pdf.PdfPaint
import com.faltenreich.diaguard.persistence.pdf.PdfPosition
import com.faltenreich.diaguard.persistence.pdf.PdfSize
import com.faltenreich.diaguard.view.theme.color.Colors
import kotlin.math.max
import kotlin.math.round

internal class PdfTimelineChart(
    private val width: Float,
    private val chart: Chart,
    private val values: List<MeasurementValue.Local>?,
) : PdfDrawable {

    private val height = HEIGHT
    private val xAxisLine = PdfLine(vector = PdfPosition(x = 0f, y = height))
    private val padding = PdfSpacing.P_16.points

    private val maxValue = max(
        values?.maxOfOrNull { it.value.toFloat() + Y_AXIS_VALUE_MAXIMUM_OFFSET } ?: 0f,
        Y_AXIS_VALUE_MAXIMUM_DEFAULT,
    )
    private val minValue = 0f

    data class Chart(
        val minValue: Float,
        val maxValue: Float,
        val yAxis: YAxis,
        val xAxis: XAxis,
        val values: List<Value>,
    ) {

        data class YAxis(
            val items: List<Item>,
        ) {

            data class Item(
                val value: Float,
                val text: PdfDrawable,
                val line: PdfDrawable,
            )
        }

        data class XAxis(
            val items: List<Item>,
        ) {

            data class Item(
                val hour: Int,
                val line: PdfDrawable,
            )
        }

        data class Value(
            val value: Float,
            val dateTime: DateTime,
            val drawable: PdfDrawable,
        )
    }

    override fun getSize(): PdfSize {
        return if (values != null) PdfSize(width, height) else PdfSize.Zero
    }

    // TODO: Calculate and format axis and values before
    override fun drawOn(page: PdfPage, position: PdfPosition) {
        val values = values ?: return
        drawYAxis(page, position)
        val position = position.copy(x = position.x + Y_AXIS_WIDTH)
        drawXAxis(page, position)
        drawValues(values, page, position)
    }

    private fun drawYAxis(page: PdfPage, position: PdfPosition) {
        val step = ((maxValue - minValue) / Y_AXIS_LABEL_COUNT).let { round((it + 10f) / 10) * 10 }
        var value = step
        while (value <= maxValue) {
            val x = position.x
            val y = getYForValue(value, position)

            // TODO: Format value via MeasurementValueMapper
            val label = PdfCell(PdfText(value.toInt().toString(), PdfPaint.label))
            val labelSize = label.getSize()
            val labelPosition = PdfPosition(
                x = x,
                y = y - labelSize.height / 2,
            )
            label.drawOn(page, labelPosition)

            val linePosition = PdfPosition(
                x = x + labelSize.width + padding,
                y = y,
            )
            val line = PdfLine(vector = PdfPosition(x = width - labelSize.width - padding, y = 0f))
            line.drawOn(page, linePosition)

            value += step
        }
    }

    private fun drawXAxis(page: PdfPage, position: PdfPosition) {
        val labelCount = X_AXIS_LABEL_COUNT
        val axisWidth = page.viewport.right - position.x
        val labelWidth = axisWidth / labelCount
        (0..labelCount).forEach { index ->
            val offset = labelWidth * index
            xAxisLine.drawOn(page, position.copy(x = position.x + offset))
        }
    }

    private fun drawValues(
        values: List<MeasurementValue.Local>,
        page: PdfPage,
        position: PdfPosition
    ) {
        values.forEach { value ->
            val drawable = PdfPoint(Colors.Green, POINT_RADIUS)
            val position = PdfPosition(
                x = getXForTime(value.entry.dateTime.time, position),
                y = getYForValue(value.value.toFloat(), position),
            )
            drawable.drawOn(page, position)
        }
    }

    private fun getXForTime(time: Time, at: PdfPosition): Float {
        return at.x + ((time.minuteOfDay.toFloat() / DateTimeConstants.MINUTES_PER_DAY.toFloat()) * (width - at.x))
    }

    private fun getYForValue(value: Float, at: PdfPosition): Float {
        return at.y + height - (value / maxValue) * height
    }

    private companion object {

        const val HEIGHT = 200f

        const val Y_AXIS_LABEL_COUNT = 6
        const val Y_AXIS_WIDTH = 100f
        const val Y_AXIS_VALUE_MAXIMUM_OFFSET = 50f
        const val Y_AXIS_VALUE_MAXIMUM_DEFAULT = 210f

        const val X_AXIS_LABEL_COUNT = 12

        private const val POINT_RADIUS = 5f
    }
}