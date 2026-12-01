package com.ubersoftink.datingapp.ui.screens.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ubersoftink.datingapp.ui.screens.ErrorScreen
import com.ubersoftink.datingapp.ui.screens.LoadingScreen
import com.ubersoftink.datingapp.ui.viewmodels.CatsListViewModel
import com.ubersoftink.datingapp.ui.viewmodels.DiscoverViewModel

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    viewModel: DiscoverViewModel = hiltViewModel()
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        when {
            uiState.isLoading -> {
                LoadingScreen()
            }
            uiState.error != null -> {
                ErrorScreen(uiState.error.toString())
            }
            else -> {
                MainScreenContent(
                    modifier = modifier,
                    onBackClick = onBackClick,
                    profiles = uiState.profiles,
                    isLoading = uiState.isLoading,
                    onSwipeProfile = viewModel::onProfileSwiped
                )
            }
        }
    }
}