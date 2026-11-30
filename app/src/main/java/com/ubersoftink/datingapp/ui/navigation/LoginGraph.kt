package com.ubersoftink.datingapp.ui.navigation

import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.ubersoftink.datingapp.ui.screens.code.CodeVerificationScreen
import com.ubersoftink.datingapp.ui.screens.number.NumberScreen
import com.ubersoftink.datingapp.ui.screens.signup.SignInScreen
import com.ubersoftink.datingapp.ui.viewmodels.LoginViewModel
import com.ubersoftink.datingapp.utils.NetworkResult

fun NavGraphBuilder.loginGraph(navController: NavHostController){
    navigation(
        startDestination = Routes.LOGIN_NUMBER_ENTER,
        route = Graph.AUTHENTICATION
    ){
        composable(route = Routes.SIGN_IN){
            SignInScreen(
                enterByPhoneNumberButton = {
                    navController.navigate(Routes.LOGIN_NUMBER_ENTER)
                }
            )
        }
        composable(route = Routes.LOGIN_NUMBER_ENTER) { backStackEntry ->
            val sharedViewModel = backStackEntry.sharedViewModel<LoginViewModel>(navController)

            NumberScreen(
                onContinueButton = { verificationId, phoneNumber ->
                    sharedViewModel.setPhoneVerificationData(verificationId, phoneNumber)
                    navController.navigate(Routes.LOGIN_VERIFICATION_SCREEN)},
            )
        }
        composable(route = Routes.LOGIN_VERIFICATION_SCREEN) { backStackEntry ->
            val sharedViewModel = backStackEntry.sharedViewModel<LoginViewModel>(navController)
            val loginState by sharedViewModel.state.collectAsStateWithLifecycle()
            val context = LocalContext.current

            CodeVerificationScreen(
                verificationId = loginState.verificationId,
                phoneNumber = loginState.phoneNumber,
                navigateUp = {
                    navController.popBackStack()
                },
                onVerified = { firebaseToken ->
                    sharedViewModel.loginWithFirebase(firebaseToken)
                }
            )

            LaunchedEffect(Unit) {
                sharedViewModel.loginResult.collect { result ->
                    when(result){
                        is NetworkResult.Success -> {
                            navController.navigate(Graph.MAIN) {
                                popUpTo(Routes.ON_BOARDING) { inclusive = true }
                            }
                        }
                        is NetworkResult.Error -> {
                            //Переделать на экран ошибки
                            Toast.makeText(
                                context,
                                result.message ?: "Error",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        is NetworkResult.Loading -> {
                            //Экран загрузки
                        }
                    }
                }
            }
        }
    }
}