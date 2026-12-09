package com.example.rickandmortysearch.data

import com.example.rickandmortysearch.data.remote.CharacterApi
import com.example.rickandmortysearch.data.remote.CharacterDto
import com.example.rickandmortysearch.data.remote.CharacterPageDto
import com.example.rickandmortysearch.data.remote.OriginDto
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
    results = ids.map {
        CharacterDto(
            id = it,
            name = "$name $it",
            status = "Alive",
            species = "Human",
            type = "",
            origin = OriginDto("Earth"),
            image = "https://img/$it.jpeg",
            created = "2017-11-04T18:48:46.250Z",
        )
    },
)
