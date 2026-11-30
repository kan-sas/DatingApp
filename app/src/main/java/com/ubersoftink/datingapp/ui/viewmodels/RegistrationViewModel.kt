package com.ubersoftink.datingapp.ui.viewmodels

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ubersoftink.datingapp.data.UserRepository
import com.ubersoftink.datingapp.ui.viewmodels.UserRegistrationState
import com.ubersoftink.datingapp.utils.NetworkResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val userRepository: UserRepository
): ViewModel() {
    private val _state = MutableStateFlow(UserRegistrationState())
    val state = _state.asStateFlow()

    private val _registrationResult = MutableSharedFlow<NetworkResult<Unit>>()
    val registrationResult = _registrationResult.asSharedFlow()
    private var isSubmitting = false

    fun submitRegistration() {
        if (isSubmitting) return

        viewModelScope.launch {
            isSubmitting = true
            _registrationResult.emit(NetworkResult.Loading())

            userRepository.saveUser(_state.value).collect { result ->
                when (result) {
                    is NetworkResult.Success -> {
                        isSubmitting = false
                        _registrationResult.emit(NetworkResult.Success(Unit))
                    }
                    is NetworkResult.Error -> {
                        isSubmitting = false
                        _registrationResult.emit(
                            NetworkResult.Error(
                                data = null,
                                message = result.message ?: "Registration Failed"
                            )
                        )
                    }
                    is NetworkResult.Loading -> Unit
                }
            }
        }
    }

    fun isNameFieldFilled(){
        if (_state.value.name.isEmpty() || _state.value.lastName.isEmpty()){
            _state.update { it.copy(
                showWarning = true
            ) }
        }else if(!_state.value.name.isEmpty() && !_state.value.lastName.isEmpty()){
            _state.update { it.copy(
                buttonIsClickable = true
            ) }
        }
    }

    fun setFirebaseToken(firebaseIdToken: String?){
        _state.update { it.copy(
            firebaseIdToken = firebaseIdToken
        ) }
    }

    fun setPhoneVerificationData(verificationId: String?, phoneNumber: String?){
        _state.update { it.copy(
            verificationId = verificationId,
            phoneNumber = phoneNumber
        ) }
    }

    fun firstNameChanged(name: String){
        _state.update { it.copy(
            name = name
        ) }
    }

    fun lastNameChanged(lastName: String){
        _state.update { it.copy(
            lastName = lastName
        ) }
    }

    fun onProfilePictureSelected(uri: Uri?) {
        _state.update { it.copy(
            profilePicture = uri?.toString()
        ) }
    }

    fun saveBirthDate(birthDate: LocalDate?){
        _state.update { it.copy(
            birthDate = birthDate
        ) }
    }

    fun onGenderSelected(gender: String){
        _state.update { it.copy(
            selectedGender = gender
        ) }
    }

    fun updateInterests(interest: String) {
        _state.update { currentState ->
            val updatedList = if (currentState.bio.contains(interest)) {
                currentState.bio - interest
            } else {
                currentState.bio + interest
            }

            currentState.copy(
                bio = updatedList
            )
        }
    }
}