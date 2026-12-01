package com.ubersoftink.datingapp.ui.viewmodels.auth

data class OtpState(
    val code : List<Int?> = (1..6).map { null },
    val focusedIndex: Int? = 0,
    val isValid: Boolean? = null,
    val verificationId: String? = "",
    val currentTime: Long = 0,
    val firebaseIdToken: String? = null
)
