package com.ubersoftink.datingapp.ui.viewmodels.auth

import java.time.LocalDate

data class UserRegistrationState(
    val name: String = "",
    val lastName: String = "",
    val birthDate: LocalDate? = null,
    val selectedGender: String? = null,
    val bio: List<String> = emptyList(),
    val profilePicture: String? = null,
    val phoneNumber: String? = "",
    val verificationId: String? = "",
    val showWarning: Boolean = false,
    val buttonIsClickable: Boolean = false,
    val firebaseIdToken: String? = null
)