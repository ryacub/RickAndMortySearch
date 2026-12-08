package com.example.rickandmortysearch.data.remote

import com.example.rickandmortysearch.model.CharacterStatus
import com.example.rickandmortysearch.model.toCharacter
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CharacterDtosTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `decodes last page with extra fields and maps status`() {
        val body = """
            {
              "info": {"count": 2, "pages": 1, "next": null, "prev": null},
              "results": [
                {"id": 1, "name": "Rick Sanchez", "status": "Alive", "species": "Human",
                 "gender": "Male", "origin": {"name": "Earth (C-137)", "url": ""},
                 "image": "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
                 "episode": ["https://rickandmortyapi.com/api/episode/1"]},
                {"id": 8, "name": "Adjudicator Rick", "status": "unknown", "species": "Human",
                 "image": "https://rickandmortyapi.com/api/character/avatar/8.jpeg"}
              ]
            }
        """.trimIndent()

        val page = json.decodeFromString<CharacterPageDto>(body)
        val characters = page.results.map { it.toCharacter() }

        assertNull(page.info.next)
        assertEquals(listOf(CharacterStatus.Alive, CharacterStatus.Unknown), characters.map { it.status })
        assertEquals("https://rickandmortyapi.com/api/character/avatar/1.jpeg", characters[0].imageUrl)
    }
}
