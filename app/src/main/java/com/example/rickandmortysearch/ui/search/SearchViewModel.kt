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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest

class SearchViewModel(private val repository: CharacterRepository) : ViewModel() {

    var queryText by mutableStateOf("")
        private set

    private val _submittedQuery = MutableStateFlow<String?>(null)
    val submittedQuery: StateFlow<String?> = _submittedQuery.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val characters: Flow<PagingData<Character>> = _submittedQuery
        .filterNotNull()
        .flatMapLatest { repository.search(it) }
        .cachedIn(viewModelScope)

    fun onQueryTextChange(text: String) {
        queryText = text
    }

    fun onSearch() {
        val query = queryText.trim()
        if (query.isNotEmpty()) _submittedQuery.value = query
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
