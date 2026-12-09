package com.example.rickandmortysearch

import com.example.rickandmortysearch.data.CharacterRepository
import com.example.rickandmortysearch.data.remote.CharacterApi
import com.example.rickandmortysearch.data.remote.RateLimitInterceptor
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import java.io.File

private const val BASE_URL = "https://rickandmortyapi.com/api/"
private const val API_CACHE_SIZE_BYTES = 10L * 1024 * 1024

class AppContainer(private val cacheDir: File) {

    private val json = Json { ignoreUnknownKeys = true }

    val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(RateLimitInterceptor())
            .build()
    }

    private val characterApi: CharacterApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(
                httpClient.newBuilder()
                    .cache(Cache(cacheDir.resolve("api"), API_CACHE_SIZE_BYTES))
                    .build()
            )
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create()
    }

    val characterRepository: CharacterRepository by lazy { CharacterRepository(characterApi) }
}
