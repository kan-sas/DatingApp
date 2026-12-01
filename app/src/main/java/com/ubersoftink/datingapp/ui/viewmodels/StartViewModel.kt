package com.ubersoftink.datingapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.ubersoftink.datingapp.data.local.TokenManager
import com.ubersoftink.datingapp.ui.navigation.Graph
import com.ubersoftink.datingapp.ui.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class StartViewModel @Inject constructor(
    tokenManager: TokenManager
) : ViewModel(){
    val startDestination: String = if (tokenManager.hasValidSession()) {
        Graph.MAIN
    } else {
        Routes.ON_BOARDING
    }
}