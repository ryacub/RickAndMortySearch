package com.example.rickandmortysearch.model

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
