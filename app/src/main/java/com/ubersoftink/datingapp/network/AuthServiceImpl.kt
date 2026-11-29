package com.ubersoftink.datingapp.network

import com.ubersoftink.datingapp.data.models.TokenPair
import com.ubersoftink.datingapp.data.models.UserRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

private const val REGISTRATION = "/auth/register"

interface AuthServiceImpl: AuthService {

    @POST(REGISTRATION)
    override suspend fun register(
        @Body user: UserRequestDto
    ): TokenPair
}