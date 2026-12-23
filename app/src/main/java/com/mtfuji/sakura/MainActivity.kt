package com.mtfuji.sakura

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mtfuji.sakura.core.ui.theme.PokemonProjectTheme
import com.mtfuji.sakura.navigation.PokemonApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PokemonProjectTheme {
                PokemonApp()
            }
        }
    }
}
