package com.ubersoftink.datingapp.network

import com.ubersoftink.datingapp.data.models.LoginDto
import com.ubersoftink.datingapp.data.models.TokenPair
import com.ubersoftink.datingapp.data.models.UserRequestDto
import okhttp3.MultipartBody
import okhttp3.RequestBody

interface AuthService {
    suspend fun login(request: LoginDto): TokenPair
    suspend fun register(
        userJson: RequestBody,
        picture: MultipartBody.Part?
    ): TokenPair
}