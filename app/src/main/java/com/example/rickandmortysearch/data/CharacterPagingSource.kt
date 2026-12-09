package com.example.rickandmortysearch.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.rickandmortysearch.data.remote.CharacterApi
import com.example.rickandmortysearch.model.Character
import com.example.rickandmortysearch.model.toCharacter
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

private const val FIRST_PAGE = 1

class CharacterPagingSource(
    private val api: CharacterApi,
    private val query: String,
) : PagingSource<Int, Character>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Character> {
        val page = params.key ?: FIRST_PAGE
        return try {
            val response = api.searchCharacters(name = query, page = page)
            LoadResult.Page(
                data = response.results.map { it.toCharacter() },
                prevKey = if (page == FIRST_PAGE) null else page - 1,
                nextKey = if (response.info.next != null) page + 1 else null,
            )
        } catch (e: HttpException) {
            // The API answers "no matches" and "page past the end" with 404.
            if (e.code() == 404) {
                LoadResult.Page(data = emptyList(), prevKey = null, nextKey = null)
            } else {
                LoadResult.Error(e)
            }
        } catch (e: IOException) {
            LoadResult.Error(e)
        } catch (e: SerializationException) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Character>): Int? =
        state.anchorPosition?.let { anchor ->
            val page = state.closestPageToPosition(anchor)
            page?.prevKey?.plus(1) ?: page?.nextKey?.minus(1)
        }
}
