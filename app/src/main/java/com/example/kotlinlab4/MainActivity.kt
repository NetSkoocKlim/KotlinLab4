package com.example.kotlinlab4

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kotlinlab4.ui.theme.KotlinLab4Theme
import com.example.kotlinlab4.ui.viewmodel.AppLanguage
import com.example.kotlinlab4.ui.viewmodel.CityViewModel

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val cityViewModel: CityViewModel = viewModel()
            val settingsUiState by androidx.compose.runtime.remember { androidx.compose.runtime.derivedStateOf { cityViewModel.settingsUiState } }

            LaunchedEffect(settingsUiState.appLanguage) {
                val localeTag = when (settingsUiState.appLanguage) {
                    AppLanguage.ENGLISH -> "en"
                    AppLanguage.RUSSIAN -> "ru"
                    AppLanguage.SYSTEM -> ""
                }
                
                val appLocale: LocaleListCompat = if (localeTag.isEmpty()) {
                    LocaleListCompat.getEmptyLocaleList()
                } else {
                    LocaleListCompat.forLanguageTags(localeTag)
                }
                
                if (AppCompatDelegate.getApplicationLocales() != appLocale) {
                    AppCompatDelegate.setApplicationLocales(appLocale)
                }
            }

            KotlinLab4Theme(darkTheme = settingsUiState.darkThemeEnabled) {
                Lab4App(viewModel = cityViewModel)
            }
        }
    }
}
