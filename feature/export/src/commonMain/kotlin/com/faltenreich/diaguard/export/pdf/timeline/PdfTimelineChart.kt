package com.faltenreich.diaguard.export.pdf.timeline

import com.faltenreich.diaguard.data.measurement.value.MeasurementValue
import com.faltenreich.diaguard.datetime.DateTime
import com.faltenreich.diaguard.datetime.DateTimeConstants
import com.faltenreich.diaguard.datetime.Time
import com.faltenreich.diaguard.export.pdf.PdfPoint
import com.faltenreich.diaguard.export.pdf.PdfSpacing
import com.faltenreich.diaguard.persistence.pdf.PdfDrawable
import com.faltenreich.diaguard.persistence.pdf.PdfPage
import com.faltenreich.diaguard.persistence.pdf.PdfPosition
import com.faltenreich.diaguard.persistence.pdf.PdfSize
import com.faltenreich.diaguard.view.theme.color.Colors

internal class PdfTimelineChart(
    private val width: Float,
    private val chart: Chart,
    @property:Deprecated("Use chart instead")
    private val values: List<MeasurementValue.Local>?,
) : PdfDrawable {

    private val height = HEIGHT
    private val padding = PdfSpacing.P_16.points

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
        return if (chart.values.isNotEmpty()) PdfSize(width, height) else PdfSize.Zero
    }

    // TODO: Calculate and format axis and values before
    override fun drawOn(page: PdfPage, position: PdfPosition) {
        if (chart.values.isEmpty()) return

        val values = values ?: return
        drawYAxis(page, position)
        val position = position.copy(x = position.x + Y_AXIS_WIDTH)
        drawXAxis(page, position)
        drawValues(values, page, position)
    }

    private fun drawYAxis(page: PdfPage, position: PdfPosition) {
        val items = chart.yAxis.items

        items.forEach { item ->
            val x = position.x
            val y = getYForValue(item.value, position)

            val labelSize = item.text.getSize()
            val labelPosition = PdfPosition(
                x = x,
                y = y - labelSize.height / 2,
            )
            item.text.drawOn(page, labelPosition)

            val linePosition = PdfPosition(
                x = x + labelSize.width + padding,
                y = y,
            )
            item.line.drawOn(page, linePosition)
        }
    }

    private fun drawXAxis(page: PdfPage, position: PdfPosition) {
        val items = chart.xAxis.items
        val labelCount = items.size
        val axisWidth = page.viewport.right - position.x
        val labelWidth = axisWidth / labelCount
        items.forEachIndexed { index, item ->
            val offset = labelWidth * index
            item.line.drawOn(page, position.copy(x = position.x + offset))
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
        return at.y + height - (value / chart.maxValue) * height
    }

    private companion object {

        const val HEIGHT = 200f
        const val Y_AXIS_WIDTH = 100f
        private const val POINT_RADIUS = 5f
    }
}