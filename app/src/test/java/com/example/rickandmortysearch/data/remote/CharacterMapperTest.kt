package com.example.rickandmortysearch.data.remote

import com.example.rickandmortysearch.data.pageOf
import com.example.rickandmortysearch.model.CharacterStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterMapperTest {

    private fun statusOf(apiStatus: String) =
        pageOf(1, hasNext = false).results.single().copy(status = apiStatus).toCharacter().status

    @Test
    fun `maps every API status ignoring case`() {
        assertEquals(CharacterStatus.Alive, statusOf("Alive"))
        assertEquals(CharacterStatus.Dead, statusOf("Dead"))
        assertEquals(CharacterStatus.Dead, statusOf("DEAD"))
        assertEquals(CharacterStatus.Unknown, statusOf("unknown"))
    }

    @Test
    fun `an unexpected status becomes Unknown`() {
        assertEquals(CharacterStatus.Unknown, statusOf("zombie"))
        assertEquals(CharacterStatus.Unknown, statusOf(""))
    }
}
