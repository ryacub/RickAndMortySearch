package com.example.rickandmortysearch.ui.search

import androidx.paging.testing.asSnapshot
import com.example.rickandmortysearch.data.CharacterRepository
import com.example.rickandmortysearch.data.FakeCharacterApi
import com.example.rickandmortysearch.data.pageOf
import com.example.rickandmortysearch.model.Character
import com.example.rickandmortysearch.model.CharacterStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds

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
    fun `typing searches the trimmed text after the debounce`() = runTest {
        viewModel.onQueryTextChange("  rick ")
        advanceTimeBy(299.milliseconds)
        assertEquals("", viewModel.searchQuery.value)

        advanceUntilIdle()
        val characters = viewModel.characters.asSnapshot()

        assertEquals("  rick ", viewModel.queryText)
        assertEquals("rick", viewModel.searchQuery.value)
        assertEquals(listOf("rick" to 1), api.calls)
        assertEquals(listOf("rick 1", "rick 2"), characters.map { it.name })
    }

    @Test
    fun `fast typing only searches the final text`() = runTest {
        viewModel.onQueryTextChange("r")
        advanceTimeBy(100.milliseconds)
        viewModel.onQueryTextChange("ri")
        advanceTimeBy(100.milliseconds)
        viewModel.onQueryTextChange("rick")
        advanceUntilIdle()
        viewModel.characters.asSnapshot()

        assertEquals(listOf("rick" to 1), api.calls)
    }

    @Test
    fun `blank text does not search`() = runTest {
        viewModel.onQueryTextChange("   ")
        advanceUntilIdle()

        assertEquals("", viewModel.searchQuery.value)
        assertTrue(api.calls.isEmpty())
    }

    @Test
    fun `clearing the text goes back to the empty query without searching`() = runTest {
        viewModel.onQueryTextChange("rick")
        advanceUntilIdle()
        viewModel.characters.asSnapshot()

        viewModel.onQueryTextChange("")
        advanceUntilIdle()

        assertEquals("", viewModel.searchQuery.value)
        assertEquals(listOf("rick" to 1), api.calls)
    }

    @Test
    fun `clicking a character opens it and closing clears it`() {
        val character = Character(
            id = 1,
            name = "Rick Sanchez",
            status = CharacterStatus.Alive,
            species = "Human",
            type = "",
            origin = "Earth (C-137)",
            imageUrl = "https://img/1.jpeg",
            created = "2017-11-04T18:48:46.250Z",
        )
        assertNull(viewModel.selectedCharacter)

        viewModel.onCharacterClick(character)
        assertEquals(character, viewModel.selectedCharacter)

        viewModel.onDetailClose()
        assertNull(viewModel.selectedCharacter)
    }

    @Test
    fun `changing the text replaces the previous results`() = runTest {
        viewModel.onQueryTextChange("rick")
        advanceUntilIdle()
        viewModel.characters.asSnapshot()

        viewModel.onQueryTextChange("morty")
        advanceUntilIdle()
        val characters = viewModel.characters.asSnapshot()

        assertEquals(listOf("morty 1", "morty 2"), characters.map { it.name })
    }
}
