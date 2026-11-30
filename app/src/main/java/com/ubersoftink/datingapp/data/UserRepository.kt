package com.ubersoftink.datingapp.data

import com.ubersoftink.datingapp.data.models.TokenPair
import com.ubersoftink.datingapp.ui.viewmodels.UserLoginState
import com.ubersoftink.datingapp.ui.viewmodels.UserRegistrationState
import com.ubersoftink.datingapp.utils.NetworkResult
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun saveUser(state: UserRegistrationState): Flow<NetworkResult<TokenPair>>
    fun enterUser(firebaseToken: String): Flow<NetworkResult<TokenPair>>
}