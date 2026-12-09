package com.example.rickandmortysearch.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.rickandmortysearch.data.remote.CharacterApi
import com.example.rickandmortysearch.model.Character
import kotlinx.coroutines.flow.Flow

private const val API_PAGE_SIZE = 20

class CharacterRepository(private val api: CharacterApi) {

    fun search(query: String): Flow<PagingData<Character>> =
        Pager(
            config = PagingConfig(pageSize = API_PAGE_SIZE, enablePlaceholders = false),
            pagingSourceFactory = { CharacterPagingSource(api, query) },
        ).flow
}
