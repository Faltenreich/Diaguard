package com.faltenreich.diaguard.data.seed.query.tag

import androidx.compose.ui.text.intl.Locale
import com.faltenreich.diaguard.localization.FakeLocalization
import kotlin.test.Test
import kotlin.test.assertTrue

class TagSeedQueriesTest {

    private val queries = TagSeedQueries(
        localization = FakeLocalization(Locale("de")),
    )

    @Test
    fun `imports seed`() {
        assertTrue(queries.getAll().isNotEmpty())
    }
}