package com.example.guianavegacion.core.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.evaluaciondocente.HomeScreen
import com.example.guianavegacion.EvaluacionViewModel
import com.example.guianavegacion.ResultadoScreen


@Composable
fun NavigationWrapper() {
    val navController = rememberNavController()
    val viewModel: EvaluacionViewModel = viewModel()

    NavHost(navController = navController, startDestination = Home) {
        composable<Home> {
            HomeScreen(
                viewModel = viewModel,
                navigateToResultados = {
                    navController.navigate(Resultados)
                }
            )
        }
        composable<Resultados> {
            ResultadoScreen(
                viewModel = viewModel,
                navigateBack = {
                    navController.navigate(Home) {
                        popUpTo<Home> { inclusive = false }
                    }
                }
            )
        }
    }

}

