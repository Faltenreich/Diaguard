package com.faltenreich.diaguard.export.pdf.timeline

import com.faltenreich.diaguard.datetime.DateTime
import com.faltenreich.diaguard.datetime.DateTimeConstants
import com.faltenreich.diaguard.datetime.Time
import com.faltenreich.diaguard.export.pdf.PdfSpacing
import com.faltenreich.diaguard.persistence.pdf.PdfDrawable
import com.faltenreich.diaguard.persistence.pdf.PdfPage
import com.faltenreich.diaguard.persistence.pdf.PdfPosition
import com.faltenreich.diaguard.persistence.pdf.PdfSize

internal class PdfTimelineChart(
    private val width: Float,
    private val chart: Chart,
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

    override fun drawOn(page: PdfPage, position: PdfPosition) {
        if (chart.values.isEmpty()) return
        drawYAxis(page, position)
        val position = position.copy(x = position.x + Y_AXIS_WIDTH)
        drawXAxis(page, position)
        drawValues(page, position)
    }

    private fun drawYAxis(page: PdfPage, position: PdfPosition) {
        chart.yAxis.items.forEach { item ->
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
        page: PdfPage,
        position: PdfPosition
    ) {
        chart.values.forEach { value ->
            val position = PdfPosition(
                x = getXForTime(value.dateTime.time, position),
                y = getYForValue(value.value, position),
            )
            value.drawable.drawOn(page, position)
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
    }
}