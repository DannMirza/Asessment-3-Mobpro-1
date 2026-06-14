package com.danishmaulamirza0026.daftarbelanja.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.danishmaulamirza0026.daftarbelanja.screen.DetailScreen
import com.danishmaulamirza0026.daftarbelanja.screen.MainScreen

@Composable
fun SetupNavGraph(navController: NavHostController = rememberNavController()) =
    NavHost(navController = navController, startDestination = Screen.Home.route) {
            composable(route = Screen.Home.route) {
                MainScreen(navController)
            }
            composable(route = Screen.FormBaru.route) {
                DetailScreen(navController)
            }
            composable(
                route = Screen.FormUbah.route,
                arguments = listOf(navArgument(KEY_ID_ITEM) { type =
                    NavType.StringType })
            ) {navBackStackEntry ->
                val id = navBackStackEntry.arguments?.getString(KEY_ID_ITEM)
                DetailScreen(navController, id)
            }
        }