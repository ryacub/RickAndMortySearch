package com.example.rickandmortysearch.ui.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.rickandmortysearch.RickAndMortyApp
import com.example.rickandmortysearch.data.CharacterRepository
import com.example.rickandmortysearch.model.Character
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlin.time.Duration.Companion.milliseconds

private const val SEARCH_DEBOUNCE_MS = 300L

@OptIn(
    FlowPreview::class,
    ExperimentalCoroutinesApi::class
)
class SearchViewModel(private val repository: CharacterRepository) : ViewModel() {

    var queryText by mutableStateOf("")
        private set

    var selectedCharacter by mutableStateOf<Character?>(null)
        private set

    private val typedText = MutableStateFlow("")

    val searchQuery: StateFlow<String> = typedText
        .debounce(SEARCH_DEBOUNCE_MS.milliseconds)
        .map { it.trim() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ""
        )

    val characters: Flow<PagingData<Character>> = searchQuery
        .flatMapLatest { query ->
            if (query.isEmpty()) {
                flowOf(PagingData.empty())
            } else {
                repository.search(query)
            }
        }
        .cachedIn(viewModelScope)

    fun onQueryTextChange(text: String) {
        queryText = text
        typedText.value = text
    }

    fun onCharacterClick(character: Character) {
        selectedCharacter = character
    }

    fun onDetailClose() {
        selectedCharacter = null
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as RickAndMortyApp
                SearchViewModel(app.container.characterRepository)
            }
        }
    }
}
