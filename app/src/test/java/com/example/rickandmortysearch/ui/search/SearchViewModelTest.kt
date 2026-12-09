package com.example.rickandmortysearch.ui.search

import androidx.paging.testing.asSnapshot
import com.example.rickandmortysearch.data.CharacterRepository
import com.example.rickandmortysearch.data.FakeCharacterApi
import com.example.rickandmortysearch.data.pageOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val api = FakeCharacterApi { name, _ -> pageOf(1, 2, name = name, hasNext = false) }
    private val viewModel by lazy { SearchViewModel(CharacterRepository(api)) }

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `typing alone does not search`() = runTest {
        viewModel.onQueryTextChange("rick")

        assertEquals("rick", viewModel.queryText)
        assertNull(viewModel.submittedQuery.value)
        assertTrue(api.calls.isEmpty())
    }

    @Test
    fun `blank input is ignored`() = runTest {
        viewModel.onQueryTextChange("   ")
        viewModel.onSearch()

        assertNull(viewModel.submittedQuery.value)
    }

    @Test
    fun `submitting trims the text and loads matching characters`() = runTest {
        viewModel.onQueryTextChange("  rick ")
        viewModel.onSearch()

        val characters = viewModel.characters.asSnapshot()

        assertEquals("rick", viewModel.submittedQuery.value)
        assertEquals(listOf("rick" to 1), api.calls)
        assertEquals(listOf("rick 1", "rick 2"), characters.map { it.name })
    }

    @Test
    fun `a new search replaces the previous results`() = runTest {
        viewModel.onQueryTextChange("rick")
        viewModel.onSearch()
        viewModel.characters.asSnapshot()

        viewModel.onQueryTextChange("morty")
        viewModel.onSearch()
        val characters = viewModel.characters.asSnapshot()

        assertEquals(listOf("morty 1", "morty 2"), characters.map { it.name })
    }
}
