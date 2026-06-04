package com.example.guianavegacion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.guianavegacion.core.navigation.NavigationWrapper
import com.example.guianavegacion.ui.theme.GuianavegacionTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GuianavegacionTheme {
                NavigationWrapper()
            }
        }
    }
}

