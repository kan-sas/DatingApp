package com.ubersoftink.datingapp.ui.viewmodels.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ubersoftink.datingapp.data.UserRepository
import com.ubersoftink.datingapp.utils.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userRepository: UserRepository
): ViewModel() {
    private val _state = MutableStateFlow(UserLoginState())
    val state = _state.asStateFlow()

    private val _loginResult = MutableSharedFlow<NetworkResult<Unit>>()
    val loginResult = _loginResult.asSharedFlow()
    private var isSubmitting = false

    fun loginWithFirebase(firebaseToken: String?) {
        if (firebaseToken.isNullOrBlank() || isSubmitting) return

        viewModelScope.launch {
            isSubmitting = true
            _loginResult.emit(NetworkResult.Loading())

            userRepository.enterUser(firebaseToken).collect { result ->
                when (result) {
                    is NetworkResult.Success -> {
                        isSubmitting = false
                        _loginResult.emit(NetworkResult.Success(Unit))
                    }
                    is NetworkResult.Error -> {
                        isSubmitting = false
                        _loginResult.emit(
                            NetworkResult.Error(
                                data = null,
                                message = result.message ?: "Ошибка входа"
                            )
                        )
                    }
                    is NetworkResult.Loading -> Unit
                }
            }
        }
    }

    fun setPhoneVerificationData(verificationId: String?, phoneNumber: String?){
        _state.update { it.copy(
            verificationId = verificationId,
            phoneNumber = phoneNumber
        ) }
    }
}