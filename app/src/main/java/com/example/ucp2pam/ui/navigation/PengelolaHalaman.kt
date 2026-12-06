package com.example.ucp2pam.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam.TernakApplication
import com.example.ucp2pam.ui.view.DetailScreen
import com.example.ucp2pam.ui.view.FormKatalogScreen
import com.example.ucp2pam.ui.view.HomeScreen
import com.example.ucp2pam.ui.view.LoginScreen

sealed class Destinasi(val route: String) {
    object Login : Destinasi("login")
    object Home : Destinasi("home")
    object Detail : Destinasi("detail/{hewanId}") {
        fun createRoute(hewanId: Int) = "detail/$hewanId"
    }
    object Form : Destinasi("form?hewanId={hewanId}") {
        fun createRoute(hewanId: Int? = null) =
            if (hewanId != null) "form?hewanId=$hewanId" else "form?hewanId=-1"
    }
}

@Composable
fun PengelolaHalaman(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val app = context.applicationContext as TernakApplication
    val token by app.container.ternakRepository.tokenFlow.collectAsState(initial = "")

    // Tunggu pembacaan DataStore selesai sebelum menentukan rute awal
    if (token == "") return

    val startDestination = if (!token.isNullOrBlank()) {
        Destinasi.Home.route
    } else {
        Destinasi.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Destinasi.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Destinasi.Home.route) {
                        popUpTo(Destinasi.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Destinasi.Home.route) {
            HomeScreen(
                onAddClick = {
                    navController.navigate(Destinasi.Form.createRoute())
                },
                onDetailClick = { hewanId ->
                    navController.navigate(Destinasi.Detail.createRoute(hewanId))
                },
                onLogoutSuccess = {
                    navController.navigate(Destinasi.Login.route) {
                        popUpTo(Destinasi.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Destinasi.Detail.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) {
            DetailScreen(
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { hewanId ->
                    navController.navigate(Destinasi.Form.createRoute(hewanId))
                }
            )
        }

        composable(
            route = Destinasi.Form.route,
            arguments = listOf(
                navArgument("hewanId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) {
            FormKatalogScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}