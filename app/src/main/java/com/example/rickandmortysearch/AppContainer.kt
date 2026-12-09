package com.example.rickandmortysearch

import com.example.rickandmortysearch.data.CharacterRepository
import com.example.rickandmortysearch.data.remote.CharacterApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create

private const val BASE_URL = "https://rickandmortyapi.com/api/"

class AppContainer {

    private val json = Json { ignoreUnknownKeys = true }

    private val characterApi: CharacterApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create()
    }

    val characterRepository: CharacterRepository by lazy { CharacterRepository(characterApi) }
}
