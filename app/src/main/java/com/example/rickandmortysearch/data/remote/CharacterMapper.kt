package com.example.rickandmortysearch.data.remote

import com.example.rickandmortysearch.model.Character
import com.example.rickandmortysearch.model.CharacterStatus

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
