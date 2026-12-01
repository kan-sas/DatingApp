package com.ubersoftink.datingapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ubersoftink.datingapp.ui.screens.CatsListScreen
import com.ubersoftink.datingapp.ui.screens.OnBoardingScreen
import com.ubersoftink.datingapp.ui.viewmodels.StartViewModel

@Composable
fun AppNavGraph(
    startViewModel: StartViewModel = hiltViewModel()
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startViewModel.startDestination
    ) {
        composable(route = Routes.CATS_LIST) {
            CatsListScreen()
        }
        composable(route = Routes.ON_BOARDING) {
            OnBoardingScreen(
                onCreateAccountButton = {
                    navController.navigate(Graph.REGISTRATION)
                                        },
                onNavigateToAuth = {
                    navController.navigate(Graph.AUTHENTICATION)
                }
            )
        }

        loginGraph(navController)

        registrationGraph(navController)

        mainGraph(navController)
    }
}