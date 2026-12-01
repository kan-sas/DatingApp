package com.ubersoftink.datingapp.ui.screens.main

data class ProfileCardUiModel(
    val id: String,
    val name: String,
    val age: Int,
    val profession: String,
    val distance: String,
    val photos: List<String>
)