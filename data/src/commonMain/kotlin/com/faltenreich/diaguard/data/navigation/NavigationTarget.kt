package com.faltenreich.diaguard.data.navigation

import androidx.navigation3.runtime.NavKey
import com.faltenreich.diaguard.datetime.DateTime
import kotlinx.serialization.Serializable

@Serializable
sealed interface NavigationTarget : NavKey {

    @Serializable
    data object Dashboard : NavigationTarget

    @Serializable
    data class EntryForm(
        val entryId: Long = -1L,
        val dateTime: DateTime? = null,
        val foodId: Long = -1L,
    ) : NavigationTarget

    @Serializable
    data class EntrySearch(val query: String = "") : NavigationTarget

    @Serializable
    data object ExportForm : NavigationTarget

    @Serializable
    data object ExportHistory : NavigationTarget

    @Serializable
    data class FoodForm(val foodId: Long = -1L) : NavigationTarget

    @Serializable
    data class FoodEatenList(val foodId: Long) : NavigationTarget

    @Serializable
    data class FoodSearch(val mode: Mode) : NavigationTarget {

        enum class Mode {
            STROLL,
            FIND,
        }
    }

    @Serializable
    data object FoodPreferenceList : NavigationTarget

    @Serializable
    data object LicenseList : NavigationTarget

    @Serializable
    data object Log : NavigationTarget

    @Serializable
    data class MeasurementCategoryForm(val categoryId: Long = -1L) : NavigationTarget

    @Serializable
    data object MeasurementCategoryList : NavigationTarget

    @Serializable
    data class MeasurementPropertyForm(
        val categoryId: Long,
        val propertyId: Long? = -1L,
    ) : NavigationTarget

    @Serializable
    data class MeasurementUnitList(val mode: Mode) : NavigationTarget {

        enum class Mode {
            STROLL,
            FIND,
        }
    }

    @Serializable
    data object OverviewPreferenceList : NavigationTarget

    @Serializable
    data object ReadBackupForm : NavigationTarget

    @Serializable
    data object Statistic : NavigationTarget

    @Serializable
    data class TagDetail(val tagId: Long) : NavigationTarget

    @Serializable
    data object TagList : NavigationTarget

    @Serializable
    data object Timeline : NavigationTarget

    @Serializable
    data object WriteBackupForm : NavigationTarget
}