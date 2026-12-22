package com.faltenreich.diaguard.measurement.category.form

sealed interface MeasurementCategoryFormEvent {

    data object ShowError : MeasurementCategoryFormEvent
}