package com.example.rickandmortysearch.data

import androidx.paging.PagingConfig
import androidx.paging.PagingSource.LoadResult
import androidx.paging.testing.TestPager
import com.example.rickandmortysearch.data.remote.CharacterApi
import com.example.rickandmortysearch.data.remote.CharacterDto
import com.example.rickandmortysearch.data.remote.CharacterPageDto
import com.example.rickandmortysearch.data.remote.PageInfoDto
import com.example.rickandmortysearch.model.Character
import com.example.rickandmortysearch.model.CharacterStatus
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class CharacterPagingSourceTest {

    private class FakeCharacterApi(
        private val respond: (name: String, page: Int) -> CharacterPageDto,
    ) : CharacterApi {
        val calls = mutableListOf<Pair<String, Int>>()

        override suspend fun searchCharacters(name: String, page: Int): CharacterPageDto {
            calls += name to page
            return respond(name, page)
        }
    }

    private fun pageOf(vararg ids: Int, hasNext: Boolean) = CharacterPageDto(
        info = PageInfoDto(count = 99, pages = 5, next = if (hasNext) "next" else null, prev = null),
        results = ids.map { CharacterDto(it, "Rick $it", "Alive", "Human", "https://img/$it.jpeg") },
    )

    private fun httpError(code: Int) = HttpException(
        Response.error<Any>(code, """{"error":"There is nothing here"}""".toResponseBody()),
    )

    private fun pagerFor(api: CharacterApi) =
        TestPager(PagingConfig(pageSize = 20), CharacterPagingSource(api, query = "rick"))

    @Test
    fun `first page maps results and points at page 2`() = runTest {
        val api = FakeCharacterApi { _, _ -> pageOf(1, 2, hasNext = true) }

        val result = pagerFor(api).refresh() as LoadResult.Page

        assertEquals(listOf("rick" to 1), api.calls)
        assertEquals(
            Character(1, "Rick 1", CharacterStatus.Alive, "Human", "https://img/1.jpeg"),
            result.data.first(),
        )
        assertNull(result.prevKey)
        assertEquals(2, result.nextKey)
    }

    @Test
    fun `appending requests the next page and stops on the last one`() = runTest {
        val api = FakeCharacterApi { _, page -> pageOf(page * 10, hasNext = page < 2) }
        val pager = pagerFor(api)

        pager.refresh()
        val second = pager.append() as LoadResult.Page

        assertEquals(listOf("rick" to 1, "rick" to 2), api.calls)
        assertEquals(1, second.prevKey)
        assertNull(second.nextKey)
    }

    @Test
    fun `404 becomes an empty page instead of an error`() = runTest {
        val api = FakeCharacterApi { _, _ -> throw httpError(404) }

        val result = pagerFor(api).refresh() as LoadResult.Page

        assertTrue(result.data.isEmpty())
        assertNull(result.nextKey)
    }

    @Test
    fun `server error becomes an error result`() = runTest {
        val error = httpError(500)
        val api = FakeCharacterApi { _, _ -> throw error }

        val result = pagerFor(api).refresh() as LoadResult.Error

        assertSame(error, result.throwable)
    }

    @Test
    fun `network failure becomes an error result`() = runTest {
        val error = IOException("offline")
        val api = FakeCharacterApi { _, _ -> throw error }

        val result = pagerFor(api).refresh() as LoadResult.Error

        assertSame(error, result.throwable)
    }

    @Test
    fun `malformed body becomes an error result`() = runTest {
        val error = SerializationException("bad json")
        val api = FakeCharacterApi { _, _ -> throw error }

        val result = pagerFor(api).refresh() as LoadResult.Error

        assertSame(error, result.throwable)
    }
}
