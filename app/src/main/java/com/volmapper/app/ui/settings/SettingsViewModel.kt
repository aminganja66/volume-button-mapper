package com.volmapper.app.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.volmapper.app.models.AppSettings
import com.volmapper.app.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsRepository(application)

    val appSettings: StateFlow<AppSettings> =
        repository.getAppSettings()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun updateSettings(settings: AppSettings) {
        viewModelScope.launch {
            repository.saveAppSettings(settings)
        }
    }

    fun resetAll(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.resetAll()
            onDone()
        }
    }

    fun exportToJson(onResult: (String) -> Unit) {
        viewModelScope.launch {
            onResult(repository.exportToJson())
        }
    }

    fun importFromJson(json: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.importFromJson(json)
            onDone()
        }
    }
}
