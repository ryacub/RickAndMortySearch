package com.example.rickandmortysearch.data

import androidx.paging.PagingConfig
import androidx.paging.PagingSource.LoadResult
import androidx.paging.testing.TestPager
import com.example.rickandmortysearch.data.remote.CharacterApi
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
            Character(
                id = 1,
                name = "Rick 1",
                status = CharacterStatus.Alive,
                species = "Human",
                type = "",
                origin = "Earth",
                imageUrl = "https://img/1.jpeg",
                created = "2017-11-04T18:48:46.250Z",
            ),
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
    fun `404 on a later page ends paging without an error`() = runTest {
        val api = FakeCharacterApi { _, page ->
            if (page == 1) pageOf(1, 2, hasNext = true) else throw httpError(404)
        }
        val pager = pagerFor(api)

        pager.refresh()
        val second = pager.append() as LoadResult.Page

        assertEquals(listOf("rick" to 1, "rick" to 2), api.calls)
        assertTrue(second.data.isEmpty())
        assertNull(second.nextKey)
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
