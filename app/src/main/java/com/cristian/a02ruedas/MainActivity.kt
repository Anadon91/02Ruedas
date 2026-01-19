package com.cristian.a02ruedas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cristian.a02ruedas.data.NetworkModule
import com.cristian.a02ruedas.ui.theme._02RuedasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            _02RuedasTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {

    // Controlador de navegación entre pantallas
    val navController = rememberNavController()

    // Indicamos que la primera pantalla SIEMPRE será Register
    val startDestination = "register"

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        // -------- PANTALLA DE REGISTRO (PRIMERA) --------
        composable("register") {
            RegisterScreen(
                onGoToLogin = {
                    navController.navigate("login")
                },
                onRegisterSuccess = {
                    navController.navigate("login") {
                        popUpTo("register") { inclusive = true }
                    }
                }

            )
        }

        // -------- PANTALLA DE LOGIN --------
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onBack = {
                    navController.navigate("register") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        // -------- PANTALLA PRINCIPAL --------
        composable("home") {
            HomeScreen(
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onCreateRoute = {
                    navController.navigate("createRoute")
                },
                onGoToProfile = {
                    navController.navigate("profile")},
                    onRouteClick = { id -> navController.navigate("routeDetail/$id")
                    }

            )
        }
        // -------- PANTALLA CREAR RUTA --------
        composable("createRoute") {
            CreateRouteScreen(
                onBack = {
                    navController.popBackStack() // volver atrás
                }
            )
        }

        composable("profile") {
            ProfileScreen(
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        // -------- PANTALLA DETALLE RUTA --------
        composable("routeDetail/{id}") { backStack ->
            val id = backStack.arguments?.getString("id")!!.toLong()
            RouteDetailScreen(
                routeId = id,
                onBack = { navController.popBackStack() }
            )
        }




    }

}
