package com.example.rickandmortysearch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.rickandmortysearch.ui.search.SearchScreen
import com.example.rickandmortysearch.ui.theme.RickAndMortySearchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RickAndMortySearchTheme {
                SearchScreen()
            }
        }
    }
}
