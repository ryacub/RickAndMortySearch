package com.example.rickandmortysearch.data

import com.example.rickandmortysearch.data.remote.CharacterApi
import com.example.rickandmortysearch.data.remote.CharacterDto
import com.example.rickandmortysearch.data.remote.CharacterPageDto
import com.example.rickandmortysearch.data.remote.PageInfoDto

class FakeCharacterApi(
    private val respond: (name: String, page: Int) -> CharacterPageDto,
) : CharacterApi {
    val calls = mutableListOf<Pair<String, Int>>()

    override suspend fun searchCharacters(name: String, page: Int): CharacterPageDto {
        calls += name to page
        return respond(name, page)
    }
}

fun pageOf(vararg ids: Int, name: String = "Rick", hasNext: Boolean) = CharacterPageDto(
    info = PageInfoDto(count = 99, pages = 5, next = if (hasNext) "next" else null, prev = null),
    results = ids.map { CharacterDto(it, "$name $it", "Alive", "Human", "https://img/$it.jpeg") },
)
