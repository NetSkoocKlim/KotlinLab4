package com.example.kotlinlab4.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.kotlinlab4.data.local.LocalDataProvider
import com.example.kotlinlab4.data.model.Category
import com.example.kotlinlab4.data.model.Place

enum class AppLanguage {
    SYSTEM,
    ENGLISH,
    RUSSIAN,
}

data class SettingsUiState(
    val notificationsEnabled: Boolean = true,
    val darkThemeEnabled: Boolean = false,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
)

class CityViewModel : ViewModel() {
    val categories: List<Category> = LocalDataProvider.categories
    val places: List<Place> = LocalDataProvider.places

    var settingsUiState by mutableStateOf(SettingsUiState())
        private set

    fun getCategoryById(categoryId: Int): Category? = categories.firstOrNull { it.id == categoryId }

    fun getPlacesByCategory(categoryId: Int): List<Place> = places.filter { it.categoryId == categoryId }

    fun getPlaceById(placeId: Int): Place? = places.firstOrNull { it.id == placeId }

    fun setNotificationsEnabled(enabled: Boolean) {
        settingsUiState = settingsUiState.copy(notificationsEnabled = enabled)
    }

    fun setDarkThemeEnabled(enabled: Boolean) {
        settingsUiState = settingsUiState.copy(darkThemeEnabled = enabled)
    }

    fun setAppLanguage(language: AppLanguage) {
        settingsUiState = settingsUiState.copy(appLanguage = language)
    }
}
