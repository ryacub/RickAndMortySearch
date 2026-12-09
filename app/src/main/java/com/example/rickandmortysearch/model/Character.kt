package com.example.rickandmortysearch.model

import com.example.rickandmortysearch.data.remote.CharacterDto

data class Character(
    val id: Int,
    val name: String,
    val status: CharacterStatus,
    val species: String,
    val type: String,
    val origin: String,
    val imageUrl: String,
    val created: String,
)

enum class CharacterStatus { Alive, Dead, Unknown }

fun CharacterDto.toCharacter() = Character(
    id = id,
    name = name,
    status = when (status.lowercase()) {
        "alive" -> CharacterStatus.Alive
        "dead" -> CharacterStatus.Dead
        else -> CharacterStatus.Unknown
    },
    species = species,
    type = type,
    origin = origin.name,
    imageUrl = image,
    created = created,
)
