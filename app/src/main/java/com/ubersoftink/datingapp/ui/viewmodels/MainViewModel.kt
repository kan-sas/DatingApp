package com.ubersoftink.datingapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ubersoftink.datingapp.data.models.CatResponse
import com.ubersoftink.datingapp.network.CatApiServiceImpl
import com.ubersoftink.datingapp.ui.components.SwipeDirection
import com.ubersoftink.datingapp.ui.screens.main.ProfileCardUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DiscoverUiState(
    val profiles: List<ProfileCardUiModel> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class DiscoverViewModel @Inject constructor(
    private val catApiService: CatApiServiceImpl
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscoverUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadProfiles()
    }

    fun loadProfiles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                // Загружаем 15 картинок котиков и разбиваем их на несколько профилей
                // с разным количеством фото (3, 2, 4, 1...), чтобы протестировать индикатор
                val cats = catApiService.getImages() // Поправь название метода, если в CatApiServiceImpl он называется иначе
                val mockProfiles = buildMockProfilesFromCats(cats)
                _uiState.update {
                    it.copy(
                        profiles = it.profiles + mockProfiles,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Ошибка загрузки анкет"
                    )
                }
            }
        }
    }

    fun onProfileSwiped(profile: ProfileCardUiModel, direction: SwipeDirection) {
        // Удаляем верхний свайпнутый профиль — следующий автоматически выходит на передний план
        _uiState.update { currentState ->
            currentState.copy(
                profiles = currentState.profiles.filterNot { it.id == profile.id }
            )
        }

        // Если осталось меньше 2 анкет, подгружаем следующую пачку в фоне
        if (_uiState.value.profiles.size <= 2 && !_uiState.value.isLoading) {
            loadProfiles()
        }

        // TODO: Здесь позже добавишь отправку лайка/дизлайка на свой бэкенд
    }

    private fun buildMockProfilesFromCats(cats: List<CatResponse>): List<ProfileCardUiModel> {
        if (cats.isEmpty()) return emptyList()

        val sampleNames = listOf(
            Triple("Jessica Parker", 23, "Professional model"),
            Triple("Camila Snow", 25, "Marketer"),
            Triple("Elena Gilbert", 22, "UI/UX Designer"),
            Triple("Sofia Rossi", 24, "Photographer"),
            Triple("Mia Wallace", 26, "Art Director")
        )

        val result = mutableListOf<ProfileCardUiModel>()
        var cursor = 0
        var index = 0
        // Разное количество фотографий у каждого профиля для проверки вертикального индикатора
        val photoCounts = listOf(4, 2, 5, 3, 1)

        while (cursor < cats.size) {
            val count = photoCounts[index % photoCounts.size]
            val chunk = cats.drop(cursor).take(count).map { it.url }
            val (name, age, job) = sampleNames[index % sampleNames.size]

            result.add(
                ProfileCardUiModel(
                    id = "${cats[cursor].id}_$index",
                    name = name,
                    age = age,
                    profession = job,
                    distance = "${(index % 5) + 1} km",
                    photos = chunk
                )
            )
            cursor += count
            index++
        }
        return result
    }
}
