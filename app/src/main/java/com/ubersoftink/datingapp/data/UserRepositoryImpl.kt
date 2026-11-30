package com.ubersoftink.datingapp.data

import android.util.Log
import com.ubersoftink.datingapp.data.local.TokenManager
import com.ubersoftink.datingapp.data.models.FirebaseLoginRequestDto
import com.ubersoftink.datingapp.data.models.TokenPair
import com.ubersoftink.datingapp.data.models.UserRequestDto
import com.ubersoftink.datingapp.network.AuthService
import com.ubersoftink.datingapp.ui.viewmodels.UserRegistrationState
import com.ubersoftink.datingapp.utils.NetworkResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val tokenManager: TokenManager,
    private val authService: AuthService
) : UserRepository {

    override fun saveUser(state: UserRegistrationState) : Flow<NetworkResult<TokenPair>> = flow{
        val formattedDate = state.birthDate?.toString()

        val userDto = UserRequestDto(
            name = state.name,
            lastName = state.lastName,
            birthDate = formattedDate,
            gender = state.selectedGender,
            bio = state.bio,
            pictures = state.photos,
            verificationId = state.firebaseIdToken,
            profilePictureUrl = state.profilePicture
        )

        kotlin.runCatching {
            authService.register(userDto)
        }
            .onSuccess { tokenPair ->
                tokenManager.saveTokens(
                    tokenPair.accessToken,
                    tokenPair.refreshToken
                )
                emit(NetworkResult.Success(tokenPair)) }
            .onFailure { e ->
                emit(NetworkResult.Error(data = null, message = "Api call failed!\n${e}"))
                Log.e("RegTag", "Description: ", e)
            }
    }

    override fun enterUser(firebaseToken: String): Flow<NetworkResult<TokenPair>> = flow {
        kotlin.runCatching {
            authService.login(FirebaseLoginRequestDto(verificationId = firebaseToken))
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