package com.faltenreich.diaguard.log

import app.cash.turbine.test
import com.faltenreich.diaguard.data.entry.Entry
import com.faltenreich.diaguard.data.entry.EntryRepository
import com.faltenreich.diaguard.data.navigation.NavigationEvent
import com.faltenreich.diaguard.data.navigation.NavigationEventBus
import com.faltenreich.diaguard.data.navigation.NavigationTarget
import com.faltenreich.diaguard.datetime.factory.DateTimeFactory
import com.faltenreich.diaguard.test.TestSuite
import kotlinx.coroutines.test.runTest
import org.koin.core.component.inject
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LogViewModelTest : TestSuite(logModule()) {

    private val viewModel: LogViewModel by inject()
    private val navigationEventBus: NavigationEventBus by inject()
    private val entryRepository: EntryRepository by inject()
    private val dateTimeFactory: DateTimeFactory by inject()

    @Test
    fun `push screen when creating entry`() = runTest {
        navigationEventBus.events.test {
            val date = dateTimeFactory.now().date
            viewModel.handleIntent(LogIntent.CreateEntry(date))

            val event = awaitItem()
            assertTrue(event is NavigationEvent.NavigateTo)
            assertTrue(event.target is NavigationTarget.EntryForm)
        }
    }

    @Test
    fun `push screen when opening entry`() = runTest {
        navigationEventBus.events.test {
            val entryId = entryRepository.create(
                Entry.User(
                    dateTime = dateTimeFactory.now(),
                    note = null,
                )
            )
            val entry = entryRepository.getById(entryId)!!
            viewModel.handleIntent(LogIntent.OpenEntry(entry))

            val event = awaitItem()
            assertTrue(event is NavigationEvent.NavigateTo)
            assertTrue(event.target is NavigationTarget.EntryForm)
        }
    }

    @Test
    fun `push screen when opening entry search`() = runTest {
        navigationEventBus.events.test {
            viewModel.handleIntent(LogIntent.OpenEntrySearch(query = ""))

            val event = awaitItem()
            assertTrue(event is NavigationEvent.NavigateTo)
            assertTrue(event.target is NavigationTarget.EntrySearch)
        }
    }

    @Test
    fun `open modal when selecting date`() = runTest {
        viewModel.handleIntent(LogIntent.OpenDatePickerDialog)
        viewModel.state.test {
            assertNotNull(awaitItem().datePickerDialog)
        }
    }
}