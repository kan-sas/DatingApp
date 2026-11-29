package com.ubersoftink.datingapp.network

import com.ubersoftink.datingapp.data.models.TokenPair
import com.ubersoftink.datingapp.data.models.UserRequestDto

interface AuthService {
    suspend fun login(): TokenPair
    suspend fun register(user: UserRequestDto): TokenPair
    suspend fun refresh(): TokenPair

}