package com.ubersoftink.datingapp.data

import android.net.Uri
import android.util.Log
import com.google.gson.Gson
import com.ubersoftink.datingapp.data.local.TokenManager
import com.ubersoftink.datingapp.data.models.LoginDto
import com.ubersoftink.datingapp.data.models.TokenPair
import com.ubersoftink.datingapp.data.models.UserRequestDto
import com.ubersoftink.datingapp.network.AuthService
import com.ubersoftink.datingapp.ui.viewmodels.auth.UserRegistrationState
import com.ubersoftink.datingapp.utils.ImageCompressor
import com.ubersoftink.datingapp.utils.NetworkResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val tokenManager: TokenManager,
    private val authService: AuthService,
    private val imageCompressor: ImageCompressor,
    private val gson: Gson,
) : UserRepository {

    override fun saveUser(state: UserRegistrationState) : Flow<NetworkResult<TokenPair>> = flow{
        val tempFiles = mutableListOf<File>()
        val formattedDate = state.birthDate?.toString()

        try {
            val userDto = UserRequestDto(
                name = state.name,
                lastName = state.lastName,
                birthDate = formattedDate,
                gender = state.selectedGender,
                bio = state.bio,
                verificationId = state.firebaseIdToken
            )
            val userJsonPart = gson.toJson(userDto)
                .toRequestBody("application/json; charset=utf-8".toMediaType())

            val profilePicPart = state.profilePicture?.let { uriString ->
                val compressedFile = imageCompressor.compressToWebP(Uri.parse(uriString))
                compressedFile?.let { file ->
                    tempFiles.add(file)
                    val requestFile = file.asRequestBody("image/webp".toMediaType())
                    MultipartBody.Part.createFormData("profilePicture", file.name, requestFile)
                }
            }
            val tokenPair = authService.register(
                userJson = userJsonPart,
                picture = profilePicPart,
            )

            tokenManager.saveTokens(tokenPair.accessToken, tokenPair.refreshToken)
            emit(NetworkResult.Success(tokenPair))

        } catch (e: Exception) {
            emit(NetworkResult.Error(data = null, message = "Api call failed!\n${e.message}"))
            Log.e("RegTag", "Description: ", e)
        } finally {
            tempFiles.forEach { it.delete() }
        }
    }

    override fun enterUser(firebaseToken: String): Flow<NetworkResult<TokenPair>> = flow {
        kotlin.runCatching {
            authService.login(LoginDto(verificationId = firebaseToken))
        }
            .onSuccess { tokenPair ->
                tokenManager.saveTokens(
                    accessToken = tokenPair.accessToken,
                    refreshToken = tokenPair.refreshToken
                )
                emit(NetworkResult.Success(tokenPair))
            }
            .onFailure { e ->
                emit(NetworkResult.Error(data = null, message = "Login failed!\n${e.message}"))
            }
    }
}