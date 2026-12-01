package com.ubersoftink.datingapp.network

import com.ubersoftink.datingapp.data.models.LoginDto
import com.ubersoftink.datingapp.data.models.TokenPair
import com.ubersoftink.datingapp.data.models.UserRequestDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

private const val REGISTRATION = "/auth/register"
private const val LOGIN = "/auth/login"

interface AuthServiceImpl: AuthService {

    @Multipart
    @POST(REGISTRATION)
    override suspend fun register(
        @Part("user") userJson: RequestBody,
        @Part picture: MultipartBody.Part?
    ): TokenPair

    @POST(LOGIN)
    override suspend fun login(
        @Body request: LoginDto
    ): TokenPair
}