package com.ubersoftink.datingapp.network

import com.ubersoftink.datingapp.data.models.FirebaseLoginRequestDto
import com.ubersoftink.datingapp.data.models.TokenPair
import com.ubersoftink.datingapp.data.models.UserRequestDto

interface AuthService {
    suspend fun login(request: FirebaseLoginRequestDto): TokenPair
    suspend fun register(user: UserRequestDto): TokenPair
}