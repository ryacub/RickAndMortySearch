package com.example.rickandmortysearch.model

import com.example.rickandmortysearch.data.remote.CharacterDto

data class Character(
    val id: Int,
    val name: String,
    val status: CharacterStatus,
    val species: String,
    val imageUrl: String,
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
    imageUrl = image,
)
