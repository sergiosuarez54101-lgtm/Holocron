package com.sergio.holocron.ui.navigation


import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sergio.holocron.ui.detalle.DetalleScreen
import com.sergio.holocron.ui.home.HomeScreen
import com.sergio.holocron.ui.peliculas.PeliculasScreen
import com.sergio.holocron.ui.personajes.PersonajesScreen

@Composable
fun HolocronNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {
        composable("home") {
            HomeScreen(
                onIrPersonajes = { navController.navigate("personajes") },
                onIrPeliculas = { navController.navigate("peliculas") }
            )
        }

        composable("personajes") {
            PersonajesScreen(
                onPersonajeClick = { id -> navController.navigate("detalle/$id") },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = "detalle/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: return@composable
            DetalleScreen(
                id = id,
                onVolver = { navController.popBackStack() }
            )
        }

        composable("peliculas") {
            PeliculasScreen(
                onVolver = { navController.popBackStack() }
            )
        }
    }
}